package org.firstinspires.ftc.newbie.optional;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/**
 * ====================================================================
 * OPTIONAL EXTRAS 2: FTC DASHBOARD LIVE TUNING (@Config)
 * ====================================================================
 * FTC Dashboard allows you to view live telemetry graphs and tune PID gains /
 * motor speeds in real-time over Wi-Fi at http://192.168.43.1:8080/dash !
 */
@Config // Allows editing public static variables in web browser dashboard
@TeleOp(name = "Optional 2: FTC Dashboard Tuning", group = "Optional Extras")
public class FTCDashboardGuide extends LinearOpMode {

    // These variables can be edited live in the browser dashboard while the robot is running!
    public static double TEST_SPEED = 0.75;
    public static double PID_KP = 0.005;

    @Override
    public void runOpMode() {
        // Send telemetry to BOTH Driver Station and Web Dashboard
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        waitForStart();

        while (opModeIsActive()) {
            telemetry.addData("Live TEST_SPEED", TEST_SPEED);
            telemetry.addData("Live PID_KP", PID_KP);
            telemetry.addLine("\nOpen http://192.168.43.1:8080/dash in your browser to tune values live!");
            telemetry.update();
        }
    }
}
