package org.firstinspires.ftc.teamcode.tele;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Position;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.util.List;
import java.util.Locale;

/**
 * TeleOp OpMode that tracks the robot's field position and orientation
 * using webcam AprilTag detections and displays telemetry feedback.
 */
@TeleOp(name = "AprilTag Position Tracker", group = "TeleOp")
public class AprilTagPositionTracker extends LinearOpMode {

    // Camera offset parameters relative to the center of the robot
    // Position(unit, x, y, z, acquisitionTime) -> x: right (+), y: forward (+), z: up (+) in inches
    private final Position cameraPosition = new Position(DistanceUnit.INCH, 0.0, 6.0, 8.0, 0);

    // YawPitchRollAngles(unit, yaw, pitch, roll, acquisitionTime)
    // Yaw: 0 (forward), +90 (left), -90 (right). Pitch: -90 (horizontal camera).
    private final YawPitchRollAngles cameraOrientation = new YawPitchRollAngles(
            AngleUnit.DEGREES, 0.0, -90.0, 0.0, 0
    );

    private AprilTagProcessor aprilTagProcessor;
    private VisionPortal visionPortal;

    @Override
    public void runOpMode() throws InterruptedException {
        // Initialize AprilTag vision portal
        initAprilTag();

        telemetry.addData("Status", "Initialized. Point webcam at AprilTags.");
        telemetry.addData("Camera Offset", "Y: %.1f in, Z: %.1f in", cameraPosition.y, cameraPosition.z);
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            // Process AprilTag telemetry and position tracking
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

        // Clean up vision portal resources
        if (visionPortal != null) {
            visionPortal.close();
        }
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

        telemetry.addLine("=== APRILTAG POSITION TRACKER ===");
        telemetry.addData("Vision State", visionPortal.getCameraState());
        telemetry.addData("FPS", "%.1f", visionPortal.getFps());
        telemetry.addData("# Tags Detected", detections.size());

        if (detections.isEmpty()) {
            telemetry.addLine("\n[!] No AprilTags visible.");
            return;
        }

        int validTagCount = 0;

        for (AprilTagDetection baseDetection : detections) {
            if (!(baseDetection instanceof AprilTagSingleDetection)) {
                continue;
            }
            AprilTagSingleDetection detection = (AprilTagSingleDetection) baseDetection;
            validTagCount++;

            telemetry.addLine(String.format(Locale.US, "\n--- TAG ID %d ---", detection.id));

            if (detection.metadata != null) {
                telemetry.addData("Tag Name", detection.metadata.name);

                // Robot Field Pose (Location of the robot relative to field origin)
                if (detection.robotPose != null) {
                    telemetry.addLine(">> ROBOT FIELD POSE <<");
                    telemetry.addData("Field X (Right)", "%.2f in", detection.robotPose.getPosition().x);
                    telemetry.addData("Field Y (Fwd)",   "%.2f in", detection.robotPose.getPosition().y);
                    telemetry.addData("Field Z (Up)",    "%.2f in", detection.robotPose.getPosition().z);
                    telemetry.addData("Heading (Yaw)",  "%.2f deg", detection.robotPose.getOrientation().getYaw(AngleUnit.DEGREES));
                    telemetry.addData("Pitch / Roll",   "P: %.1f°, R: %.1f°",
                            detection.robotPose.getOrientation().getPitch(AngleUnit.DEGREES),
                            detection.robotPose.getOrientation().getRoll(AngleUnit.DEGREES));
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

        if (validTagCount == 0) {
            telemetry.addLine("\n[!] No valid single tag detections in frame.");
        }
    }
}
