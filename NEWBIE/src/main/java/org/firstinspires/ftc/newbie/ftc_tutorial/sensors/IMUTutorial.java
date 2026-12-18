package org.firstinspires.ftc.newbie.ftc_tutorial.sensors;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.IMU;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;

/**
 * ====================================================================
 * FTC SENSOR TUTORIAL 3: BUILT-IN HUB IMU (GYRO)
 * ====================================================================
 * The Inertial Measurement Unit (IMU) inside the REV Control Hub measures
 * robot heading (Yaw / Heading angle in degrees or radians).
 */
@TeleOp(name = "FTC Sensor 3: Control Hub IMU Gyro", group = "FTC Sensors")
public class IMUTutorial extends LinearOpMode {

    private IMU imu;

    @Override
    public void runOpMode() {
        imu = hardwareMap.get(IMU.class, "imu");

        // Define orientation of REV Control Hub logo and USB ports on your robot chassis
        IMU.Parameters parameters = new IMU.Parameters(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.UP,
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD
        ));
        imu.initialize(parameters);

        waitForStart();

        while (opModeIsActive()) {
            // Reset Heading angle to 0 when driver presses Y button
            if (gamepad1.y) {
                imu.resetYaw();
            }

            // Read current robot heading in degrees (-180 to +180)
            YawPitchRollAngles robotOrientation = imu.getRobotYawPitchRollAngles();
            double headingDegrees = robotOrientation.getYaw(AngleUnit.DEGREES);

            telemetry.addData("Robot Heading (Yaw)", "%.2f°", headingDegrees);
            telemetry.addData("Pitch", "%.2f°", robotOrientation.getPitch(AngleUnit.DEGREES));
            telemetry.addData("Roll", "%.2f°", robotOrientation.getRoll(AngleUnit.DEGREES));
            telemetry.addLine("\nPress Y to reset Heading to 0°");
            telemetry.update();
        }
    }
}
