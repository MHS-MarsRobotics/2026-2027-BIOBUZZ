package org.firstinspires.ftc.teamcode.tele;

// Imports for FTC Dashboard
import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;

// Imports for Road Runner
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.PoseVelocity2d;
import com.acmerobotics.roadrunner.Vector2d;

// Imports for Limelight
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.hardware.limelightvision.Limelight3A;

// Imports for FTC SDK
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;

// Import your own MecanumDrive class and Drawing helper
import org.firstinspires.ftc.teamcode.Drawing;
import org.firstinspires.ftc.teamcode.NewBotMecanumDrive;
import org.firstinspires.ftc.teamcode.PinpointLocalizer;

import java.util.List;

@TeleOp(name = "NEW BOT Main Drive Test")
public class NewBOTOlympMainDriveTest extends LinearOpMode {

    // Fresh Battery Reference Voltage for Calibrated Powers
    private static final double NOMINAL_VOLTAGE = 13.5;

    // Distance Interpolation Calibration Constants
    private static final double MIN_DIST_INCHES = 43.0;
    private static final double MAX_DIST_INCHES = 125.0;

    private static final double MIN_NECTAR_POWER = 0.65;
    private static final double MAX_NECTAR_POWER = 0.76;

    private static final double MIN_POLLEN_POWER = 0.61;
    private static final double MAX_POLLEN_POWER = 0.73;

