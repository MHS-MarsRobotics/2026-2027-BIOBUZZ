package org.firstinspires.ftc.newbie.ftc_tutorial.lights;

import com.qualcomm.hardware.rev.RevBlinkinLedDriver;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/**
 * ====================================================================
 * FTC LIGHTS TUTORIAL 2: REV BLINKIN LED DRIVER (SERVO PORT)
 * ====================================================================
 * Learn how to set predefined patterns on the REV Blinkin driver
 * connected to a Servo Port.
 */
@TeleOp(name = "FTC Lights 2: REV Blinkin LED Driver", group = "FTC Lights")
public class RevBlinkinTutorial extends LinearOpMode {

    private RevBlinkinLedDriver blinkin;

    @Override
    public void runOpMode() {
        blinkin = hardwareMap.get(RevBlinkinLedDriver.class, "blinkin");
        blinkin.setPattern(RevBlinkinLedDriver.BlinkinPattern.GREEN);

        waitForStart();

        while (opModeIsActive()) {
            if (gamepad1.a) {
                blinkin.setPattern(RevBlinkinLedDriver.BlinkinPattern.BLUE);
            } else if (gamepad1.b) {
                blinkin.setPattern(RevBlinkinLedDriver.BlinkinPattern.RED);
            } else if (gamepad1.y) {
                blinkin.setPattern(RevBlinkinLedDriver.BlinkinPattern.RAINBOW_RAINBOW_PALETTE);
            } else {
                blinkin.setPattern(RevBlinkinLedDriver.BlinkinPattern.GREEN);
            }

            telemetry.addData("Status", "Blinkin Active");
            telemetry.update();
        }
    }
}
