package org.firstinspires.ftc.newbie.ftc_tutorial.motors;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * ====================================================================
 * FTC MOTOR TUTORIAL 1: DC MOTOR BASICS & TANK DRIVE
 * ====================================================================
 * Learn how to configure DC Motors, set directions, and drive using
 * joysticks on the gamepad.
 */
@TeleOp(name = "FTC Motor 1: Basics & Tank Drive", group = "FTC Motors")
public class MotorBasics extends LinearOpMode {

    // Declare DC Motor variables
    private DcMotor leftMotor;
    private DcMotor rightMotor;

    @Override
    public void runOpMode() {
        // Initialize motors from Hardware Map
        leftMotor = hardwareMap.get(DcMotor.class, "left_drive");
        rightMotor = hardwareMap.get(DcMotor.class, "right_drive");

        // Reverse right motor so both drive forward when given positive power
        leftMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        rightMotor.setDirection(DcMotorSimple.Direction.REVERSE);

        // Zero power behavior: BRAKE holds position, FLOAT lets motor coast
        leftMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        telemetry.addData("Status", "Initialized - Ready to Drive!");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // Tank Drive: Left joystick controls left motor, Right joystick controls right motor
            // Note: Gamepad joysticks return negative when pushed UP, so we negate them (-)
            double leftPower = -gamepad1.left_stick_y;
            double rightPower = -gamepad1.right_stick_y;

            // Send power to motors (-1.0 to +1.0)
            leftMotor.setPower(leftPower);
            rightMotor.setPower(rightPower);

            telemetry.addData("Left Motor Power", leftPower);
            telemetry.addData("Right Motor Power", rightPower);
            telemetry.update();
        }
    }
}
