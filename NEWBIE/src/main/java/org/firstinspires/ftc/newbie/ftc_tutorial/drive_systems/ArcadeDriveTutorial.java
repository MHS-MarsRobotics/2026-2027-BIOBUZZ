package org.firstinspires.ftc.newbie.ftc_tutorial.drive_systems;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * ====================================================================
 * DRIVE SYSTEMS TUTORIAL 3: SINGLE-STICK ARCADE DRIVE
 * ====================================================================
 * Single-stick control scheme (like video games / RC cars) where Y-axis
 * is throttle (forward/backward) and X-axis is steering (turn left/right).
 */
@TeleOp(name = "Drive Systems 3: Arcade Drive", group = "FTC Drive Systems")
public class ArcadeDriveTutorial extends LinearOpMode {

    private DcMotor leftMotor;
    private DcMotor rightMotor;

    @Override
    public void runOpMode() {
        leftMotor = hardwareMap.get(DcMotor.class, "left_drive");
        rightMotor = hardwareMap.get(DcMotor.class, "right_drive");

        leftMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        rightMotor.setDirection(DcMotorSimple.Direction.FORWARD);

        waitForStart();

        while (opModeIsActive()) {
            double drive = -gamepad1.left_stick_y;  // Throttle
            double turn  =  gamepad1.left_stick_x;  // Steering

            // Combine throttle and steering
            double leftPower  = drive + turn;
            double rightPower = drive - turn;

            // Normalize powers if greater than 1.0
            double max = Math.max(Math.abs(leftPower), Math.abs(rightPower));
            if (max > 1.0) {
                leftPower /= max;
                rightPower /= max;
            }

            leftMotor.setPower(leftPower);
            rightMotor.setPower(rightPower);

            telemetry.addData("Throttle (Drive)", "%.2f", drive);
            telemetry.addData("Steering (Turn)", "%.2f", turn);
            telemetry.addData("Left Motor", "%.2f", leftPower);
            telemetry.addData("Right Motor", "%.2f", rightPower);
            telemetry.update();
        }
    }
}
