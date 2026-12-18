package org.firstinspires.ftc.newbie.ftc_tutorial.drive_systems;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * ====================================================================
 * DRIVE SYSTEMS TUTORIAL 1: MECANUM DRIVE KINEMATICS
 * ====================================================================
 * Mecanum wheels allow omnidirectional movement: Forward, Strafe Left/Right,
 * and Rotation simultaneously!
 *
 * Kinematic Equations:
 *   leftFront  = y + x + rx
 *   leftBack   = y - x + rx
 *   rightFront = y - x - rx
 *   rightBack  = y + x - rx
 */
@TeleOp(name = "Drive Systems 1: Mecanum Drive", group = "FTC Drive Systems")
public class MecanumDriveTutorial extends LinearOpMode {

    private DcMotor leftFront;
    private DcMotor leftBack;
    private DcMotor rightFront;
    private DcMotor rightBack;

    @Override
    public void runOpMode() {
        leftFront = hardwareMap.get(DcMotor.class, "leftFront");
        leftBack = hardwareMap.get(DcMotor.class, "leftBack");
        rightFront = hardwareMap.get(DcMotor.class, "rightFront");
        rightBack = hardwareMap.get(DcMotor.class, "rightBack");

        // Reverse left motors because motors are mounted face-to-face on chassis
        leftFront.setDirection(DcMotorSimple.Direction.REVERSE);
        leftBack.setDirection(DcMotorSimple.Direction.REVERSE);
        rightFront.setDirection(DcMotorSimple.Direction.FORWARD);
        rightBack.setDirection(DcMotorSimple.Direction.FORWARD);

        leftFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        waitForStart();

        while (opModeIsActive()) {
            // Inputs from Joysticks
            double y = -gamepad1.left_stick_y; // Forward / Backward
            double x = gamepad1.left_stick_x * 1.1; // Strafe Left / Right (1.1 compensates for wheel friction)
            double rx = gamepad1.right_stick_x; // Rotation Left / Right

            // Calculate un-normalized power for each wheel
            double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1.0);
            double frontLeftPower = (y + x + rx) / denominator;
            double backLeftPower = (y - x + rx) / denominator;
            double frontRightPower = (y - x - rx) / denominator;
            double backRightPower = (y + x - rx) / denominator;

            // Send power to motors
            leftFront.setPower(frontLeftPower);
            leftBack.setPower(backLeftPower);
            rightFront.setPower(frontRightPower);
            rightBack.setPower(backRightPower);

            telemetry.addData("FL Power", "%.2f", frontLeftPower);
            telemetry.addData("BL Power", "%.2f", backLeftPower);
            telemetry.addData("FR Power", "%.2f", frontRightPower);
            telemetry.addData("BR Power", "%.2f", backRightPower);
            telemetry.update();
        }
    }
}
