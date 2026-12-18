package org.firstinspires.ftc.newbie.ftc_tutorial.drive_systems;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * ====================================================================
 * DRIVE SYSTEMS TUTORIAL 6: ROBOT-CENTRIC MECANUM DRIVE
 * ====================================================================
 * In Robot-Centric driving, pushing Forward on the joystick ALWAYS drives the
 * robot in the direction its nose is currently facing.
 *
 * Comparison:
 *   - Robot-Centric: Forward = Movement relative to ROBOT FRONT.
 *   - Field-Centric: Forward = Movement relative to DRIVER / ALLIANCE WALL.
 */
@TeleOp(name = "Drive Systems 6: Robot-Centric Mecanum", group = "FTC Drive Systems")
public class RobotCentricDriveTutorial extends LinearOpMode {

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

        leftFront.setDirection(DcMotorSimple.Direction.REVERSE);
        leftBack.setDirection(DcMotorSimple.Direction.REVERSE);
        rightFront.setDirection(DcMotorSimple.Direction.FORWARD);
        rightBack.setDirection(DcMotorSimple.Direction.FORWARD);

        leftFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        telemetry.addData("Status", "Robot-Centric Mecanum Initialized");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // Read driver inputs
            double y = -gamepad1.left_stick_y;  // Forward / Backward
            double x = gamepad1.left_stick_x * 1.1; // Strafe Left / Right (1.1 multiplier for friction)
            double rx = gamepad1.right_stick_x; // Rotation Left / Right

            // Calculate Mecanum power distribution
            double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1.0);
            double frontLeftPower = (y + x + rx) / denominator;
            double backLeftPower = (y - x + rx) / denominator;
            double frontRightPower = (y - x - rx) / denominator;
            double backRightPower = (y + x - rx) / denominator;

            // Apply power to motors
            leftFront.setPower(frontLeftPower);
            leftBack.setPower(backLeftPower);
            rightFront.setPower(frontRightPower);
            rightBack.setPower(backRightPower);

            telemetry.addLine("=== ROBOT-CENTRIC MECANUM ===");
            telemetry.addData("FL Motor Power", "%.2f", frontLeftPower);
            telemetry.addData("BL Motor Power", "%.2f", backLeftPower);
            telemetry.addData("FR Motor Power", "%.2f", frontRightPower);
            telemetry.addData("BR Motor Power", "%.2f", backRightPower);
            telemetry.update();
        }
    }
}
