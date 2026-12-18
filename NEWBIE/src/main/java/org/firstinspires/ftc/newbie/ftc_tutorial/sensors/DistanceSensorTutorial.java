package org.firstinspires.ftc.newbie.ftc_tutorial.sensors;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

/**
 * ====================================================================
 * FTC SENSOR TUTORIAL 1: DISTANCE SENSORS
 * ====================================================================
 * Distance Sensors measure distance to walls, game elements, or robots
 * using laser / Time-of-Flight (ToF) or ultrasonic pulses.
 */
@TeleOp(name = "FTC Sensor 1: Laser Distance Sensor", group = "FTC Sensors")
public class DistanceSensorTutorial extends LinearOpMode {

    private DistanceSensor distanceSensor;

    @Override
    public void runOpMode() {
        distanceSensor = hardwareMap.get(DistanceSensor.class, "distance_sensor");

        waitForStart();

        while (opModeIsActive()) {
            // Read distance in inches and centimeters
            double distanceInches = distanceSensor.getDistance(DistanceUnit.INCH);
            double distanceCm = distanceSensor.getDistance(DistanceUnit.CM);

            // Trigger an action if robot gets closer than 3 inches
            if (distanceInches < 3.0) {
                telemetry.addData("WARNING", "Too close to wall!");
            } else {
                telemetry.addData("Status", "Safe distance");
            }

            telemetry.addData("Distance (Inches)", "%.2f in", distanceInches);
            telemetry.addData("Distance (cm)", "%.2f cm", distanceCm);
            telemetry.update();
        }
    }
}
