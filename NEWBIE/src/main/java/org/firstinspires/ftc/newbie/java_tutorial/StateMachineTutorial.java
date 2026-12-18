package org.firstinspires.ftc.newbie.java_tutorial;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * ====================================================================
 * LESSON 3: STATE MACHINES & ENUMS IN FTC
 * ====================================================================
 * State Machines allow complex autonomous routines or multi-step TeleOp
 * actions (like "Intake -> Lift -> Extend -> Score") without blocking the
 * main loop with Thread.sleep().
 */
@TeleOp(name = "Tutorial 3: State Machines", group = "Java Tutorial")
public class StateMachineTutorial extends LinearOpMode {

    // Define the possible states using an Enum
    public enum RobotState {
        INTAKE,
        LIFTING,
        SCORING,
        RETRACTING
    }

    // Current State
    private RobotState currentState = RobotState.INTAKE;
    private final ElapsedTime stateTimer = new ElapsedTime();

    @Override
    public void runOpMode() {
        waitForStart();
        stateTimer.reset();

        while (opModeIsActive()) {

            // Switch statement handles transitions between states
            switch (currentState) {
                case INTAKE:
                    telemetry.addData("State", "1/4: Intaking Sample...");
                    if (gamepad1.a) { // Driver triggers lift sequence
                        currentState = RobotState.LIFTING;
                        stateTimer.reset();
                    }
                    break;

                case LIFTING:
                    telemetry.addData("State", "2/4: Raising Arm to Basket...");
                    // Automatically transition to SCORING after 1.5 seconds
                    if (stateTimer.seconds() > 1.5) {
                        currentState = RobotState.SCORING;
                        stateTimer.reset();
                    }
                    break;

                case SCORING:
                    telemetry.addData("State", "3/4: Opening Claws / Outtaking!");
                    if (stateTimer.seconds() > 0.8) {
                        currentState = RobotState.RETRACTING;
                        stateTimer.reset();
                    }
                    break;

                case RETRACTING:
                    telemetry.addData("State", "4/4: Returning Arm to Intake Position...");
                    if (stateTimer.seconds() > 1.2) {
                        currentState = RobotState.INTAKE;
                    }
                    break;
            }

            telemetry.addData("State Timer (sec)", "%.2f", stateTimer.seconds());
            telemetry.update();
        }
    }
}