    @Override
    public void runOpMode() throws InterruptedException {
        // Stream text telemetry simultaneously to Driver Station and FTC Dashboard
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        // Initialize the MecanumDrive class, which handles hardware setup and PinpointLocalizer
        NewBotMecanumDrive drive = new NewBotMecanumDrive(hardwareMap, new Pose2d(0, 0, 0));
        DcMotor feeder1 = hardwareMap.dcMotor.get("feeder1");
        CRServo feeder1_servo = hardwareMap.crservo.get("feeder1.1");
        Servo feeder2 = hardwareMap.servo.get("feeder2");
        DcMotorEx nectar = (DcMotorEx) hardwareMap.dcMotor.get("nectar");
        DcMotorEx pollen = (DcMotorEx) hardwareMap.dcMotor.get("pollen");
        DcMotor intake = hardwareMap.dcMotor.get("intake");
        VoltageSensor batteryVoltageSensor = hardwareMap.voltageSensor.iterator().next();

        // Optional Limelight 3A setup
        Limelight3A limelight = null;
        try {
            limelight = hardwareMap.get(Limelight3A.class, "limelight");
            limelight.setPollRateHz(100); // Poll Limelight vision data at 100 Hz
            limelight.pipelineSwitch(0);
            limelight.start();

            // Stream live Limelight 3A video stream to FTC Dashboard / Driver Station camera stream (30 FPS)
            FtcDashboard.getInstance().startCameraStream(limelight, 30);
        } catch (Exception e) {
            telemetry.addData("Limelight Status", "Not found or failed to initialize.");
        }

        intake.setDirection(DcMotorSimple.Direction.REVERSE);
        nectar.setDirection(DcMotorSimple.Direction.REVERSE);
        feeder1_servo.setDirection(DcMotorSimple.Direction.REVERSE);

        boolean isFieldCentric = true;
        boolean lastBackPressed = false;

        boolean pollenflywheelActive = false;
        boolean nectarflywheelActive = false;
        boolean lastLBpressed = false;
        boolean lastRBpressed = false;

        // Separate base flywheel powers and increment step
        double basePower_pollen = 0.65;
        double basePower_nectar = 0.65;
        double powerStep = 0.02;

        // Button debounce states
        boolean lastDpadUpPressed = false;
        boolean lastDpadDownPressed = false;
        boolean lastYPressedG2 = false;
        boolean lastAPressedG2 = false;

        boolean intakeActive = false;
        boolean lastBPressed = false;

        // Limelight Auto Flywheel Mode Toggle (Gamepad 2 Options)
        boolean useLimelight = false;
        boolean lastOptionsPressedG2 = false;

        waitForStart();

        if (isStopRequested()) return;

        while (opModeIsActive()) {
            // CRITICAL: Update the localizer's position estimate from the Pinpoint computer in every loop
            drive.updatePoseEstimate();

            Pose2d currentPose = drive.localizer.getPose();
            double botHeading = currentPose.heading.toDouble();

            // Measure current battery voltage & compute compensation scaling factor
            double currentVoltage = batteryVoltageSensor.getVoltage();
            double voltageScale = (currentVoltage > 8.0) ? (NOMINAL_VOLTAGE / currentVoltage) : 1.0;

            // Gamepad 1 Back Button: Toggle between Field-Centric and Robot-Centric Drive Modes
            if (gamepad1.back && !lastBackPressed) {
                isFieldCentric = !isFieldCentric;
            }
            lastBackPressed = gamepad1.back;

            // Reset heading on options button press (Gamepad 1 Options)
            if (gamepad1.options) {
                if (drive.localizer instanceof PinpointLocalizer) {
                    ((PinpointLocalizer) drive.localizer).driver.resetPosAndIMU();
                }
                drive.localizer.setPose(new Pose2d(currentPose.position, 0));
            }

            // Gamepad 2 Options Button: Toggle Limelight Auto Flywheel Power for distance
            if (gamepad2.options && !lastOptionsPressedG2) {
                useLimelight = !useLimelight;
            }
            lastOptionsPressedG2 = gamepad2.options;

            double limelightDistanceInches = -1.0;
            boolean limelightTargetValid = false;
            LLResult latestLimelightResult = null;

            if (limelight != null) {
                latestLimelightResult = limelight.getLatestResult();
                if (latestLimelightResult != null && latestLimelightResult.isValid()) {
                    limelightTargetValid = true;
                    limelightDistanceInches = calculateLimelightDistance(latestLimelightResult);
                }
            }

            double autoPowerNectar = basePower_nectar;
            double autoPowerPollen = basePower_pollen;

            // Use calculated Limelight distance to calculate flywheel target powers
            if (useLimelight && limelightTargetValid && limelightDistanceInches > 0) {
                autoPowerNectar = calculateNectarPowerFromDistance(limelightDistanceInches);
                autoPowerPollen = calculatePollenPowerFromDistance(limelightDistanceInches);
            }

            // Apply Battery Voltage Compensation Scaling to Base/Auto Powers
            double compPowerNectar = autoPowerNectar * voltageScale;
            double compPowerPollen = autoPowerPollen * voltageScale;

            double speedMultiplier;
            if (gamepad1.right_bumper) {
                speedMultiplier = 0.25;
            } else if (gamepad1.right_trigger > 0) {
                speedMultiplier = 0.5;
            } else {
                speedMultiplier = 1.0;
            }

            // Driver joystick inputs
            double forward = -gamepad1.left_stick_y * speedMultiplier;
            double strafe = -gamepad1.left_stick_x * speedMultiplier;
            double rx = -gamepad1.right_stick_x * speedMultiplier;

            Vector2d driveVector;

            if (isFieldCentric) {
                // Rotate movement vector counter to robot's heading for Field-Centric drive
                double rotationAngle = -botHeading;
                double rotatedX = forward * Math.cos(rotationAngle) - strafe * Math.sin(rotationAngle);
                double rotatedY = forward * Math.sin(rotationAngle) + strafe * Math.cos(rotationAngle);
                driveVector = new Vector2d(rotatedX, rotatedY);
            } else {
                // Use raw forward/strafe inputs directly for Robot-Centric drive
                driveVector = new Vector2d(forward, strafe);
            }

            drive.setDrivePowers(new PoseVelocity2d(
                    driveVector,
                    rx
            ));

            // Gamepad 2 Back Button Hold: Reverses direction of mechanisms when held
            double dirMultiplier = gamepad2.back ? -1.0 : 1.0;

            // Gamepad 2: Pollen Power Adjustment (D-Pad Up / D-Pad Down)
            if (gamepad2.dpad_up && !lastDpadUpPressed) {
                basePower_pollen = Math.min(1.0, basePower_pollen + powerStep);
            }
            lastDpadUpPressed = gamepad2.dpad_up;

            if (gamepad2.dpad_down && !lastDpadDownPressed) {
                basePower_pollen = Math.max(0.0, basePower_pollen - powerStep);
            }
            lastDpadDownPressed = gamepad2.dpad_down;

            // Gamepad 2: Nectar Power Adjustment (Y / A)
            if (gamepad2.y && !lastYPressedG2) {
                basePower_nectar = Math.min(1.0, basePower_nectar + powerStep);
            }
            lastYPressedG2 = gamepad2.y;

            if (gamepad2.a && !lastAPressedG2) {
                basePower_nectar = Math.max(0.0, basePower_nectar - powerStep);
            }
            lastAPressedG2 = gamepad2.a;

            // Gamepad 2 Left/Right Stick Y Modifiers
            double modifier_nectar = -gamepad2.right_stick_y * 0.25; // Stick modifier range ±0.25
            double modifier_pollen = -gamepad2.left_stick_y * 0.25;  // Stick modifier range ±0.25

            // Total Flywheel Power = Voltage Compensated Power + Stick Modifier (Clamped strictly between MIN and MAX power limits)
            double totalPower_nectar = Math.max(MIN_NECTAR_POWER, Math.min(MAX_NECTAR_POWER, compPowerNectar + modifier_nectar));
            double totalPower_pollen = Math.max(MIN_POLLEN_POWER, Math.min(MAX_POLLEN_POWER, compPowerPollen + modifier_pollen));

            // Toggle Intake Control (Gamepad 2 B) - Direction reversed when gamepad2.back held
            if (gamepad2.b && !lastBPressed) {
                intakeActive = !intakeActive;
            }
            lastBPressed = gamepad2.b;

            if (intakeActive) {
                intake.setPower(dirMultiplier);
            } else {
                intake.setPower(0);
            }

            // Toggle Flywheel Control (Left Bumper for Pollen)
            if (gamepad2.left_bumper && !lastLBpressed) {
                pollenflywheelActive = !pollenflywheelActive;
            }
            lastLBpressed = gamepad2.left_bumper;

            if (pollenflywheelActive) {
                feeder1_servo.setPower(1);
                pollen.setPower(totalPower_pollen * dirMultiplier);
            } else {
                pollen.setPower(0);
                feeder1_servo.setPower(0);
            }

            // Toggle Flywheel Control (Right Bumper for Nectar)
            if (gamepad2.right_bumper && !lastRBpressed) {
                nectarflywheelActive = !nectarflywheelActive;
            }
            lastRBpressed = gamepad2.right_bumper;

            if (nectarflywheelActive) {
                nectar.setPower(totalPower_nectar * dirMultiplier);
            } else {
                nectar.setPower(0);
            }

            // Right trigger for feeder 1, which is pollen
            if (gamepad2.left_trigger > 0.1) {
                feeder1.setPower(1);
            } else {
                feeder1.setPower(0);
            }

            // Left trigger for feeder 2, which is nectar
            if (gamepad2.right_trigger > 0.1) {
                feeder2.setPosition(0.7);
            } else {
                feeder2.setPosition(1);
            }

            // --- STREAM PACKETS AND FIELD OVERLAY TO FTC DASHBOARD ---
            TelemetryPacket dashboardPacket = new TelemetryPacket();
            dashboardPacket.put("Robot X (in)", currentPose.position.x);
            dashboardPacket.put("Robot Y (in)", currentPose.position.y);
            dashboardPacket.put("Robot Heading (deg)", Math.toDegrees(botHeading));
            dashboardPacket.put("Battery Voltage (V)", currentVoltage);
            dashboardPacket.put("Battery Comp Scale (%)", voltageScale * 100.0);
            dashboardPacket.put("Limelight Distance (in)", limelightDistanceInches);

            dashboardPacket.put("Pollen Flywheel Active", pollenflywheelActive);
            dashboardPacket.put("Pollen Flywheel Vel (ticks/s)", pollen.getVelocity());
            dashboardPacket.put("Pollen Flywheel Power", totalPower_pollen);

            dashboardPacket.put("Nectar Flywheel Active", nectarflywheelActive);
            dashboardPacket.put("Nectar Flywheel Vel (ticks/s)", nectar.getVelocity());
            dashboardPacket.put("Nectar Flywheel Power", totalPower_nectar);

            Drawing.drawRobot(dashboardPacket.fieldOverlay(), currentPose);
            FtcDashboard.getInstance().sendTelemetryPacket(dashboardPacket);

            // Telemetry feedback
            telemetry.addData("Drive Mode", isFieldCentric ? "FIELD-CENTRIC [G1 Back to Switch]" : "ROBOT-CENTRIC [G1 Back to Switch]");
            telemetry.addData("Mechanism Direction", gamepad2.back ? "REVERSED (-1x)" : "NORMAL (+1x)");
            telemetry.addData("Battery Voltage", "%.2f V (Voltage Comp: %.0f%%)", currentVoltage, voltageScale * 100.0);

            // --- ENCODED FLYWHEEL TELEMETRY ---
            telemetry.addLine("\n=== ENCODED FLYWHEEL TELEMETRY ===");
            telemetry.addData("Pollen Flywheel", "Active: %b | Base: %.2f | Pwr: %.2f | Vel: %.0f ticks/s | Pos: %d | Curr: %.2f A",
                    pollenflywheelActive, basePower_pollen, pollen.getPower(), pollen.getVelocity(), pollen.getCurrentPosition(), pollen.getCurrent(CurrentUnit.AMPS));
            telemetry.addData("Nectar Flywheel", "Active: %b | Base: %.2f | Pwr: %.2f | Vel: %.0f ticks/s | Pos: %d | Curr: %.2f A",
                    nectarflywheelActive, basePower_nectar, nectar.getPower(), nectar.getVelocity(), nectar.getCurrentPosition(), nectar.getCurrent(CurrentUnit.AMPS));

            // --- LIMELIGHT 3A TELEMETRY ---
            telemetry.addLine("\n=== LIMELIGHT 3A TELEMETRY ===");
            if (limelight != null) {
                LLStatus status = limelight.getStatus();
                telemetry.addData("Limelight Status", "Connected (FPS: %d, Temp: %.1f°C, CPU: %.1f%%)",
                        (int) status.getFps(), status.getTemp(), status.getCpu());
                telemetry.addData("Pipeline Index", status.getPipelineIndex());
                telemetry.addData("Limelight Auto Power [G2 Options]", useLimelight ? "ENABLED" : "DISABLED");

                if (limelightTargetValid && latestLimelightResult != null) {
                    telemetry.addData("Target Detected", "YES");
                    telemetry.addData("Target TX (X Offset)", "%.2f°", latestLimelightResult.getTx());
                    telemetry.addData("Target TY (Y Offset)", "%.2f°", latestLimelightResult.getTy());
                    telemetry.addData("Target Area (TA)", "%.2f%%", latestLimelightResult.getTa());
                    telemetry.addData("Calculated Distance (Method 2)", "%.2f in", limelightDistanceInches);
                    telemetry.addData("Vision Latency", "%.1f ms", latestLimelightResult.getCaptureLatency() + latestLimelightResult.getTargetingLatency());

                    Pose3D botpose = latestLimelightResult.getBotpose();
                    if (botpose != null) {
                        telemetry.addData("Botpose 3D", "X:%.2fm, Y:%.2fm, Z:%.2fm",
                                botpose.getPosition().x, botpose.getPosition().y, botpose.getPosition().z);
                    }
                } else {
                    telemetry.addData("Target Detected", "NO TARGET");
                }
            } else {
                telemetry.addData("Limelight Status", "NOT CONNECTED / INITIALIZATION FAILED");
            }

            // --- ROBOT TELEMETRY ---
            telemetry.addLine("\n=== ROBOT STATUS ===");
            if (drive.localizer instanceof PinpointLocalizer) {
                telemetry.addData("Pinpoint Status", ((PinpointLocalizer) drive.localizer).driver.getDeviceStatus());
            }
            telemetry.addData("X Position", "%.2f in", currentPose.position.x);
            telemetry.addData("Y Position", "%.2f in", currentPose.position.y);
            telemetry.addData("Heading (deg)", "%.2f deg", Math.toDegrees(botHeading));
            telemetry.addData("Pollen Base Power [G2 D-Pad Up/Down]", "%.2f", basePower_pollen);
            telemetry.addData("Nectar Base Power [G2 Y / A]", "%.2f", basePower_nectar);
            telemetry.addData("Total NECTAR Flywheel Power", "%.2f [Min: %.2f, Max: %.2f]", totalPower_nectar, MIN_NECTAR_POWER, MAX_NECTAR_POWER);
            telemetry.addData("Total POLLEN Flywheel Power", "%.2f [Min: %.2f, Max: %.2f]", totalPower_pollen, MIN_POLLEN_POWER, MAX_POLLEN_POWER);

            telemetry.update();
        }

        if (limelight != null) {
            limelight.stop();
        }
        FtcDashboard.getInstance().stopCameraStream();
    }

