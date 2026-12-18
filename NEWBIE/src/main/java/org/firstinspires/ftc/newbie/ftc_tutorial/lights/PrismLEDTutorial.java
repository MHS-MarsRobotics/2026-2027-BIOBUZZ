package org.firstinspires.ftc.newbie.ftc_tutorial.lights;

import com.gobilda.prism.Prism;
import com.gobilda.prism.animations.Blink;
import com.gobilda.prism.animations.DroidScan;
import com.gobilda.prism.animations.Rainbow;
import com.gobilda.prism.animations.Snakes;
import com.gobilda.prism.animations.Solid;
import com.gobilda.prism.types.Color;
import com.gobilda.prism.types.LayerHeight;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/**
 * ====================================================================
 * FTC LIGHTS TUTORIAL 1: goBILDA PRISM I2C LED DRIVER
 * ====================================================================
 * Learn how to control addressable RGB LED strips connected via I2C using
 * the goBILDA Prism driver!
 */
@TeleOp(name = "FTC Lights 1: goBILDA Prism LED Driver", group = "FTC Lights")
public class PrismLEDTutorial extends LinearOpMode {

    private Prism prism;

    @Override
    public void runOpMode() {
        prism = hardwareMap.get(Prism.class, "prism");
        prism.setStripLength(60);

        waitForStart();

        // Default background: Solid Green
        prism.insertAndUpdateAnimation(LayerHeight.LAYER_0, new Solid(Color.GREEN));

        while (opModeIsActive()) {
            if (gamepad1.a) {
                // Moving Scanner
                DroidScan scan = new DroidScan(Color.BLUE);
                scan.setSpeed(0.8f);
                prism.insertAndUpdateAnimation(LayerHeight.LAYER_0, scan);
                telemetry.addData("Pattern", "A -> Blue Droid Scanner");

            } else if (gamepad1.b) {
                // Flashing Warning Blink
                Blink blink = new Blink(Color.RED, Color.BLACK);
                blink.setPeriod(300);
                prism.insertAndUpdateAnimation(LayerHeight.LAYER_0, blink);
                telemetry.addData("Pattern", "B -> Flashing Red Warning");

            } else if (gamepad1.x) {
                // Multi-Color Moving Sections
                Color[] sectionColors = new Color[]{Color.RED, Color.YELLOW, Color.BLUE, Color.WHITE};
                Snakes movingSections = new Snakes(sectionColors, 6, 3, 0.8f);
                prism.insertAndUpdateAnimation(LayerHeight.LAYER_0, movingSections);
                telemetry.addData("Pattern", "X -> Moving Color Segments");

            } else if (gamepad1.y) {
                // Flowing Rainbow
                Rainbow rainbow = new Rainbow();
                rainbow.setSpeed(0.8f);
                prism.insertAndUpdateAnimation(LayerHeight.LAYER_0, rainbow);
                telemetry.addData("Pattern", "Y -> Flowing Rainbow");

            } else if (gamepad1.left_bumper) {
                prism.clearAllAnimations();
                telemetry.addData("Pattern", "Left Bumper -> Lights Off");
            }

            telemetry.addData("Prism ID", prism.getDeviceID());
            telemetry.update();
        }
    }
}
