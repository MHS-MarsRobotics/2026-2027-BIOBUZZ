package org.firstinspires.ftc.newbie.ftc_tutorial.control_loops;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

/**
 * ====================================================================
 * CONTROL LOOPS TUTORIAL 2: FEEDFORWARD CONTROL (Kg & Kv)
 * ====================================================================
 * Feedforward predicts the power needed to overcome physical forces
 * (like Gravity on an arm or Friction in a drivetrain) before error occurs!
 *
 *  Power = (Kp * error) + Kg * cos(armAngle) + Kv * targetVelocity
 */
@TeleOp(name = "Control Loops 2: Gravity Feedforward", group = "FTC Control Loops")
public class FeedForwardTutorial extends LinearOpMode {

    private DcMotor armMotor;

    // Feedforward Gain for Gravity (holding an arm horizontal against gravity)
    public static double Kg = 0.15; // Holding power at 90 degrees
    public static double Kp = 0.005;

    private static final int TICKS_PER_REVOLUTION = 1425; // goBILDA 5202/5203 117RPM

    @Override
    public void runOpMode() {
        armMotor = hardwareMap.get(DcMotor.class, "arm_motor");
        armMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        armMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        waitForStart();

        while (opModeIsActive()) {
            int currentPos = armMotor.getCurrentPosition();
            int targetPos = 400; // Target horizontal angle position

            // Convert encoder ticks to arm angle in radians
            double armAngleRadians = (currentPos / (double) TICKS_PER_REVOLUTION) * 2 * Math.PI;

            // Calculate Gravity Feedforward term (maximum when arm is horizontal at cos(0))
            double ffPower = Kg * Math.cos(armAngleRadians);

            // Proportional Error term
            double fbPower = Kp * (targetPos - currentPos);

            // Combine Feedforward + Feedback
            double totalPower = ffPower + fbPower;

            armMotor.setPower(totalPower);

            telemetry.addData("Arm Position", currentPos);
            telemetry.addData("Gravity FF Power", "%.3f", ffPower);
            telemetry.addData("Total Power", "%.3f", totalPower);
            telemetry.update();
        }
    }
}
