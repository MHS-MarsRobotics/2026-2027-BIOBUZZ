package org.firstinspires.ftc.newbie.ftc_tutorial.control_loops;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * ====================================================================
 * CONTROL LOOPS TUTORIAL 1: TRAPEZOIDAL MOTION PROFILING
 * ====================================================================
 * Motion profiles generate smooth acceleration, cruise velocity, and
 * deceleration curves so heavy robot mechanisms move without jerking or slipping!
 */
@TeleOp(name = "Control Loops 1: Motion Profiling", group = "FTC Control Loops")
public class MotionProfileTutorial extends LinearOpMode {

    private DcMotor motor;
    private final ElapsedTime profileTimer = new ElapsedTime();

    // Profile Constraints
    private static final double MAX_VELOCITY = 1000.0;    // ticks per second
    private static final double MAX_ACCELERATION = 2000.0; // ticks per second squared

    @Override
    public void runOpMode() {
        motor = hardwareMap.get(DcMotor.class, "profile_motor");
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        waitForStart();
        profileTimer.reset();

        while (opModeIsActive()) {
            double time = profileTimer.seconds();
            double targetDistance = 1500.0; // Target distance in encoder ticks

            // Calculate instantaneous target velocity on trapezoidal curve
            double targetVelocity = calculateTrapezoidalVelocity(time, targetDistance, MAX_VELOCITY, MAX_ACCELERATION);

            motor.setPower(targetVelocity / MAX_VELOCITY);

            telemetry.addData("Time (sec)", "%.2f", time);
            telemetry.addData("Calculated Target Velocity", "%.1f ticks/sec", targetVelocity);
            telemetry.addData("Current Position", motor.getCurrentPosition());
            telemetry.update();
        }
    }

    private double calculateTrapezoidalVelocity(double t, double distance, double maxVel, double maxAccel) {
        double accelTime = maxVel / maxAccel;
        double accelDist = 0.5 * maxAccel * accelTime * accelTime;

        if (distance < 2 * accelDist) {
            accelTime = Math.sqrt(distance / maxAccel);
            accelDist = 0.5 * maxAccel * accelTime * accelTime;
            maxVel = maxAccel * accelTime;
        }

        double cruiseDist = distance - 2 * accelDist;
        double cruiseTime = cruiseDist / maxVel;
        double totalTime = 2 * accelTime + cruiseTime;

        if (t < 0) return 0;
        if (t < accelTime) return maxAccel * t; // Acceleration Phase
        if (t < accelTime + cruiseTime) return maxVel; // Cruise Phase
        if (t < totalTime) return maxVel - maxAccel * (t - accelTime - cruiseTime); // Deceleration Phase
        return 0; // Finished
    }
}
