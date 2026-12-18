package org.firstinspires.ftc.teamcode.tele;

import com.gobilda.prism.Prism;
import com.gobilda.prism.animations.Blink;
import com.gobilda.prism.animations.Solid;
import com.gobilda.prism.types.Color;
import com.gobilda.prism.types.LayerHeight;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

import java.util.List;
import java.util.Locale;

/**
 * TeleOp OpMode combining Limelight 3A AprilTag tracking with goBILDA Prism LED lights.
 * <p>
 * Visual LED Alignment Feedback:
 * - RED BLINK: No AprilTag in frame
 * - SOLID GREEN: Robot centered on AprilTag (within threshold)
 * - SOLID YELLOW: Robot offset to the LEFT (Shift Right)
 * - SOLID PURPLE: Robot offset to the RIGHT (Shift Left)
 */
@TeleOp(name = "Limelight 3A & Prism Alignment", group = "TeleOp")
public class AprilTagPrismCentering extends LinearOpMode {

    // Center offset deadband in degrees (TX)
    private double txThresholdDegrees = 2.0;

    private Limelight3A limelight;
    private Prism prism;

    private AlignmentState lastState = AlignmentState.UNKNOWN;

    private enum AlignmentState {
        NO_TAG,
        CENTERED,
        OFFSET_LEFT,
        OFFSET_RIGHT,
        UNKNOWN
    }

    @Override
    public void runOpMode() throws InterruptedException {
        // Initialize Limelight 3A vision sensor ("limelight" in hardware configuration)
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(0); // Pipeline 0 for AprilTags
        limelight.start();

        // Initialize goBILDA Prism LED Driver ("prism" in hardware configuration)
        try {
            prism = hardwareMap.get(Prism.class, "prism");
            prism.setStripLength(60);
            prism.setTargetFPS(60);
            prism.insertAndUpdateAnimation(LayerHeight.LAYER_0, new Solid(Color.WHITE));
        } catch (Exception e) {
            telemetry.addData("Prism Warning", "Prism LED driver not found or not connected.");
        }

        telemetry.setMsTransmissionInterval(11);
        telemetry.addData("Status", "Initialized Limelight 3A & Prism LEDs.");
        telemetry.addData("TX Deadband", "±%.1f degrees", txThresholdDegrees);
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // Adjust TX center threshold with DPAD
            if (gamepad1.dpad_up) {
                txThresholdDegrees += 0.5;
                sleep(200); // Debounce
            } else if (gamepad1.dpad_down && txThresholdDegrees > 0.5) {
                txThresholdDegrees -= 0.5;
                sleep(200); // Debounce
            }

            // Process Limelight target data and set LED lights
            processLimelightAndLights();

            telemetry.update();
            sleep(10);
        }

        // Clean up hardware resources on stop
        limelight.stop();
        if (prism != null) {
            prism.clearAllAnimations();
        }
    }

    /**
     * Reads Limelight 3A target offset (TX), checks centering, and updates Prism LEDs.
     */
    private void processLimelightAndLights() {
        LLStatus status = limelight.getStatus();
        telemetry.addLine("=== LIMELIGHT 3A & PRISM ALIGNMENT ===");
        telemetry.addData("Device", "%s (FPS: %d, Temp: %.1f°C)",
                status.getName(), (int) status.getFps(), status.getTemp());
        telemetry.addData("TX Deadband", "±%.2f degrees", txThresholdDegrees);

        LLResult result = limelight.getLatestResult();

        if (result == null || !result.isValid()) {
            updateLEDState(AlignmentState.NO_TAG);
            telemetry.addLine("\n[!] LIMELIGHT 3A: No valid data available -> LED: RED BLINK");
            return;
        }

        List<LLResultTypes.FiducialResult> fiducials = result.getFiducialResults();

        if (fiducials.isEmpty() && result.getTa() == 0) {
            updateLEDState(AlignmentState.NO_TAG);
            telemetry.addLine("\n[!] NO APRILTAG DETECTED -> LED: RED BLINK");
            return;
        }

        // Horizontal target offset from crosshair in degrees (-29.8 to +29.8 deg)
        double tx = result.getTx();
        double ty = result.getTy();
        double ta = result.getTa();

        telemetry.addLine("\n--- LIMELIGHT TARGET DATA ---");
        telemetry.addData("Target Offset (TX)", "%.2f degrees", tx);
        telemetry.addData("Vertical Offset (TY)", "%.2f degrees", ty);
        telemetry.addData("Target Area (TA)", "%.2f%%", ta);

        // Display detected AprilTag IDs
        if (!fiducials.isEmpty()) {
            StringBuilder tagIds = new StringBuilder();
            for (LLResultTypes.FiducialResult fr : fiducials) {
                tagIds.append(fr.getFiducialId()).append(" ");
            }
            telemetry.addData("Detected Tag IDs", tagIds.toString().trim());
        }

        // Display 3D Field Pose if available
        Pose3D botpose = result.getBotpose();
        if (botpose != null) {
            telemetry.addData("Botpose (X,Y,Yaw)", "X: %.1f in, Y: %.1f in, Yaw: %.1f°",
                    botpose.getPosition().x * 39.3701,
                    botpose.getPosition().y * 39.3701,
                    botpose.getOrientation().getYaw(AngleUnit.DEGREES));
        }

        // Determine alignment state based on TX offset angle
        AlignmentState currentState;

        if (Math.abs(tx) <= txThresholdDegrees) {
            currentState = AlignmentState.CENTERED;
            telemetry.addLine("\n>> STATUS: PERFECTLY CENTERED! [SOLID GREEN LIGHTS] <<");
        } else if (tx < -txThresholdDegrees) {
            currentState = AlignmentState.OFFSET_LEFT;
            telemetry.addLine("\n>> STATUS: OFFSET LEFT -> Shift Right [SOLID YELLOW LIGHTS] <<");
        } else {
            currentState = AlignmentState.OFFSET_RIGHT;
            telemetry.addLine("\n>> STATUS: OFFSET RIGHT -> Shift Left [SOLID PURPLE LIGHTS] <<");
        }

        updateLEDState(currentState);
    }

    /**
     * Updates Prism LED animation when alignment state changes.
     */
    private void updateLEDState(AlignmentState newState) {
        if (prism == null || newState == lastState) {
            return; // State unchanged
        }

        lastState = newState;

        switch (newState) {
            case NO_TAG:
                // Red flashing light when searching for AprilTags
                prism.insertAndUpdateAnimation(LayerHeight.LAYER_0, new Blink(Color.RED, Color.BLACK));
                break;

            case CENTERED:
                // Solid green light when centered within threshold
                prism.insertAndUpdateAnimation(LayerHeight.LAYER_0, new Solid(Color.GREEN));
                break;

            case OFFSET_LEFT:
                // Solid yellow light when offset to the left
                prism.insertAndUpdateAnimation(LayerHeight.LAYER_0, new Solid(Color.YELLOW));
                break;

            case OFFSET_RIGHT:
                // Solid purple light when offset to the right
                prism.insertAndUpdateAnimation(LayerHeight.LAYER_0, new Solid(Color.PURPLE));
                break;

            default:
                prism.insertAndUpdateAnimation(LayerHeight.LAYER_0, new Solid(Color.BLACK));
                break;
        }
    }
}
