package org.firstinspires.ftc.newbie.optional;

import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.Vector2d;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/**
 * ====================================================================
 * OPTIONAL EXTRAS 1: ROADRUNNER 1.0 TRAJECTORY CONCEPTS
 * ====================================================================
 * RoadRunner 1.0 is an advanced motion planning library that generates
 * spline trajectories, acceleration profiles, and localizer tracking
 * (using Pinpoint, OTOS, or Dead Wheel Odometry pods).
 */
@TeleOp(name = "Optional 1: RoadRunner 1.0 Concepts", group = "Optional Extras")
public class RoadRunnerGuide extends LinearOpMode {

    @Override
    public void runOpMode() {
        // Define starting pose: X = 0 inches, Y = 0 inches, Heading = 0 degrees (0 radians)
        Pose2d startPose = new Pose2d(0, 0, Math.toRadians(0));

        telemetry.addData("RoadRunner Status", "Pose2d Initialized");
        telemetry.addData("Start X (in)", startPose.position.x);
        telemetry.addData("Start Y (in)", startPose.position.y);
        telemetry.addData("Start Heading (deg)", Math.toDegrees(startPose.heading.toDouble()));
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // Calculate a target vector offset (24 inches forward, 12 inches left)
            Vector2d targetVector = new Vector2d(24.0, 12.0);

            telemetry.addData("Target Vector X", targetVector.x);
            telemetry.addData("Target Vector Y", targetVector.y);
            telemetry.addData("Vector Distance to Origin", "%.2f inches", targetVector.norm());
            telemetry.update();
        }
    }
}
