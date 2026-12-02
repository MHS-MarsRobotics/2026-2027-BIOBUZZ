package org.firstinspires.ftc.teamcode;

import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.SequentialAction;
import com.acmerobotics.roadrunner.TrajectoryActionBuilder;
import com.acmerobotics.roadrunner.Vector2d;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

public class PracticeFiles extends LinearOpMode {
        Pose2d initialPose = new Pose2d( 61.3,-14.4, Math.toRadians(180));

        MecanumDrive drive = new MecanumDrive(hardwareMap, initialPose);


        public void runOpMode() {
                TrajectoryActionBuilder tab1 = drive.actionBuilder(initialPose)
                        .splineTo(new Vector2d(-65, -53), Math.toRadians(225));


                waitForStart();

        if (isStopRequested()) return;

        Actions.runBlocking(new SequentialAction(
                tab1.build()));


    }
}

//Abe was practicing on this file