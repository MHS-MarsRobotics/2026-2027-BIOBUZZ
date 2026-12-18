package org.firstinspires.ftc.newbie.optional;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.RobotLog;

import org.firstinspires.ftc.robotcore.external.Telemetry;

/**
 * ====================================================================
 * OPTIONAL EXTRAS 5: TELEMETRY & LOGCAT LOGGING BEST PRACTICES
 * ====================================================================
 * Demonstrates high-rate telemetry transmission, structured log lines,
 * and writing persistent debug messages to Android Logcat (`RobotLog.vv()`).
 */
@TeleOp(name = "Optional 5: Telemetry & Logcat Best Practices", group = "Optional Extras")
public class TelemetryAndLoggingGuide extends LinearOpMode {

    @Override
    public void runOpMode() {
        // Increase Driver Station telemetry update frequency from 250ms to 20ms (50 Hz)
        telemetry.setMsTransmissionInterval(20);

        // Write debug message to Android system logcat
        RobotLog.vv("NEWBIE_TUTORIAL", "OpMode runOpMode() initialized!");

        telemetry.setDisplayFormat(Telemetry.DisplayFormat.MONOSPACE);

        waitForStart();

        int loopCount = 0;

        while (opModeIsActive()) {
            loopCount++;

            // Structured Telemetry Headers & Categorization
            telemetry.clearAll();
            telemetry.addLine("=== SYSTEM STATUS ===");
            telemetry.addData("Loop Count", loopCount);
            telemetry.addData("Runtime (sec)", "%.2f", getRuntime());

            telemetry.addLine("\n=== GAMEPAD INPUTS ===");
            telemetry.addData("Left Stick Y", "%.2f", -gamepad1.left_stick_y);
            telemetry.addData("Right Stick X", "%.2f", gamepad1.right_stick_x);

            telemetry.update();

            // Log every 100 loops to Android logcat
            if (loopCount % 100 == 0) {
                RobotLog.vv("NEWBIE_TUTORIAL", "Current loop count: " + loopCount);
            }
        }
    }
}
