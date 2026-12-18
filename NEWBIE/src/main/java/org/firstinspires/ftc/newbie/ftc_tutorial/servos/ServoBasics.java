package org.firstinspires.ftc.newbie.ftc_tutorial.servos;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.Servo;

/**
 * ====================================================================
 * FTC SERVO TUTORIAL 1: STANDARD SERVO POSITIONING
 * ====================================================================
 * Standard Servos move to an exact angle specified as a value from 0.0 to 1.0.
 *  0.0 = Minimum Angle (0 degrees)
 *  0.5 = Center Angle (90 / 135 degrees)
 *  1.0 = Maximum Angle (180 / 270 degrees)
 */
@TeleOp(name = "FTC Servo 1: Positional Servos & Grippers", group = "FTC Servos")
public class ServoBasics extends LinearOpMode {

    private Servo clawServo;

    // Preset position constants
    private static final double CLAW_CLOSED_POS = 0.20;
    private static final double CLAW_OPEN_POS = 0.70;

    // Toggle button debouncing variables
    private boolean lastBumperState = false;
    private boolean isClawOpen = false;

    @Override
    public void runOpMode() {
        clawServo = hardwareMap.get(Servo.class, "claw_servo");

        // Start with claw closed
        clawServo.setPosition(CLAW_CLOSED_POS);

        waitForStart();

        while (opModeIsActive()) {

            // Method A: Direct Button Press
            if (gamepad1.a) {
                clawServo.setPosition(CLAW_OPEN_POS);
            } else if (gamepad1.b) {
                clawServo.setPosition(CLAW_CLOSED_POS);
            }

            // Method B: Single Button Toggle (Right Bumper)
            boolean currentBumperState = gamepad1.right_bumper;
            if (currentBumperState && !lastBumperState) {
                // Button was just pressed! Toggle claw state.
                isClawOpen = !isClawOpen;
                if (isClawOpen) {
                    clawServo.setPosition(CLAW_OPEN_POS);
                } else {
                    clawServo.setPosition(CLAW_CLOSED_POS);
                }
            }
            lastBumperState = currentBumperState;

            telemetry.addData("Claw Position", clawServo.getPosition());
            telemetry.addData("Is Claw Open?", isClawOpen);
            telemetry.update();
        }
    }
}
