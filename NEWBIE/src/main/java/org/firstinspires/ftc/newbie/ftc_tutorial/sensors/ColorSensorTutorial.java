package org.firstinspires.ftc.newbie.ftc_tutorial.sensors;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.ColorSensor;

/**
 * ====================================================================
 * FTC SENSOR TUTORIAL 2: COLOR SENSORS
 * ====================================================================
 * Color sensors read Red, Green, Blue, and Alpha (brightness) levels.
 * Used for detecting game elements (Red/Blue alliance samples/pixels).
 */
@TeleOp(name = "FTC Sensor 2: Color Sensor Element Sorting", group = "FTC Sensors")
public class ColorSensorTutorial extends LinearOpMode {

    private ColorSensor colorSensor;

    @Override
    public void runOpMode() {
        colorSensor = hardwareMap.get(ColorSensor.class, "color_sensor");

        waitForStart();

        while (opModeIsActive()) {
            int red = colorSensor.red();
            int green = colorSensor.green();
            int blue = colorSensor.blue();

            // Determine element color
            String detectedColor = "UNKNOWN / NONE";
            if (red > blue && red > green && red > 100) {
                detectedColor = "RED SAMPLE";
            } else if (blue > red && blue > green && blue > 100) {
                detectedColor = "BLUE SAMPLE";
            } else if (red > 100 && green > 100 && blue < 50) {
                detectedColor = "YELLOW SAMPLE";
            }

            telemetry.addData("Detected Element", detectedColor);
            telemetry.addData("Red Value", red);
            telemetry.addData("Green Value", green);
            telemetry.addData("Blue Value", blue);
            telemetry.update();
        }
    }
}
