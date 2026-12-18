package org.firstinspires.ftc.newbie.java_tutorial;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/**
 * ====================================================================
 * LESSON 2: OBJECT-ORIENTED PROGRAMMING (OOP) IN FTC
 * ====================================================================
 * In FTC, we group robot subsystems (like Arms, Intakes, and Drivetrains)
 * into Java Classes. This keeps our OpModes clean and modular!
 */
@TeleOp(name = "Tutorial 2: OOP Subsystems", group = "Java Tutorial")
public class ObjectOrientedBasics extends LinearOpMode {

    // Simple Intake Subsystem Class
    public static class IntakeSubsystem {
        private double power = 0.0;
        private boolean isIntaking = false;

        // Constructor
        public IntakeSubsystem() {}

        public void startIntake() {
            this.power = 1.0;
            this.isIntaking = true;
        }

        public void stopIntake() {
            this.power = 0.0;
            this.isIntaking = false;
        }

        public void reverseIntake() {
            this.power = -0.5;
            this.isIntaking = false;
        }

        public double getPower() {
            return power;
        }

        public boolean isIntaking() {
            return isIntaking;
        }
    }

    @Override
    public void runOpMode() {
        // Instantiate the Intake Subsystem Object
        IntakeSubsystem intake = new IntakeSubsystem();

        waitForStart();

        while (opModeIsActive()) {
            if (gamepad1.right_trigger > 0.1) {
                intake.startIntake();
            } else if (gamepad1.left_trigger > 0.1) {
                intake.reverseIntake();
            } else {
                intake.stopIntake();
            }

            telemetry.addData("Intake Power", intake.getPower());
            telemetry.addData("Is Intaking?", intake.isIntaking());
            telemetry.update();
        }
    }
}
