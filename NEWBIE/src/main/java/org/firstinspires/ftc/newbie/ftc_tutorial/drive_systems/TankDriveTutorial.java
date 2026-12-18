package org.firstinspires.ftc.newbie.ftc_tutorial.drive_systems;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * ====================================================================
 * DRIVE SYSTEMS TUTORIAL 2: DIFFERENTIAL TANK DRIVE
 * ====================================================================
 * Dual-stick control scheme where Left Joystick controls Left Wheels
 * and Right Joystick controls Right Wheels. Simple, reliable, and high traction.
 */
@TeleOp(name = "Drive Systems 2: Tank Drive", group = "FTC Drive Systems")
public class TankDriveTutorial extends LinearOpMode {

    private DcMotor leftDrive;
    private DcMotor rightDrive;

    @Override
    public void runOpMode() {
        leftDrive = hardwareMap.get(DcMotor.class, "left_drive");
        rightDrive = hardwareMap.get(DcMotor.class, "right_drive");

        leftDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        rightDrive.setDirection(DcMotorSimple.Direction.FORWARD);

        waitForStart();

        while (opModeIsActive()) {
            double leftPower = -gamepad1.left_stick_y;
            double rightPower = -gamepad1.right_stick_y;

            leftDrive.setPower(leftPower);
            rightDrive.setPower(rightPower);

            telemetry.addData("Left Drive Power", "%.2f", leftPower);
            telemetry.addData("Right Drive Power", "%.2f", rightPower);
            telemetry.update();
        }
    }
}
