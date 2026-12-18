package org.firstinspires.ftc.teamcode.auto.Current;

import androidx.annotation.NonNull;

import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.acmerobotics.roadrunner.Action;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import java.util.Locale;
import java.util.function.DoubleSupplier;

/**
 * Custom RoadRunner 1.0 Action for NewBOT Olympian Autonomous Shooting.
 * Maintains continuous flywheel power (0.73) and continuous feeding while shooting 3 balls.
 * Includes a 20-second safety timeout to automatically end shooting and trigger parking if 3 shots do not complete.
 */
public class NewBotShooterAction implements Action {

    private enum State {
        START_SHOOTING,
        CONTINUOUS_SHOOTING,
        COMPLETE
    }

    private final DcMotorEx flywheel;
    private final DcMotor intake;
    private final DcMotor feeder1;
    private final CRServo feeder1Servo;
    private final Servo feeder2;

    private final DoubleSupplier powerSupplier;
    private final double velocityDropThreshold;
    private final int targetShotCount;
    private final long timeoutMs;

    private State currentState = State.START_SHOOTING;
    private int shotsCompleted = 0;
    private double peakVelocity = 0.0;
    private long actionStartTimeMs = 0;
    private long lastShotDetectedTimeMs = 0;

    private static final double DEFAULT_VELOCITY_DROP_THRESHOLD = 150.0; // Ticks/sec drop
    private static final long SHOT_DEBOUNCE_MS = 350; // Minimum ms between ball detection drops
    private static final long DEFAULT_TIMEOUT_MS = 20000; // 20-second auto-timeout

    public NewBotShooterAction(DcMotorEx flywheel, DcMotor intake,
                               DcMotor feeder1, CRServo feeder1Servo, Servo feeder2,
                               double fixedPower) {
        this(flywheel, intake, feeder1, feeder1Servo, feeder2, () -> fixedPower, DEFAULT_VELOCITY_DROP_THRESHOLD, 3, DEFAULT_TIMEOUT_MS);
    }

    public NewBotShooterAction(DcMotorEx flywheel, DcMotor intake,
                               DcMotor feeder1, CRServo feeder1Servo, Servo feeder2,
                               DoubleSupplier powerSupplier) {
        this(flywheel, intake, feeder1, feeder1Servo, feeder2, powerSupplier, DEFAULT_VELOCITY_DROP_THRESHOLD, 3, DEFAULT_TIMEOUT_MS);
    }

    public NewBotShooterAction(DcMotorEx flywheel, DcMotor intake,
                               DcMotor feeder1, CRServo feeder1Servo, Servo feeder2,
                               DoubleSupplier powerSupplier,
                               double velocityDropThreshold, int targetShotCount) {
        this(flywheel, intake, feeder1, feeder1Servo, feeder2, powerSupplier, velocityDropThreshold, targetShotCount, DEFAULT_TIMEOUT_MS);
    }

    public NewBotShooterAction(DcMotorEx flywheel, DcMotor intake,
                               DcMotor feeder1, CRServo feeder1Servo, Servo feeder2,
                               DoubleSupplier powerSupplier,
                               double velocityDropThreshold, int targetShotCount, long timeoutMs) {
        this.flywheel = flywheel;
        this.intake = intake;
        this.feeder1 = feeder1;
        this.feeder1Servo = feeder1Servo;
        this.feeder2 = feeder2;
        this.powerSupplier = powerSupplier;
        this.velocityDropThreshold = velocityDropThreshold;
        this.targetShotCount = targetShotCount;
        this.timeoutMs = timeoutMs;
    }

    private void activateFeeders() {
        if (intake != null) intake.setPower(1.0); // Direction REVERSE set in hardware setup
        if (feeder1 != null) feeder1.setPower(1.0);
        if (feeder1Servo != null) feeder1Servo.setPower(1.0); // Direction REVERSE set in hardware setup
        if (feeder2 != null) feeder2.setPosition(0.7); // Open feeder gate
    }

    private void deactivateFeeders() {
        if (intake != null) intake.setPower(0.0);
        if (feeder1 != null) feeder1.setPower(0.0);
        if (feeder1Servo != null) feeder1Servo.setPower(0.0);
        if (feeder2 != null) feeder2.setPosition(1.0); // Close feeder gate
    }

    @Override
    public boolean run(@NonNull TelemetryPacket packet) {
        double currentVelocity = Math.abs(flywheel.getVelocity());
        double activePower = powerSupplier.getAsDouble(); // Continuous 0.73 power

        // Maintain continuous flywheel power throughout shooting
        flywheel.setPower(activePower);

        switch (currentState) {
            case START_SHOOTING:
                // Start flywheel and continuous feeding immediately
                activateFeeders();
                shotsCompleted = 0;
                peakVelocity = currentVelocity;
                actionStartTimeMs = System.currentTimeMillis();
                lastShotDetectedTimeMs = actionStartTimeMs;
                currentState = State.CONTINUOUS_SHOOTING;
                packet.put("NewBotShooter State", "START_SHOOTING");
                packet.put("Continuous Power", activePower);
                return true;

            case CONTINUOUS_SHOOTING:
                long now = System.currentTimeMillis();
                long elapsedTimeMs = now - actionStartTimeMs;

                packet.put("NewBotShooter State", "CONTINUOUS_SHOOTING");
                packet.put("Shooter Elapsed (s)", String.format(Locale.US, "%.1fs / %.0fs", elapsedTimeMs / 1000.0, timeoutMs / 1000.0));

                // 20-SECOND TIMEOUT CHECK: Force-end shooterAction if timer expires
                if (elapsedTimeMs >= timeoutMs) {
                    packet.put("NewBotShooter Timeout", "20s TIMEOUT EXPIRED -> BEGIN PARKING");
                    deactivateFeeders();
                    flywheel.setPower(0.0);
                    currentState = State.COMPLETE;
                    return false; // Finish action so RoadRunner begins driveToParking!
                }

                // Continuous feeding & continuous flywheel power
                activateFeeders();

                if (currentVelocity > peakVelocity) {
                    peakVelocity = currentVelocity;
                }
                double drop = peakVelocity - currentVelocity;

                packet.put("Shots Completed", shotsCompleted);
                packet.put("Peak Velocity", peakVelocity);
                packet.put("Current Velocity", currentVelocity);
                packet.put("Velocity Drop", drop);

                // Detect ball velocity drop while feeding continuously
                if (drop >= velocityDropThreshold && (now - lastShotDetectedTimeMs >= SHOT_DEBOUNCE_MS)) {
                    shotsCompleted++;
                    lastShotDetectedTimeMs = now;
                    peakVelocity = currentVelocity; // Reset peak for next ball
                }

                // Complete action normally after 3 shots are detected
                if (shotsCompleted >= targetShotCount) {
                    deactivateFeeders();
                    flywheel.setPower(0.0);
                    currentState = State.COMPLETE;
                    return false;
                }
                return true;

            case COMPLETE:
            default:
                deactivateFeeders();
                flywheel.setPower(0.0);
                return false;
        }
    }
}