    private double calculateLimelightDistance(LLResult result) {
        if (result == null || !result.isValid()) return -1.0;

        // METHOD 2 (PRIMARY): Target Space 3D Pose of detected AprilTag / fiducials
        List<LLResultTypes.FiducialResult> fiducials = result.getFiducialResults();
        if (fiducials != null && !fiducials.isEmpty()) {
            LLResultTypes.FiducialResult fr = fiducials.get(0);
            Pose3D targetPose = fr.getTargetPoseRobotSpace();
            if (targetPose != null) {
                double x = targetPose.getPosition().x;
                double y = targetPose.getPosition().y;
                double z = targetPose.getPosition().z;
                double distMeters = Math.sqrt(x * x + y * y + z * z);
                if (distMeters > 0) {
                    return distMeters * 39.3701; // Convert meters to inches
                }
            }

            Pose3D camPose = fr.getCameraPoseTargetSpace();
            if (camPose != null) {
                double x = camPose.getPosition().x;
                double y = camPose.getPosition().y;
                double z = camPose.getPosition().z;
                double distMeters = Math.sqrt(x * x + y * y + z * z);
                if (distMeters > 0) {
                    return distMeters * 39.3701; // Convert meters to inches
                }
            }
        }

        // Fallback Method 1: MegaTag average tag distance in meters
        double avgDistMeters = result.getBotposeAvgDist();
        if (avgDistMeters > 0) {
            return avgDistMeters * 39.3701;
        }

        // Fallback Method 3: Vertical angle offset (ty) distance formula
        double ty = result.getTy();
        double cameraAngleDeg = 20.0;     // Pitch angle above horizontal
        double cameraHeightInches = 12.0; // Lens center height off floor
        double targetHeightInches = 36.0; // Target center height off floor

        double angleRad = Math.toRadians(cameraAngleDeg + ty);
        if (Math.abs(Math.tan(angleRad)) > 0.001) {
            double distance = (targetHeightInches - cameraHeightInches) / Math.tan(angleRad);
            if (distance > 0 && distance < 300) {
                return distance;
            }
        }

        return -1.0;
    }

    private double calculateNectarPowerFromDistance(double distanceInches) {
        if (distanceInches <= MIN_DIST_INCHES) return MIN_NECTAR_POWER;
        if (distanceInches >= MAX_DIST_INCHES) return MAX_NECTAR_POWER;

        double fraction = (distanceInches - MIN_DIST_INCHES) / (MAX_DIST_INCHES - MIN_DIST_INCHES);
        return MIN_NECTAR_POWER + fraction * (MAX_NECTAR_POWER - MIN_NECTAR_POWER);
    }

    private double calculatePollenPowerFromDistance(double distanceInches) {
        if (distanceInches <= MIN_DIST_INCHES) return MIN_POLLEN_POWER;
        if (distanceInches >= MAX_DIST_INCHES) return MAX_POLLEN_POWER;

        double fraction = (distanceInches - MIN_DIST_INCHES) / (MAX_DIST_INCHES - MIN_DIST_INCHES);
        return MIN_POLLEN_POWER + fraction * (MAX_POLLEN_POWER - MIN_POLLEN_POWER);
    }
}
