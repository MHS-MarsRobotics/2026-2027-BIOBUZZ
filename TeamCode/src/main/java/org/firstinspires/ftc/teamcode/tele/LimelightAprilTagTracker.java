package org.firstinspires.ftc.teamcode.tele;

import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.PoseVelocity2d;
import com.acmerobotics.roadrunner.Vector2d;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.MecanumDrive;
import org.firstinspires.ftc.teamcode.PinpointLocalizer;

import java.util.List;
import java.util.Locale;

/**
 * TeleOp OpMode combining Field-Centric Mecanum driving from FieldCentricDrivePinpoint
 * with Limelight 3A AprilTag position tracking.
 */
@TeleOp(name = "Limelight 3A Tracker & Field Drive", group = "TeleOp")
public class LimelightAprilTagTracker extends LinearOpMode {

    private MecanumDrive drive;
    private Limelight3A limelight;
    private int currentPipeline = 0;

    @Override
    public void runOpMode() throws InterruptedException {
        // Initialize the MecanumDrive class, which handles hardware setup and PinpointLocalizer
        drive = new MecanumDrive(hardwareMap, new Pose2d(0, 0, 0));

        // Retrieve the Limelight 3A hardware device from hardware map
        limelight = hardwareMap.get(Limelight3A.class, "limelight");

        // Set fast telemetry transmission interval (11 ms)
        telemetry.setMsTransmissionInterval(11);

        // Set initial pipeline (Pipeline 0 for AprilTags)
        limelight.pipelineSwitch(currentPipeline);

        // Start polling Limelight vision data
        limelight.start();

        telemetry.addData("Status", "Limelight 3A & Field Drive Initialized.");
        telemetry.update();

        waitForStart();

        if (isStopRequested()) return;

        while (opModeIsActive()) {
            // CRITICAL: Update localizer pose estimate from Pinpoint computer in every loop
            drive.updatePoseEstimate();

            // Field-Centric Mecanum Drive Controls (from FieldCentricDrivePinpoint)
            handleFieldCentricDrive();

            // Pipeline switcher using Gamepad 1 D-pad
            if (gamepad1.dpad_right) {
                currentPipeline = (currentPipeline + 1) % 10;
                limelight.pipelineSwitch(currentPipeline);
                sleep(200); // Debounce
            } else if (gamepad1.dpad_left) {
                currentPipeline = (currentPipeline - 1 + 10) % 10;
                limelight.pipelineSwitch(currentPipeline);
                sleep(200); // Debounce
            }

            // Display Limelight status and vision telemetry
            displayLimelightTelemetry();

            telemetry.update();
            sleep(10);
        }

        // Stop polling Limelight on OpMode exit
        limelight.stop();
    }

    /**
     * Handles Field-Centric Mecanum drive calculations and motor power output (matches FieldCentricDrivePinpoint).
     */
    private void handleFieldCentricDrive() {
        Pose2d currentPose = drive.localizer.getPose();
        double botHeading = currentPose.heading.toDouble();

        // Reset heading on Options button press
        if (gamepad1.options) {
            if (drive.localizer instanceof PinpointLocalizer) {
                ((PinpointLocalizer) drive.localizer).driver.resetPosAndIMU();
            }
            drive.localizer.setPose(new Pose2d(currentPose.position, 0));
        }

        double speedMultiplier;
        if (gamepad1.right_bumper) {
            speedMultiplier = 0.25;
        } else if (gamepad1.right_trigger > 0) {
            speedMultiplier = 0.5;
        } else {
            speedMultiplier = 1.0;
        }

        // Driver joystick inputs
        double y = -gamepad1.left_stick_y * speedMultiplier;
        double x = -gamepad1.left_stick_x * speedMultiplier;
        double rx = -gamepad1.right_stick_x * speedMultiplier;

        // Rotate the movement vector counter to the robot's heading for Field-Centric drive
        double rotationAngle = -botHeading;
        double rotatedX = y * Math.cos(rotationAngle) - x * Math.sin(rotationAngle);
        double rotatedY = y * Math.sin(rotationAngle) + x * Math.cos(rotationAngle);

        drive.setDrivePowers(new PoseVelocity2d(
                new Vector2d(rotatedX, rotatedY),
                rx
        ));

        // Telemetry feedback from Pinpoint Computer
        if (drive.localizer instanceof PinpointLocalizer) {
            telemetry.addData("Pinpoint Status", ((PinpointLocalizer) drive.localizer).driver.getDeviceStatus());
        }
        telemetry.addData("X Position", "%.2f in", currentPose.position.x);
        telemetry.addData("Y Position", "%.2f in", currentPose.position.y);
        telemetry.addData("Heading (deg)", "%.2f deg", Math.toDegrees(botHeading));
    }

