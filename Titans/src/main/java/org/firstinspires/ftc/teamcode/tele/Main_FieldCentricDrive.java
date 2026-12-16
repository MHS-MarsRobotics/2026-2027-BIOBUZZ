package org.firstinspires.ftc.teamcode.tele;

import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.PoseVelocity2d;
import com.acmerobotics.roadrunner.Vector2d;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.VoltageSensor;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.MecanumDrive;

@TeleOp(name="Main Field Drive", group="TeleOp")
public class Main_FieldCentricDrive extends LinearOpMode {

    // Fresh Battery Reference Voltage for Calibrated Powers
    private static final double NOMINAL_VOLTAGE = 13.5;

    private static final double MIN_DIST_INCHES = 43.0;
    private static final double MAX_DIST_INCHES = 125.0;

    private static final double MIN_FLYWHEEL_POWER = 0.56;
    private static final double MAX_FLYWHEEL_POWER = 0.67;

    @Override
    public void runOpMode() throws InterruptedException {

        MecanumDrive drive = new MecanumDrive(hardwareMap, new Pose2d(0, 0, 0));
        DcMotor intake = hardwareMap.dcMotor.get("intake");
        DcMotorEx flywheel = (DcMotorEx) hardwareMap.dcMotor.get("flywheel");
        CRServo feederL = hardwareMap.crservo.get("feederL");
        CRServo feederR = hardwareMap.crservo.get("feederR");
        VoltageSensor batteryVoltageSensor = hardwareMap.voltageSensor.iterator().next();

        // Limelight setup
        Limelight3A limelight = null;
        try {
            limelight = hardwareMap.get(Limelight3A.class, "limelight");
            limelight.pipelineSwitch(0);
            limelight.start();
        } catch (Exception e) {
            telemetry.addData("Limelight Status", "Not found or failed to initialize.");
        }

        boolean flywheelActive = false;
        boolean lastAPressed = false;

        boolean intakeActive = false;
        boolean lastBPressed = false;

        boolean feederLActive = false;
        boolean feederRActive = false;
        boolean lastXPressed = false;

        // Limelight Auto Flywheel Power Mode (Gamepad 2 Options)
        boolean useLimelight = false;
        boolean lastOptionsPressedG2 = false;
        double defaultFlywheelPower = 0.55;

        waitForStart();

        if (isStopRequested()) return;

        while (opModeIsActive()) {
            // CRITICAL: Update localizer pose estimate in every loop
            drive.updatePoseEstimate();

            Pose2d currentPose = drive.localizer.getPose();
            double botHeading = currentPose.heading.toDouble();

            // Measure current battery voltage & compute compensation scaling factor
            double currentVoltage = batteryVoltageSensor.getVoltage();
            double voltageScale = (currentVoltage > 8.0) ? (NOMINAL_VOLTAGE / currentVoltage) : 1.0;

            // Reset heading on Options button press (Gamepad 1 Options)
            if (gamepad1.options) {
                drive.localizer.setPose(new Pose2d(currentPose.position, 0));
            }

            // Gamepad 2 Options: Toggle Limelight Auto Flywheel Mode
            if (gamepad2.options && !lastOptionsPressedG2) {
                useLimelight = !useLimelight;
            }
            lastOptionsPressedG2 = gamepad2.options;

            double limelightDistanceInches = -1.0;
            boolean limelightTargetValid = false;
            LLResult latestLimelightResult = null;
            double activeFlywheelPower = defaultFlywheelPower;

            if (limelight != null) {
                latestLimelightResult = limelight.getLatestResult();
                if (latestLimelightResult != null && latestLimelightResult.isValid()) {
                    limelightTargetValid = true;
                    limelightDistanceInches = calculateLimelightDistance(latestLimelightResult);
                    if (useLimelight && limelightDistanceInches > 0) {
                        activeFlywheelPower = calculateFlywheelPowerFromDistance(limelightDistanceInches);
                    }
                }
            }

            // Apply Battery Voltage Compensation Scaling
            double compFlywheelPower = activeFlywheelPower * voltageScale;
            double finalFlywheelPower = Math.max(0.0, Math.min(1.0, compFlywheelPower));

            // Speed multiplier settings
            double speedMultiplier;
            if (gamepad1.right_bumper) {
                speedMultiplier = 0.25;
            } else if (gamepad1.right_trigger > 0) {
                speedMultiplier = 0.5;
            } else {
                speedMultiplier = 1.0;
            }

            // Driver joystick inputs
            double y = -gamepad1.left_stick_y * speedMultiplier;
            double x = -gamepad1.left_stick_x * speedMultiplier;
            double rx = -gamepad1.right_stick_x * speedMultiplier;

            // Rotate movement vector counter to robot's heading for Field-Centric drive
            double rotationAngle = -botHeading;
            double rotatedX = y * Math.cos(rotationAngle) - x * Math.sin(rotationAngle);
            double rotatedY = y * Math.sin(rotationAngle) + x * Math.cos(rotationAngle);

            Vector2d driveVector = new Vector2d(rotatedX, rotatedY);

            drive.setDrivePowers(
                    new PoseVelocity2d(
                            driveVector,
                            rx
                    )
             );

            double dirMultiplier = gamepad2.dpad_down ? -1.0 : 1.0;

            // Toggle Intake Control (Gamepad 2 B)
            if (gamepad2.b && !lastBPressed) {
                intakeActive = !intakeActive;
            }
            lastBPressed = gamepad2.b;

            if (intakeActive) {
                intake.setPower(dirMultiplier);
            } else {
                intake.setPower(0);
            }

            // Toggle Flywheel Control (Gamepad 2 A)
            if (gamepad2.a && !lastAPressed) {
                flywheelActive = !flywheelActive;
            }
            lastAPressed = gamepad2.a;

            if (flywheelActive) {
                flywheel.setPower(finalFlywheelPower * dirMultiplier);
            } else {
                flywheel.setPower(0);
            }

            // Toggle Feeder Servos Control (Gamepad 2 X)
            if (gamepad2.x && !lastXPressed) {
                feederLActive = !feederLActive;
                feederRActive = !feederRActive;
            }
            lastXPressed = gamepad2.x;

            if (feederLActive) {
                feederL.setPower(-dirMultiplier);
            } else {
                feederL.setPower(0);
            }

            if (feederRActive) {
                feederR.setPower(dirMultiplier);
            } else {
                feederR.setPower(0);
            }

            // --- ENCODED FLYWHEEL TELEMETRY ---
            telemetry.addLine("\n=== ENCODED FLYWHEEL TELEMETRY ===");
            telemetry.addData("Flywheel", "Active: %b | Pwr: %.2f | Vel: %.0f ticks/s | Pos: %d | Curr: %.2f A",
                    flywheelActive, flywheel.getPower(), flywheel.getVelocity(), flywheel.getCurrentPosition(), flywheel.getCurrent(CurrentUnit.AMPS));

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
                    telemetry.addData("Calculated Distance", "%.2f in", limelightDistanceInches);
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
            telemetry.addData("Battery Voltage", "%.2f V (Voltage Comp: %.0f%%)", currentVoltage, voltageScale * 100.0);
            telemetry.addData("X Position", "%.2f in", currentPose.position.x);
            telemetry.addData("Y Position", "%.2f in", currentPose.position.y);
            telemetry.addData("Heading (deg)", "%.2f deg", Math.toDegrees(botHeading));
            telemetry.addData("Active Flywheel Power", "%.2f (Comp: %.2f)", activeFlywheelPower, finalFlywheelPower);

            telemetry.update();
        }

        if (limelight != null) {
            limelight.stop();
        }
    }

