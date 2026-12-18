package org.firstinspires.ftc.newbie.ftc_tutorial.motors;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;

/**
 * ====================================================================
 * FTC MOTOR TUTORIAL 4: FLYWHEEL POWER FROM APRILTAG DISTANCE
 * ====================================================================
 * Calculates the exact flywheel motor power required based on distance
 * to an AprilTag using Linear, Quadratic, and Interpolated Lookup Table formulas.
 */
@TeleOp(name = "FTC Motor 4: Flywheel Distance Formula", group = "FTC Motors")
public class FlywheelDistanceControl extends LinearOpMode {

    private DcMotorEx flywheelMotor;

    // METHOD 1: LINEAR FORMULA (Power = m * distance + b)
    private static final double LINEAR_SLOPE = 0.00625;
    private static final double LINEAR_OFFSET = 0.30;

    // METHOD 3: LOOKUP TABLE (Distances in inches -> Measured Powers 0.0 to 1.0)
    private static final double[] DISTANCE_KEYS = { 24.0,  36.0,  48.0,  60.0,  72.0 };
    private static final double[] POWER_KEYS    = { 0.42,  0.51,  0.60,  0.68,  0.76 };

    @Override
    public void runOpMode() {
        flywheelMotor = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheelMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        waitForStart();

        while (opModeIsActive()) {
            double distanceInches = 48.0; // Measured AprilTag distance

            double linearPower = (LINEAR_SLOPE * distanceInches) + LINEAR_OFFSET;
            double interpolatedPower =  (distanceInches);

            if (gamepad1.a) {
                flywheelMotor.setPower(interpolatedPower);
            } else {
                flywheelMotor.setPower(0.0);
            }

            telemetry.addData("Distance", "%.1f in", distanceInches);
            telemetry.addData("Linear Power Formula", "%.3f", linearPower);
            telemetry.addData("Interpolated Power", "%.3f", interpolatedPower);
            telemetry.update();
        }
    }

    public static double calculateInterpolatedPower(double dist) {
        if (dist <= DISTANCE_KEYS[0]) return POWER_KEYS[0];
        if (dist >= DISTANCE_KEYS[DISTANCE_KEYS.length - 1]) return POWER_KEYS[POWER_KEYS.length - 1];

        for (int i = 0; i < DISTANCE_KEYS.length - 1; i++) {
            if (dist >= DISTANCE_KEYS[i] && dist <= DISTANCE_KEYS[i + 1]) {
                double d0 = DISTANCE_KEYS[i], d1 = DISTANCE_KEYS[i + 1];
                double p0 = POWER_KEYS[i], p1 = POWER_KEYS[i + 1];
                return p0 + (dist - d0) * (p1 - p0) / (d1 - d0);
            }
        }
        return 0.5;
    }

    public static double getDistanceToTag(AprilTagDetection detection) {
        if (detection == null || detection.ftcPose == null) return 0.0;
        double x = detection.ftcPose.x, y = detection.ftcPose.y, z = detection.ftcPose.z;
        return Math.sqrt(x * x + y * y + z * z);
    }
}
