package org.firstinspires.ftc.newbie.ftc_tutorial.motors;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * ====================================================================
 * FTC MOTOR TUTORIAL 3: CUSTOM PID CONTROL FOR LIFTS & ARMS
 * ====================================================================
 * Proportional-Integral-Derivative (PID) control calculates motor power
 * based on error (distance from target) to achieve ultra-smooth, fast,
 * and accurate positioning without overshoot or oscillation!
 */
@TeleOp(name = "FTC Motor 3: Custom PID Controller", group = "FTC Motors")
public class MotorPIDControl extends LinearOpMode {

    private DcMotor liftMotor;

    // PID Coefficients
    public static double Kp = 0.005; // Proportional: Scales power based on position error
    public static double Ki = 0.000; // Integral: Accumulates steady-state error
    public static double Kd = 0.0001; // Derivative: Dampens speed to prevent overshooting

    private double integralSum = 0;
    private double lastError = 0;
    private final ElapsedTime timer = new ElapsedTime();

    private int targetTicks = 0;

    @Override
    public void runOpMode() {
        liftMotor = hardwareMap.get(DcMotor.class, "lift_motor");
        liftMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        liftMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        liftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        waitForStart();
        timer.reset();

        while (opModeIsActive()) {
            if (gamepad1.a) {
                targetTicks = 0;
            } else if (gamepad1.b) {
                targetTicks = 800;
            } else if (gamepad1.y) {
                targetTicks = 1600;
            }

            // Calculate PID output
            int currentPosition = liftMotor.getCurrentPosition();
            double power = calculatePID(targetTicks, currentPosition);

            liftMotor.setPower(power);

            telemetry.addData("Current Pos", currentPosition);
            telemetry.addData("Target Pos", targetTicks);
            telemetry.addData("Error", targetTicks - currentPosition);
            telemetry.addData("PID Output Power", "%.3f", power);
            telemetry.update();
        }
    }

    private double calculatePID(double target, double current) {
        double error = target - current;
        double dt = timer.seconds();
        timer.reset();

        // Integral
        integralSum += error * dt;

        // Derivative
        double derivative = (error - lastError) / dt;
        lastError = error;

        // PID Equation
        return (Kp * error) + (Ki * integralSum) + (Kd * derivative);
    }
}
