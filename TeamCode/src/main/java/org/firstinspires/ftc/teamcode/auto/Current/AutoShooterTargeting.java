package org.firstinspires.ftc.teamcode.auto.Current;

import androidx.annotation.NonNull;

import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.SequentialAction;
import com.acmerobotics.roadrunner.TrajectoryActionBuilder;
import com.acmerobotics.roadrunner.Vector2d;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.MecanumDrive;

/**
 * Autonomous OpMode that automatically determines:
 *  1. Which side of the field to shoot from (Left vs. Right) based on position
 *  2. Goal distance and aim heading orientation
 *  3. Dynamic Flywheel Power based on distance interpolation
 */
@Autonomous(name = "Auto: Shooter Targeting & Side Selection", group = "Autonomous")
public class AutoShooterTargeting extends LinearOpMode {

    // Center Goal Field Coordinates (Inches)
    private static final Vector2d GOAL_POSITION = new Vector2d(72.0, 0.0);

    // Pre-calculated Shooting Spot Options
    private static final Vector2d LEFT_SHOOTING_SPOT = new Vector2d(-36.0, 24.0);
    private static final Vector2d RIGHT_SHOOTING_SPOT = new Vector2d(-36.0, -24.0);

    private ShooterMechanism shooter;

    public enum ShootingSide {
        LEFT_SIDE,
        RIGHT_SIDE
    }

    /**
     * Shooter Hardware Mechanism with Custom RoadRunner Actions
     */
    public class ShooterMechanism {
        private final DcMotorEx flywheel;
        private final DcMotorEx intake;

        public ShooterMechanism() {
            flywheel = hardwareMap.get(DcMotorEx.class, "fly");
            intake = hardwareMap.get(DcMotorEx.class, "intake");

            flywheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
            intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        }

        // Action: Spin Flywheel & Feed Intake
        public class SpinShooterAction implements Action {
            private final double power;

            public SpinShooterAction(double power) {
                this.power = power;
            }

            @Override
            public boolean run(@NonNull TelemetryPacket packet) {
                flywheel.setPower(power);
                intake.setPower(-1.0);
                return false;
            }
        }

        public Action spinShooter(double power) {
            return new SpinShooterAction(power);
        }
    }

    @Override
    public void runOpMode() throws InterruptedException {
        // STEP 1: Initialize Robot Pose and Drive Hardware
        Pose2d initialPose = new Pose2d(-56.0, -48.0, Math.toRadians(0));
        MecanumDrive drive = new MecanumDrive(hardwareMap, initialPose);

        // Try initializing shooter mechanism
        try {
            shooter = new ShooterMechanism();
        } catch (Exception e) {
            telemetry.addData("Shooter Status", "Hardware not fully configured; using drive only.");
        }

        telemetry.addData("Status", "Initialized. Waiting for START.");
        telemetry.update();

        waitForStart();

        if (isStopRequested()) return;

        // STEP 2: Update Pose Estimate from Localizer (Pinpoint Computer / IMU)
        drive.updatePoseEstimate();
        Pose2d currentPose = drive.localizer.getPose();

        // STEP 3: Determine Which Side to Shoot From (Left vs Right Side)
        ShootingSide selectedSide = determineShootingSide(currentPose);
        Vector2d targetWayPoint = (selectedSide == ShootingSide.LEFT_SIDE) ? LEFT_SHOOTING_SPOT : RIGHT_SHOOTING_SPOT;

        // STEP 4: Calculate Target Distance and Aim Heading Angle
        double shotDistance = currentPose.position.minus(GOAL_POSITION).norm(); // Distance in inches
        double aimHeadingRad = Math.atan2(GOAL_POSITION.y - targetWayPoint.y, GOAL_POSITION.x - targetWayPoint.x);

        // STEP 5: Calculate Distance-Based Flywheel Speed
        double flywheelPower = calculateFlywheelPower(shotDistance);

        // Telemetry Reporting
        telemetry.addLine("=== AUTONOMOUS TARGETING DECISIONS ===");
        telemetry.addData("Selected Shooting Side", selectedSide);
        telemetry.addData("Waypoint Coordinates", "X: %.1f, Y: %.1f", targetWayPoint.x, targetWayPoint.y);
        telemetry.addData("Calculated Distance", "%.2f inches", shotDistance);
        telemetry.addData("Calculated Aim Heading", "%.2f deg", Math.toDegrees(aimHeadingRad));
        telemetry.addData("Calculated Flywheel Power", "%.2f", flywheelPower);
        telemetry.update();

        // STEP 6: Build RoadRunner Trajectories for Auto Execution
        TrajectoryActionBuilder trajectoryToShootingSpot = drive.actionBuilder(initialPose)
                .strafeToLinearHeading(targetWayPoint, aimHeadingRad);

        // Build Sequential Action Flow
        Action autoSequence;
        if (shooter != null) {
            autoSequence = new SequentialAction(
                    trajectoryToShootingSpot.build(),        // 1. Drive to side shooting spot
                    shooter.spinShooter(flywheelPower)        // 2. Power up flywheel based on distance & fire
            );
        } else {
            autoSequence = trajectoryToShootingSpot.build();
        }

        // Run Autonomous Sequence
        Actions.runBlocking(autoSequence);
    }

    /**
     * Determines which side of the field to shoot from based on relative Y displacement.
     */
    private ShootingSide determineShootingSide(Pose2d robotPose) {
        double deltaY = GOAL_POSITION.y - robotPose.position.y;
        if (deltaY >= 0) {
            return ShootingSide.LEFT_SIDE;
        } else {
            return ShootingSide.RIGHT_SIDE;
        }
    }

    /**
     * Calculates required flywheel power (negative power for shooting motor) based on distance.
     */
    private double calculateFlywheelPower(double distanceInches) {
        // Distance (inches) -> Flywheel Power mapping
        if (distanceInches <= 48.0) {
            return -0.60; // Lower power for close distance
        } else if (distanceInches <= 72.0) {
            return -0.75; // Medium power for mid distance
        } else if (distanceInches <= 96.0) {
            return -0.88; // Higher power for far distance
        } else {
            return -0.95; // Full power
        }
    }
}
