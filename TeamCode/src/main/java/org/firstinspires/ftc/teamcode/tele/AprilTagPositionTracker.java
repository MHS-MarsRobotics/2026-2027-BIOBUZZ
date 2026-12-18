package org.firstinspires.ftc.teamcode.tele;

import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.PoseVelocity2d;
import com.acmerobotics.roadrunner.Vector2d;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Position;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.teamcode.MecanumDrive;
import org.firstinspires.ftc.teamcode.PinpointLocalizer;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.util.List;
import java.util.Locale;

/**
 * TeleOp OpMode combining Field-Centric Mecanum driving with AprilTag vision position tracking.
 * <p>
 * Controls:
 * - Gamepad 1 Left Stick: Field-centric translation (Forward/Backward, Strafe Left/Right)
 * - Gamepad 1 Right Stick: Rotation
 * - Gamepad 1 Right Trigger / Bumper: Speed Multiplier (50% / 25% speed)
 * - Gamepad 1 Options Button: Reset zero-heading orientation
 * - Gamepad 1 D-Pad Down / Up: Pause / Resume webcam streaming
 */
@TeleOp(name = "AprilTag Position Tracker & Field Drive", group = "TeleOp")
public class AprilTagPositionTracker extends LinearOpMode {

    // Camera offset parameters relative to the center of the robot
    // Position(unit, x, y, z, acquisitionTime) -> x: right (+), y: forward (+), z: up (+) in inches
    private final Position cameraPosition = new Position(DistanceUnit.INCH, 0.0, 6.0, 8.0, 0);

    // YawPitchRollAngles(unit, yaw, pitch, roll, acquisitionTime)
    // Yaw: 0 (forward), +90 (left), -90 (right). Pitch: -90 (horizontal camera).
    private final YawPitchRollAngles cameraOrientation = new YawPitchRollAngles(
            AngleUnit.DEGREES, 0.0, -90.0, 0.0, 0
    );

    private MecanumDrive drive;
    private AprilTagProcessor aprilTagProcessor;
    private VisionPortal visionPortal;

    @Override
    public void runOpMode() throws InterruptedException {
        // Initialize MecanumDrive drivetrain hardware and localizer
        drive = new MecanumDrive(hardwareMap, new Pose2d(0, 0, 0));

        // Initialize AprilTag vision portal
        initAprilTag();

        telemetry.addData("Status", "Initialized. Driving Ready.");
        telemetry.addData("Camera Offset", "Y: %.1f in, Z: %.1f in", cameraPosition.y, cameraPosition.z);
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // Update drivetrain localizer pose estimate
            drive.updatePoseEstimate();

            // Perform Field-Centric Drive Controls
            handleFieldCentricDrive();

            // Process AprilTag vision telemetry and position tracking
            displayPositionTelemetry();

            // Handle gamepad controls for camera streaming
            if (gamepad1.dpad_down) {
                visionPortal.stopStreaming();
            } else if (gamepad1.dpad_up) {
                visionPortal.resumeStreaming();
            }

            telemetry.update();
            sleep(20);
        }

