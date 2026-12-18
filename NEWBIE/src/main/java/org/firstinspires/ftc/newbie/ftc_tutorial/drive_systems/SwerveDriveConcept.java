package org.firstinspires.ftc.newbie.ftc_tutorial.drive_systems;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;

/**
 * ====================================================================
 * DRIVE SYSTEMS TUTORIAL 4: SWERVE DRIVE CONCEPTS
 * ====================================================================
 * Swerve Drive uses independent modules containing both a drive motor
 * and a steering motor/servo. Each wheel can point in any direction
 * and drive independently for ultimate traction and speed!
 */
@TeleOp(name = "Drive Systems 4: Swerve Module Concept", group = "FTC Drive Systems")
public class SwerveDriveConcept extends LinearOpMode {

    // Example single swerve module (Drive Motor + Steering Servo)
    private DcMotor moduleDriveMotor;
    private CRServo moduleSteeringServo;

    @Override
    public void runOpMode() {
        moduleDriveMotor = hardwareMap.get(DcMotor.class, "drive_motor");
        moduleSteeringServo = hardwareMap.get(CRServo.class, "steering_servo");

        telemetry.addLine("Swerve Module Initialized!");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            double drivePower = -gamepad1.left_stick_y;
            double steeringPower = gamepad1.right_stick_x;

            moduleDriveMotor.setPower(drivePower);
            moduleSteeringServo.setPower(steeringPower);

            telemetry.addData("Module Drive Power", drivePower);
            telemetry.addData("Module Steering Power", steeringPower);
            telemetry.update();
        }
    }
}