    /**
     * Reads Limelight 3A hardware status and AprilTag position data, formatting telemetry.
     */
    private void displayLimelightTelemetry() {
        // Fetch status hardware metrics (Temperature, CPU, FPS)
        LLStatus status = limelight.getStatus();
        telemetry.addLine("\n=== LIMELIGHT 3A STATUS ===");
        telemetry.addData("Device Name", status.getName());
        telemetry.addData("Pipeline Index", "%d (%s)", status.getPipelineIndex(), status.getPipelineType());
        telemetry.addData("Hardware", "Temp: %.1f°C, CPU: %.1f%%, FPS: %d",
                status.getTemp(), status.getCpu(), (int) status.getFps());

        // Fetch latest AprilTag vision results
        LLResult result = limelight.getLatestResult();

        if (result != null && result.isValid()) {
            double totalLatency = result.getCaptureLatency() + result.getTargetingLatency();
            telemetry.addData("Total Latency", "%.2f ms (Parse: %.2f ms)",
                    totalLatency, result.getParseLatency());

            // --- 3D ROBOT FIELD POSE (BOTPOSE) ---
            Pose3D botpose = result.getBotpose();
            if (botpose != null) {
                telemetry.addLine("\n=== LIMELIGHT FIELD POSE (BOTPOSE) ===");
                telemetry.addData("Field Position (X,Y,Z)", "X: %.2f in, Y: %.2f in, Z: %.2f in",
                        botpose.getPosition().x * 39.3701,  // Convert meters to inches
                        botpose.getPosition().y * 39.3701,
                        botpose.getPosition().z * 39.3701);
                telemetry.addData("Heading (Yaw)", "%.2f deg",
                        botpose.getOrientation().getYaw(AngleUnit.DEGREES));
                telemetry.addData("Pitch / Roll", "Pitch: %.1f°, Roll: %.1f°",
                        botpose.getOrientation().getPitch(AngleUnit.DEGREES),
                        botpose.getOrientation().getRoll(AngleUnit.DEGREES));
            }

            // --- TARGETING OFFSETS ---
            telemetry.addLine("\n=== TARGET OFFSETS ===");
            telemetry.addData("Target Offsets (TX, TY)", "TX: %.2f°, TY: %.2f°", result.getTx(), result.getTy());
            telemetry.addData("Target Area (TA)", "%.2f%%", result.getTa());

            // --- DETECTED APRILTAGS (FIDUCIALS) ---
            List<LLResultTypes.FiducialResult> fiducialResults = result.getFiducialResults();
            telemetry.addLine(String.format(Locale.US, "\n=== DETECTED APRILTAGS (%d) ===", fiducialResults.size()));

            for (LLResultTypes.FiducialResult fr : fiducialResults) {
                telemetry.addData(String.format(Locale.US, "Tag ID %d", fr.getFiducialId()),
                        "Family: %s, TX: %.2f°, TY: %.2f°",
                        fr.getFamily(), fr.getTargetXDegrees(), fr.getTargetYDegrees());
            }

        } else {
            telemetry.addLine("\n[!] Limelight 3A: No valid AprilTag targets detected.");
        }
    }
}
