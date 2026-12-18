package org.firstinspires.ftc.newbie.java_tutorial;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/**
 * ====================================================================
 * LESSON 1: JAVA BASICS FOR FTC ROBOTICS
 * ====================================================================
 * This tutorial covers fundamental Java concepts used in every FTC OpMode:
 *  1. Primitive Data Types (double, int, boolean, String)
 *  2. Conditional Statements (if, else if, else)
 *  3. Loops (while, for)
 *  4. Methods / Functions
 */
@TeleOp(name = "Tutorial 1: Java Basics", group = "Java Tutorial")
public class JavaBasics extends LinearOpMode {

    // 1. VARIABLES & DATA TYPES
    // double: Decimal numbers (used for motor powers, servo positions)
    double motorPower = 0.5;

    // int: Whole numbers (used for encoder tick targets, loop counts)
    int targetTicks = 1000;

    // boolean: true or false (used for button states, sensor toggles)
    boolean isGripperOpen = false;

    // String: Text (used for telemetry status messages)
    String robotName = "BioBuzz 2026";

    @Override
    public void runOpMode() {
        // Telemetry prints information to the Driver Station screen
        telemetry.addData("Robot Name", robotName);
        telemetry.addData("Initial Power", motorPower);
        telemetry.update();

        // Wait for the driver to press START on the Driver Station
        waitForStart();

        // Main Robot Loop - runs continuously while the OpMode is active
        while (opModeIsActive()) {

            // 2. CONDITIONAL STATEMENTS (if / else)
            if (gamepad1.a) {
                // If button A is pressed, set full power
                motorPower = 1.0;
            } else if (gamepad1.b) {
                // If button B is pressed, set half power
                motorPower = 0.5;
            } else {
                // Otherwise, stop the motor
                motorPower = 0.0;
            }

            // 3. CALLING A METHOD
            double calculatedSpeed = calculateScaledSpeed(motorPower, 0.8);

            // Display telemetry
            telemetry.addData("Current Power", motorPower);
            telemetry.addData("Scaled Speed (80%)", calculatedSpeed);
            telemetry.addData("Button A Pressed?", gamepad1.a);
            telemetry.update();
        }
    }

    /**
     * 4. HELPER METHOD
     * Takes a base power and a scaling factor and returns the adjusted speed.
     */
    public double calculateScaledSpeed(double basePower, double scaleFactor) {
        return basePower * scaleFactor;
    }
}