    private double calculateLimelightDistance(LLResult result) {
        if (result == null || !result.isValid()) return -1.0;

        // Try Botpose 3D position if available
        Pose3D botpose = result.getBotpose();
        if (botpose != null && (botpose.getPosition().x != 0 || botpose.getPosition().y != 0 || botpose.getPosition().z != 0)) {
            double x = botpose.getPosition().x;
            double y = botpose.getPosition().y;
            double z = botpose.getPosition().z;
            return Math.sqrt(x * x + y * y + z * z) * 39.3701; // Convert meters to inches
        }

        // Fallback: Vertical angle offset (ty) distance formula
        double ty = result.getTy();
        double cameraAngleDeg = 20.0;
        double cameraHeightInches = 12.0;
        double targetHeightInches = 36.0;

        double angleRad = Math.toRadians(cameraAngleDeg + ty);
        if (Math.abs(Math.tan(angleRad)) > 0.001) {
            return Math.abs((targetHeightInches - cameraHeightInches) / Math.tan(angleRad));
        }

        return -1.0;
    }

    private double calculateFlywheelPowerFromDistance(double distanceInches) {
        if (distanceInches <= MIN_DIST_INCHES) return MIN_FLYWHEEL_POWER;
        if (distanceInches >= MAX_DIST_INCHES) return MAX_FLYWHEEL_POWER;

        double fraction = (distanceInches - MIN_DIST_INCHES) / (MAX_DIST_INCHES - MIN_DIST_INCHES);
        return MIN_FLYWHEEL_POWER + fraction * (MAX_FLYWHEEL_POWER - MIN_FLYWHEEL_POWER);
    }
}
