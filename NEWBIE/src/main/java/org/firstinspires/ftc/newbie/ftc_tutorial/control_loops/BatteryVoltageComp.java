package org.firstinspires.ftc.newbie.ftc_tutorial.control_loops;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.VoltageSensor;

/**
 * ====================================================================
 * CONTROL LOOPS TUTORIAL 3: BATTERY VOLTAGE COMPENSATION
 * ====================================================================
 * As a 12V robot battery drains from 14.0V down to 11.5V during a match,
 * motor speeds drop. Voltage compensation normalizes motor power so shots,
 * autonomous drives, and lifts behave consistently regardless of battery charge!
 */
@TeleOp(name = "Control Loops 3: Battery Voltage Comp", group = "FTC Control Loops")
public class BatteryVoltageComp extends LinearOpMode {

    private DcMotor flyWheelMotor;
    private VoltageSensor batteryVoltageSensor;

    private static final double NOMINAL_VOLTAGE = 12.0; // Standard reference voltage

    @Override
    public void runOpMode() {
        flyWheelMotor = hardwareMap.get(DcMotor.class, "flyWheel");
        batteryVoltageSensor = hardwareMap.voltageSensor.iterator().next();

        waitForStart();

        while (opModeIsActive()) {
            double currentVoltage = batteryVoltageSensor.getVoltage();

            // Desired target power (e.g. 80% power at 12V)
            double targetPower = 0.80;

            // Compensate power based on current battery voltage
            double compensatedPower = targetPower * (NOMINAL_VOLTAGE / Math.max(currentVoltage, 1.0));

            // Clamp power between -1.0 and +1.0
            compensatedPower = Math.min(1.0, Math.max(-1.0, compensatedPower));

            if (gamepad1.a) {
                flyWheelMotor.setPower(compensatedPower);
            } else {
                flyWheelMotor.setPower(0.0);
            }

            telemetry.addData("Battery Voltage", "%.2f V", currentVoltage);
            telemetry.addData("Target Base Power", "%.2f", targetPower);
            telemetry.addData("Compensated Motor Power", "%.2f", compensatedPower);
            telemetry.update();
        }
    }
}
