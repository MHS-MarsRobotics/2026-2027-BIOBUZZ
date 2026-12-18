package org.firstinspires.ftc.teamcode.samples;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

/**
 * ====================================================================
 * FLYWHEEL POWER FORMULA BASED ON APRILTAG / TARGET DISTANCE
 * ====================================================================
 * This sample shows three methods to calculate flywheel power/velocity
 * based on distance to an AprilTag:
 *
 *  1. Linear Formula:       Power = (m * distance) + b
 *  2. Quadratic Formula:    Power = (a * distance^2) + (b * distance) + c
 *  3. Interpolated Table:   Linear interpolation between measured test data (Most Accurate)
 */
@TeleOp(name = "Flywheel Distance Control", group = "Samples")
public class FlywheelDistanceControl extends LinearOpMode {

    private DcMotorEx flywheelMotor;

    // ----------------------------------------------------------------
    // METHOD 1: LINEAR FORMULA COEFFICIENTS (Power = m * distance + b)
    // ----------------------------------------------------------------
    // Example: At 24 inches -> Power 0.45; At 72 inches -> Power 0.75
    // Slope (m) = (0.75 - 0.45) / (72 - 24) = 0.00625 power/inch
    // Offset (b) = 0.45 - (0.00625 * 24) = 0.30
    private static final double LINEAR_SLOPE = 0.00625;  // Power change per inch
    private static final double LINEAR_OFFSET = 0.30;     // Base power offset

    // ----------------------------------------------------------------
    // METHOD 2: QUADRATIC FORMULA (Power = a * d^2 + b * d + c)
    // ----------------------------------------------------------------
    private static final double QUAD_A = 0.00003;
    private static final double QUAD_B = 0.0035;
    private static final double QUAD_C = 0.28;

    // ----------------------------------------------------------------
    // METHOD 3: LOOKUP TABLE (Distances in inches, Powers from 0.0 to 1.0)
    // ----------------------------------------------------------------
    private static final double[] DISTANCE_KEYFRAMES = { 24.0,  36.0,  48.0,  60.0,  72.0,  84.0 };
    private static final double[] POWER_KEYFRAMES    = { 0.42,  0.51,  0.60,  0.68,  0.76,  0.84 };

    @Override
    public void runOpMode() {
        flywheelMotor = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheelMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        flywheelMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        telemetry.addData("Status", "Flywheel Distance Control Initialized");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            // Simulated or AprilTag measured distance in inches
            double distanceInches = 48.0;

            // If an AprilTag detection is available:
            // double distanceInches = getDistanceToTag(detection);

            // Calculate flywheel power using different formulas
            double linearPower    = calculateLinearPower(distanceInches);
            double quadraticPower = calculateQuadraticPower(distanceInches);
            double tablePower     = calculateInterpolatedPower(distanceInches);

            // Send calculated power to flywheel when button A is held
            if (gamepad1.a) {
                flywheelMotor.setPower(tablePower);
            } else {
                flywheelMotor.setPower(0.0);
            }

            telemetry.addData("Distance (Inches)", "%.1f in", distanceInches);
            telemetry.addData("1. Linear Power Formula", "%.3f", linearPower);
            telemetry.addData("2. Quadratic Power Formula", "%.3f", quadraticPower);
            telemetry.addData("3. Lookup Table Interpolation", "%.3f", tablePower);
            telemetry.addData("Flywheel Active?", gamepad1.a);
            telemetry.update();
        }
    }

    /**
     * METHOD 1: LINEAR FORMULA
     * Formula: Power = (m * distance) + b
     */
    public static double calculateLinearPower(double distanceInches) {
        double power = (LINEAR_SLOPE * distanceInches) + LINEAR_OFFSET;
        return clampPower(power);
    }

    /**
     * METHOD 2: QUADRATIC FORMULA
     * Formula: Power = (a * d^2) + (b * d) + c
     */
    public static double calculateQuadraticPower(double distanceInches) {
        double power = (QUAD_A * Math.pow(distanceInches, 2)) + (QUAD_B * distanceInches) + QUAD_C;
        return clampPower(power);
    }

    /**
     * METHOD 3: LOOKUP TABLE WITH LINEAR INTERPOLATION (RECOMMENDED)
     * Interpolates smoothly between measured distance/power keyframes.
     */
    public static double calculateInterpolatedPower(double distanceInches) {
        // Clamp below minimum test distance
        if (distanceInches <= DISTANCE_KEYFRAMES[0]) {
            return POWER_KEYFRAMES[0];
        }
        // Clamp above maximum test distance
        if (distanceInches >= DISTANCE_KEYFRAMES[DISTANCE_KEYFRAMES.length - 1]) {
            return POWER_KEYFRAMES[POWER_KEYFRAMES.length - 1];
        }

        // Find range interval
        for (int i = 0; i < DISTANCE_KEYFRAMES.length - 1; i++) {
            if (distanceInches >= DISTANCE_KEYFRAMES[i] && distanceInches <= DISTANCE_KEYFRAMES[i + 1]) {
                double d0 = DISTANCE_KEYFRAMES[i];
                double d1 = DISTANCE_KEYFRAMES[i + 1];
                double p0 = POWER_KEYFRAMES[i];
                double p1 = POWER_KEYFRAMES[i + 1];

                // Linear interpolation formula: p0 + (d - d0) * (p1 - p0) / (d1 - d0)
                return p0 + (distanceInches - d0) * (p1 - p0) / (d1 - d0);
            }
        }

        return 0.5;
    }

    /**
     * Helper to calculate 3D Euclidean Distance from AprilTagDetection metadata
     * Distance = sqrt(x^2 + y^2 + z^2)
     */
    public static double getDistanceToTag(AprilTagDetection detection) {
        if (detection == null || detection.ftcPose == null) return 0.0;
        double x = detection.ftcPose.x;
        double y = detection.ftcPose.y;
        double z = detection.ftcPose.z;
        return Math.sqrt(x * x + y * y + z * z);
    }

    private static double clampPower(double power) {
        return Math.min(1.0, Math.max(0.0, power));
    }
}
