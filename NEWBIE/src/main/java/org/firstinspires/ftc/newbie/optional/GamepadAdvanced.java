package org.firstinspires.ftc.newbie.optional;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/**
 * ====================================================================
 * OPTIONAL EXTRAS 3: ADVANCED GAMEPAD INPUTS & DEBOUNCING
 * ====================================================================
 * Demonstrates stick deadzones, exponential stick scaling for fine precision,
 * trigger thresholds, and single-click button toggles.
 */
@TeleOp(name = "Optional 3: Advanced Gamepad Handling", group = "Optional Extras")
public class GamepadAdvanced extends LinearOpMode {

    private boolean lastAState = false;
    private boolean toggleFeatureActive = false;

    @Override
    public void runOpMode() {
        waitForStart();

        while (opModeIsActive()) {

            // 1. STICK DEADZONE FILTERING
            double rawStick = -gamepad1.left_stick_y;
            double filteredStick = Math.abs(rawStick) > 0.05 ? rawStick : 0.0;

            // 2. EXPONENTIAL STICK SCALING (Exponential curve gives fine control at low power)
            double expoStick = Math.pow(filteredStick, 3); // Cubic curve

            // 3. TRIGGER THRESHOLD (Triggers return 0.0 to 1.0)
            boolean isTriggerPulled = gamepad1.right_trigger > 0.5;

            // 4. SINGLE-CLICK BUTTON TOGGLE (Rising Edge Detector)
            boolean currentAState = gamepad1.a;
            if (currentAState && !lastAState) {
                toggleFeatureActive = !toggleFeatureActive;
            }
            lastAState = currentAState;

            telemetry.addData("Raw Stick Y", "%.2f", rawStick);
            telemetry.addData("Filtered Stick Y (Deadzone)", "%.2f", filteredStick);
            telemetry.addData("Exponential Scaled Stick Y", "%.2f", expoStick);
            telemetry.addData("Trigger Pulled (> 0.5)?", isTriggerPulled);
            telemetry.addData("Toggle Feature Active?", toggleFeatureActive);
            telemetry.update();
        }
    }
}
