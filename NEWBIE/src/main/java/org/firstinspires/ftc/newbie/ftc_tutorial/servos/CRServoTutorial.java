package org.firstinspires.ftc.newbie.ftc_tutorial.servos;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * ====================================================================
 * FTC SERVO TUTORIAL 2: CONTINUOUS ROTATION (CR) SERVOS
 * ====================================================================
 * CR Servos act like mini DC Motors! You set their rotational power:
 *  -1.0 = Full Speed Reverse
 *   0.0 = Stop
 *  +1.0 = Full Speed Forward
 */
@TeleOp(name = "FTC Servo 2: Continuous Rotation Servos", group = "FTC Servos")
public class CRServoTutorial extends LinearOpMode {

    private CRServo intakeServo;

    @Override
    public void runOpMode() {
        intakeServo = hardwareMap.get(CRServo.class, "intake_servo");

        // Reverse direction if needed
        intakeServo.setDirection(DcMotorSimple.Direction.FORWARD);

        waitForStart();

        while (opModeIsActive()) {
            // Control CR Servo power using triggers or bumpers
            double power = gamepad1.right_trigger - gamepad1.left_trigger;

            intakeServo.setPower(power);

            telemetry.addData("CR Servo Power", intakeServo.getPower());
            telemetry.update();
        }
    }
}