        // Clean up vision portal resources on stop
        if (visionPortal != null) {
            visionPortal.close();
        }
    }

    /**
     * Handles Field-Centric Mecanum drive calculations and motor power output.
     */
    private void handleFieldCentricDrive() {
        Pose2d currentPose = drive.localizer.getPose();
        double botHeading = currentPose.heading.toDouble();

        // Reset heading on Options button press
        if (gamepad1.options) {
            if (drive.localizer instanceof PinpointLocalizer) {
                ((PinpointLocalizer) drive.localizer).driver.resetPosAndIMU();
            }
            drive.localizer.setPose(new Pose2d(currentPose.position, 0));
        }

        // Speed multiplier settings
        double speedMultiplier;
        if (gamepad1.right_bumper) {
            speedMultiplier = 0.25;
        } else if (gamepad1.right_trigger > 0) {
            speedMultiplier = 0.5;
        } else {
            speedMultiplier = 1.0;
        }

        // Joystick inputs
        double y = -gamepad1.left_stick_y * speedMultiplier;
        double x = -gamepad1.left_stick_x * speedMultiplier;
        double rx = -gamepad1.right_stick_x * speedMultiplier;

        // Rotate joystick vector counter to robot's heading for Field-Centric drive
        double rotationAngle = -botHeading;
        double rotatedX = y * Math.cos(rotationAngle) - x * Math.sin(rotationAngle);
        double rotatedY = y * Math.sin(rotationAngle) + x * Math.cos(rotationAngle);

        drive.setDrivePowers(new PoseVelocity2d(
                new Vector2d(rotatedX, rotatedY),
                rx
        ));

        telemetry.addLine("=== FIELD CENTRIC DRIVE ===");
        telemetry.addData("Speed Scale", "%.0f%%", speedMultiplier * 100);
        telemetry.addData("Drive Pose X,Y", "X: %.2f in, Y: %.2f in", currentPose.position.x, currentPose.position.y);
        telemetry.addData("Drive Heading", "%.2f deg", Math.toDegrees(botHeading));
    }

    /**
     * Initializes the AprilTag processor and VisionPortal.
     */
    private void initAprilTag() {
        aprilTagProcessor = new AprilTagProcessor.Builder()
                .setCameraPose(cameraPosition, cameraOrientation)
                .setOutputUnits(DistanceUnit.INCH, AngleUnit.DEGREES)
                .build();

        VisionPortal.Builder builder = new VisionPortal.Builder();
        builder.setCamera(hardwareMap.get(WebcamName.class, "Webcam 1"));
        builder.addProcessor(aprilTagProcessor);

        visionPortal = builder.build();
    }

    /**
     * Retrieves AprilTag detections and formats position & orientation telemetry.
     */
    private void displayPositionTelemetry() {
        List<AprilTagDetection> detections = aprilTagProcessor.getDetections();

        telemetry.addLine("\n=== APRILTAG VISION TRACKER ===");
        telemetry.addData("Vision State", visionPortal.getCameraState());
        telemetry.addData("FPS", "%.1f", visionPortal.getFps());
        telemetry.addData("# Tags Detected", detections.size());

        if (detections.isEmpty()) {
            telemetry.addLine("[!] No AprilTags visible.");
            return;
        }

        boolean foundSingleDetection = false;

        for (AprilTagDetection baseDetection : detections) {
            if (!(baseDetection instanceof AprilTagSingleDetection)) {
                continue;
            }
            AprilTagSingleDetection detection = (AprilTagSingleDetection) baseDetection;
            foundSingleDetection = true;

            telemetry.addLine(String.format(Locale.US, "--- TAG ID %d ---", detection.id));

            if (detection.metadata != null) {
                telemetry.addData("Tag Name", detection.metadata.name);

                // Robot Field Pose (Location of the robot relative to field origin)
                if (detection.robotPose != null) {
                    telemetry.addLine(">> APRILTAG FIELD POSE <<");
                    telemetry.addData("Field X (Right)", "%.2f in", detection.robotPose.getPosition().x);
                    telemetry.addData("Field Y (Fwd)",   "%.2f in", detection.robotPose.getPosition().y);
                    telemetry.addData("Field Z (Up)",    "%.2f in", detection.robotPose.getPosition().z);
                    telemetry.addData("Heading (Yaw)",  "%.2f deg", detection.robotPose.getOrientation().getYaw(AngleUnit.DEGREES));
                }

                // Camera to Tag Relative Position (FTC Pose)
                if (detection.ftcPose != null) {
                    telemetry.addLine(">> TAG RELATIVE POSE <<");
                    telemetry.addData("Range (Dist)",  "%.2f in", detection.ftcPose.range);
                    telemetry.addData("Bearing",       "%.2f deg", detection.ftcPose.bearing);
                    telemetry.addData("Elevation",     "%.2f deg", detection.ftcPose.elevation);
                    telemetry.addData("Relative X/Y/Z", "X: %.1f, Y: %.1f, Z: %.1f in",
                            detection.ftcPose.x, detection.ftcPose.y, detection.ftcPose.z);
                }
            } else {
                telemetry.addData("Status", "Unknown Tag Metadata");
                if (detection.center != null) {
                    telemetry.addData("Center Pixels", "X: %.0f, Y: %.0f", detection.center.x, detection.center.y);
                }
            }
        }

        if (!foundSingleDetection) {
            telemetry.addLine("[!] No valid single tag detections in frame.");
        }
    }
}
