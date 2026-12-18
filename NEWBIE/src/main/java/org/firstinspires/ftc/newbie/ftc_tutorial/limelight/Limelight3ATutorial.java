package org.firstinspires.ftc.newbie.ftc_tutorial.limelight;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import java.util.List;

/**
 * ====================================================================
 * FTC VISION TUTORIAL: LIMELIGHT 3A TARGETING & APRILTAGS
 * ====================================================================
 * Learn how to interface with Limelight 3A smart camera to track targets
 * (tx/ty offsets), detect AprilTags, and switch pipelines on the fly!
 */
@TeleOp(name = "FTC Vision: Limelight 3A Targeting", group = "FTC Limelight")
public class Limelight3ATutorial extends LinearOpMode {

    private Limelight3A limelight;

    @Override
    public void runOpMode() {
        limelight = hardwareMap.get(Limelight3A.class, "limelight");

        // Set poll rate (100 Hz)
        limelight.setPollRateHz(100);

        // Select initial pipeline (0 = Color / Neural, 1 = AprilTags)
        limelight.pipelineSwitch(0);

        // Start vision processing
        limelight.start();

        telemetry.addData("Limelight Status", "Connected & Polling");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // Pipeline switching via Gamepad
            if (gamepad1.dpad_left) {
                limelight.pipelineSwitch(0); // Pipeline 0
            } else if (gamepad1.dpad_right) {
                limelight.pipelineSwitch(1); // Pipeline 1
            }

            // Fetch latest vision results
            LLResult result = limelight.getLatestResult();

            if (result != null && result.isValid()) {
                // Horizontal offset (tx: -31° to +31°)
                double tx = result.getTx();

                // Vertical offset (ty: -24° to +24°)
                double ty = result.getTy();

                // Target area (ta: 0% to 100% of image)
                double ta = result.getTa();

                telemetry.addData("Target Detected?", "YES");
                telemetry.addData("Horizontal Offset (tx)", "%.2f°", tx);
                telemetry.addData("Vertical Offset (ty)", "%.2f°", ty);
                telemetry.addData("Target Area (ta)", "%.2f%%", ta);

                // Read AprilTag Detections if pipeline is in AprilTag mode
                List<LLResultTypes.ColorResult> colorResults = result.getColorResults();
                for (LLResultTypes.ColorResult cr : colorResults) {
                    telemetry.addData("Color Target X", cr.getTargetXDegrees());
                    telemetry.addData("Color Target Y", cr.getTargetYDegrees());
                }

            } else {
                telemetry.addData("Target Detected?", "NO - Searching...");
            }

            telemetry.update();
        }

        // Stop vision processing when OpMode ends
        limelight.stop();
    }
}
