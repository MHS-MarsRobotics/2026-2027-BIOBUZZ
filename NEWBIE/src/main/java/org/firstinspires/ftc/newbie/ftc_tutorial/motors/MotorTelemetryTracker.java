package org.firstinspires.ftc.newbie.ftc_tutorial.motors;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

/**
 * ====================================================================
 * FTC MOTOR TUTORIAL 5: ADVANCED MOTOR TELEMETRY TRACKING
 * ====================================================================
 * Cast DcMotor to DcMotorEx to track real-time Velocity (Ticks/sec & RPM),
 * Electrical Current Draw (Amps), Position, and Jam Detection.
 */
@TeleOp(name = "FTC Motor 5: Real-Time Telemetry Tracker", group = "FTC Motors")
public class MotorTelemetryTracker extends LinearOpMode {

    private DcMotorEx flywheelMotor;
    private static final double TICKS_PER_REV = 28.0; // Motor encoder resolution

    @Override
    public void runOpMode() {
        flywheelMotor = hardwareMap.get(DcMotorEx.class, "flywheel");

        waitForStart();

        while (opModeIsActive()) {
            if (gamepad1.a) {
                flywheelMotor.setPower(0.8);
            } else {
                flywheelMotor.setPower(0.0);
            }


            // Real-Time Motor Metrics
            double velocityTicks = flywheelMotor.getVelocity();
            double rpm = (velocityTicks / TICKS_PER_REV) * 60.0;
            double currentAmps = flywheelMotor.getCurrent(CurrentUnit.AMPS);

            telemetry.addLine("=== MOTOR TELEMETRY TRACKER ===");
            telemetry.addData("Power", "%.2f", flywheelMotor.getPower());
            telemetry.addData("Position (Ticks)", flywheelMotor.getCurrentPosition());
            telemetry.addData("Velocity (Ticks/sec)", "%.1f", velocityTicks);
            telemetry.addData("Velocity (RPM)", "%.1f RPM", rpm);
            telemetry.addData("Current Draw (Amps)", "%.2f A", currentAmps);

            // Stall / Jam Warning
            if (currentAmps > 5.0) {
                telemetry.addData("STALL WARNING", "High Current Draw Detected!");
            }

            telemetry.update();
        }
    }
}
