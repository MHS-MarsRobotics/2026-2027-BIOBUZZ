package org.firstinspires.ftc.newbie.ftc_tutorial.control_loops;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * ====================================================================
 * CONTROL LOOPS TUTORIAL 4: PIDF TUNING GUIDE
 * ====================================================================
 * Tuning Steps for PIDF:
 *   1. Set Kp, Ki, Kd, Kf to 0.
 *   2. Increase Kp until mechanism reaches target, but starts to oscillate slightly.
 *   3. Increase Kd to dampen oscillations and smooth out deceleration.
 *   4. Add Kf (Feedforward) to hold mechanisms against gravity or steady friction.
 *   5. Add small Ki only if steady-state error remains near the target.
 */
@Config
@TeleOp(name = "Control Loops 4: PIDF Tuning Guide", group = "FTC Control Loops")
public class PIDFTuningGuide extends LinearOpMode {

    private DcMotorEx shooterMotor;

    // Live-tunable PIDF parameters via FTC Dashboard (http://192.168.43.1:8080/dash)
    public static double Kp = 0.005;
    public static double Ki = 0.000;
    public static double Kd = 0.0001;
    public static double Kf = 0.001; // Velocity Feedforward coefficient

    public static int TARGET_POSITION = 1000; // Ticks

    private double integralSum = 0;
    private double lastError = 0;
    private final ElapsedTime timer = new ElapsedTime();

    @Override
    public void runOpMode() {
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        shooterMotor = hardwareMap.get(DcMotorEx.class, "shooterMotor");
        shooterMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        shooterMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        waitForStart();
        timer.reset();

        while (opModeIsActive()) {
            int currentPosition = shooterMotor.getCurrentPosition();

            double error = TARGET_POSITION - currentPosition;
            double dt = timer.seconds();
            timer.reset();

            integralSum += error * dt;
            double derivative = (error - lastError) / dt;
            lastError = error;

            // PIDF Output
            double power = (Kp * error) + (Ki * integralSum) + (Kd * derivative) + (Kf * TARGET_POSITION);

            shooterMotor.setPower(power);

            telemetry.addData("Target Position", TARGET_POSITION);
            telemetry.addData("Current Position", currentPosition);
            telemetry.addData("Position Error", error);
            telemetry.addData("Calculated Power", power);
            telemetry.update();
        }
    }
}
