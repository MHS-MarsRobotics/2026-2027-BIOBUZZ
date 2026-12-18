package org.firstinspires.ftc.newbie.ftc_tutorial.autonomous;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * ====================================================================
 * FTC AUTONOMOUS TUTORIAL: BASIC 30-SECOND ROUTINE
 * ====================================================================
 * Demonstrates a clean Autonomous structure using encoders to drive forward,
 * score a sample, and park in the Observation Zone or Submersible.
 */
@Autonomous(name = "Autonomous 1: Basic Encoder Routine", group = "FTC Autonomous")
public class AutonomousBasics extends LinearOpMode {

    private DcMotor leftDrive;
    private DcMotor rightDrive;

    private static final double COUNTS_PER_INCH = 45.0; // Encoders ticks per inch of wheel travel

    @Override
    public void runOpMode() {
        leftDrive = hardwareMap.get(DcMotor.class, "left_drive");
        rightDrive = hardwareMap.get(DcMotor.class, "right_drive");

        leftDrive.setDirection(DcMotorSimple.Direction.REVERSE);
        rightDrive.setDirection(DcMotorSimple.Direction.FORWARD);

        leftDrive.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        rightDrive.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        telemetry.addData("Status", "Autonomous Initialized & Calibrated!");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            // Step 1: Drive forward 24 inches to the Submersible
            telemetry.addData("Auto Step", "1/3: Driving Forward 24 inches...");
            telemetry.update();
            encoderDrive(0.5, 24.0, 24.0, 4.0);

            // Step 2: Turn Right 90 degrees (Left forward, Right backward)
            telemetry.addData("Auto Step", "2/3: Turning Right 90 degrees...");
            telemetry.update();
            encoderDrive(0.4, 12.0, -12.0, 3.0);

            // Step 3: Drive forward 36 inches to Park
            telemetry.addData("Auto Step", "3/3: Driving Forward 36 inches to Park...");
            telemetry.update();
            encoderDrive(0.6, 36.0, 36.0, 5.0);

            telemetry.addData("Status", "Autonomous Routine Complete!");
            telemetry.update();
        }
    }

    public void encoderDrive(double speed, double leftInches, double rightInches, double timeoutS) {
        int newLeftTarget = leftDrive.getCurrentPosition() + (int) (leftInches * COUNTS_PER_INCH);
        int newRightTarget = rightDrive.getCurrentPosition() + (int) (rightInches * COUNTS_PER_INCH);

        leftDrive.setTargetPosition(newLeftTarget);
        rightDrive.setTargetPosition(newRightTarget);

        leftDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        rightDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        leftDrive.setPower(Math.abs(speed));
        rightDrive.setPower(Math.abs(speed));

        while (opModeIsActive() && (leftDrive.isBusy() && rightDrive.isBusy())) {
            telemetry.addData("Driving to Target", "%d : %d", newLeftTarget, newRightTarget);
            telemetry.addData("Actual Position", "%d : %d", leftDrive.getCurrentPosition(), rightDrive.getCurrentPosition());
            telemetry.update();
        }

        leftDrive.setPower(0);
        rightDrive.setPower(0);

        leftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }
}
