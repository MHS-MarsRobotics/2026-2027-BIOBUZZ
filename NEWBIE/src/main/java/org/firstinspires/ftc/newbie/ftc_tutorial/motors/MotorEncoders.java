package org.firstinspires.ftc.newbie.ftc_tutorial.motors;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

/**
 * ====================================================================
 * FTC MOTOR TUTORIAL 2: MOTOR ENCODERS & RUN_TO_POSITION
 * ====================================================================
 * Motor encoders count shaft rotation in "ticks".
 * Use RUN_TO_POSITION mode to precisely move lifts, arms, or drive bases
 * to exact target positions!
 */
@TeleOp(name = "FTC Motor 2: Encoders & Target Positions", group = "FTC Motors")
public class MotorEncoders extends LinearOpMode {

    private DcMotor armMotor;

    // Position targets in encoder ticks (Example: goBILDA 5203 Yellow Jacket)
    private static final int POSITION_LOW = 0;
    private static final int POSITION_MID = 500;
    private static final int POSITION_HIGH = 1200;

    @Override
    public void runOpMode() {
        armMotor = hardwareMap.get(DcMotor.class, "arm_motor");

        // Reset encoder count to 0 at start
        armMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        // Set target position before changing mode to RUN_TO_POSITION
        armMotor.setTargetPosition(POSITION_LOW);
        armMotor.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        // Hold position tightly when stopped
        armMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Set speed (0.6 = 60% speed)
        armMotor.setPower(0.6);

        waitForStart();

        while (opModeIsActive()) {
            // Button A -> Low Position
            if (gamepad1.a) {
                armMotor.setTargetPosition(POSITION_LOW);
            }
            // Button B -> Mid Position
            else if (gamepad1.b) {
                armMotor.setTargetPosition(POSITION_MID);
            }
            // Button Y -> High Position
            else if (gamepad1.y) {
                armMotor.setTargetPosition(POSITION_HIGH);
            }

            // Display current vs target encoder position
            telemetry.addData("Current Position (Ticks)", armMotor.getCurrentPosition());
            telemetry.addData("Target Position (Ticks)", armMotor.getTargetPosition());
            telemetry.addData("Is Motor Busy?", armMotor.isBusy());
            telemetry.update();
        }
    }
}
