package org.firstinspires.ftc.teamcode.auto.Current;

import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.SequentialAction;
import com.acmerobotics.roadrunner.TrajectoryActionBuilder;
import com.acmerobotics.roadrunner.Vector2d;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.NewBotMecanumDrive;

import java.util.function.DoubleSupplier;

@Autonomous(name = "NewBot Olympian 3X Auto Shooter", group = "Autonomous")
public class NewBotAutoShooting3X extends LinearOpMode {

    // Calibrated continuous shooting power for NewBOT
    private static final double CONTINUOUS_SHOOTING_POWER = 0.73;

    // 20-second automatic safety timeout for shooterAction before beginning driveToParking
    private static final long SHOOTER_TIMEOUT_MS = 20000; // 20 Seconds (20,000 ms)

    @Override
    public void runOpMode() {
        Pose2d initialPose = new Pose2d(-63, 11.6, Math.toRadians(0));
        NewBotMecanumDrive drive = new NewBotMecanumDrive(hardwareMap, initialPose);

        // Hardware devices mapped directly from MainDrive
        DcMotorEx pollen = hardwareMap.get(DcMotorEx.class, "pollen");
        DcMotorEx nectar = hardwareMap.get(DcMotorEx.class, "nectar");
        DcMotor intake = hardwareMap.get(DcMotor.class, "intake");

        DcMotor feeder1 = null;
        CRServo feeder1Servo = null;
        Servo feeder2 = null;

        try { feeder1 = hardwareMap.get(DcMotor.class, "feeder1"); } catch (Exception ignored) {}
        try { feeder1Servo = hardwareMap.get(CRServo.class, "feeder1.1"); } catch (Exception ignored) {}
        try { feeder2 = hardwareMap.get(Servo.class, "feeder2"); } catch (Exception ignored) {}

        // Hardware directions mapped directly from MainDrive
        intake.setDirection(DcMotorSimple.Direction.REVERSE);
        nectar.setDirection(DcMotorSimple.Direction.REVERSE);
        if (feeder1Servo != null) {
            feeder1Servo.setDirection(DcMotorSimple.Direction.REVERSE);
        }

        // Limelight 3A setup
        Limelight3A limelight = null;
        try {
            limelight = hardwareMap.get(Limelight3A.class, "limelight");
            limelight.setPollRateHz(100);
            limelight.pipelineSwitch(0);
            limelight.start();
        } catch (Exception ignored) {}

        final Limelight3A activeLimelight = limelight;

        // Trajectory to shooting position
        TrajectoryActionBuilder driveToShootingSpot = drive.actionBuilder(initialPose)
                .strafeTo(new Vector2d(-59, 11.6));

        // Trajectory to parking spot
        TrajectoryActionBuilder driveToParking = drive.actionBuilder(new Pose2d(-63, 11.6, Math.toRadians(0)))
                .turnTo(Math.toRadians(90))
                .splineTo(new Vector2d(0, 40), Math.toRadians(0))
                .splineTo(new Vector2d(36, 63), Math.toRadians(90))
                .strafeTo(new Vector2d(40, 59));

        // Continuous Flywheel Power Supplier: Maintained at 0.73 continuously
        DoubleSupplier continuousPowerSupplier = () -> CONTINUOUS_SHOOTING_POWER;

        // Create 3X Shooting Action with 20-second automatic timer to trigger driveToParking
        NewBotShooterAction shooterAction = new NewBotShooterAction(
                pollen, intake, feeder1, feeder1Servo, feeder2,
                continuousPowerSupplier, 150.0, 4, SHOOTER_TIMEOUT_MS
        );

        waitForStart();

        if (isStopRequested()) return;

        // Run RoadRunner sequence: Drive to shooting spot -> Shooter Action (max 20s) -> Drive to Parking
        Actions.runBlocking(new SequentialAction(
                driveToShootingSpot.build(),
                shooterAction,
                driveToParking.build()
        ));

        if (activeLimelight != null) {
            activeLimelight.stop();
        }
    }
}
