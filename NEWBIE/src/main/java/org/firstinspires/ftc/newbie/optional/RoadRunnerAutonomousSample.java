package org.firstinspires.ftc.newbie.optional;

import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.Vector2d;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.MecanumDrive;

/**
 * ====================================================================
 * OPTIONAL EXTRAS 4: ROADRUNNER 1.0 AUTONOMOUS TRAJECTORY ROUTINE
 * ====================================================================
 * Demonstrates an action-based RoadRunner 1.0 trajectory builder
 * for smooth 2D spline paths!
 */
@Autonomous(name = "Optional 4: RoadRunner Auto Trajectory", group = "Optional Extras")
public class RoadRunnerAutonomousSample extends LinearOpMode {

    @Override
    public void runOpMode() {
        Pose2d initialPose = new Pose2d(0, 0, Math.toRadians(0));
        MecanumDrive drive = new MecanumDrive(hardwareMap, initialPose);

        telemetry.addData("Status", "RoadRunner Trajectories Built!");
        telemetry.update();

        waitForStart();

        if (isStopRequested()) return;

        // Execute trajectory sequence: Spline to (30, 20), turn 90 deg, drive to (48, 0)
        Actions.runBlocking(
            drive.actionBuilder(initialPose)
                    .strafeTo(new Vector2d(35,-12))
                    .waitSeconds(1)
                    .turnTo(Math.toRadians(270))
                    .splineToSplineHeading(new Pose2d(-30.5,-63,Math.toRadians(90)),Math.toRadians(270))
                .build()
        );

        telemetry.addData("Status", "Trajectory Complete!");
        telemetry.update();
    }
}
