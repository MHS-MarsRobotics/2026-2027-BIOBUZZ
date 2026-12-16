package org.firstinspires.ftc.teamcode.tuning;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.UnnormalizedAngleUnit;

@TeleOp(name = "Pinpoint Encoder Direction Test", group = "Tuning")
public class PinpointDirectionTest extends LinearOpMode {

    private GoBildaPinpointDriver driver;

    @Override
    public void runOpMode() throws InterruptedException {
        driver = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");

        telemetry.addLine("Initializing Pinpoint Odometry Computer...");
        telemetry.update();

        // Set default directions for testing
        driver.setEncoderDirections(
                GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.FORWARD
        );
        driver.resetPosAndIMU();

        boolean lastResetPressed = false;

        telemetry.addLine("Ready to start.");
        telemetry.addLine("On start, push the robot to test encoder directions.");
        telemetry.addLine("Press [Gamepad 1 A] or [Options] anytime to reset Pinpoint position.");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // Reset position and IMU when A or Options is pressed
            boolean resetPressed = gamepad1.a || gamepad1.options;
            if (resetPressed && !lastResetPressed) {
                driver.resetPosAndIMU();
            }
            lastResetPressed = resetPressed;

            driver.update();

            telemetry.addLine("=== PINPOINT DIRECTION TEST INSTRUCTIONS ===");
            telemetry.addLine("Push robot FORWARD: Parallel Encoder Ticks (X) should INCREASE.");
            telemetry.addLine("Push robot LEFT:    Perpendicular Encoder Ticks (Y) should INCREASE.");
            telemetry.addLine("Press [A] or [Options] to RESET Position & IMU.");
            telemetry.addLine("--------------------------------------------");
            telemetry.addLine("If a value decreases, set its direction to REVERSED in PinpointLocalizer.java");
            telemetry.addLine("--------------------------------------------");

            // Display Raw Encoder Ticks (getEncoderX & getEncoderY)
            telemetry.addData("Parallel (X) Raw Ticks", driver.getEncoderX());
            telemetry.addData("Perpendicular (Y) Raw Ticks", driver.getEncoderY());

            // Display Position Output (Inches & Heading)
            telemetry.addData("X Position (in)", "%.2f", driver.getPosX(DistanceUnit.INCH));
            telemetry.addData("Y Position (in)", "%.2f", driver.getPosY(DistanceUnit.INCH));
            telemetry.addData("Heading (deg)", "%.2f", Math.toDegrees(driver.getHeading(UnnormalizedAngleUnit.RADIANS)));

            telemetry.addData("Device Status", driver.getDeviceStatus());

            telemetry.update();
        }
    }
}
