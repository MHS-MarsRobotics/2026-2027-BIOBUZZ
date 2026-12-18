package org.firstinspires.ftc.newbie.ftc_tutorial.architecture;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

/**
 * ====================================================================
 * BEST PRACTICE: DEFENSIVE PROGRAMMING & HARDWARE SAFETY
 * ====================================================================
 * On a competition field, wires can get disconnected! Defensive programming
 * prevents an unplugged cable or missing sensor from crashing your entire OpMode.
 */
@TeleOp(name = "Best Practices: Hardware Safety & Try-Catch", group = "FTC Architecture")
public class DefensiveProgramming extends LinearOpMode {

    private DcMotor intakeMotor;
    private DistanceSensor distanceSensor;

    @Override
    public void runOpMode() {
        // Safe hardware initialization with try-catch blocks
        try {
            intakeMotor = hardwareMap.get(DcMotor.class, "intakeMotor");
        } catch (Exception e) {
            telemetry.addData("WARNING", "intakeMotor NOT found in configuration!");
        }

        try {
            distanceSensor = hardwareMap.get(DistanceSensor.class, "distanceSensor");
        } catch (Exception e) {
            telemetry.addData("WARNING", "distanceSensor NOT found in configuration!");
        }

        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {

            // SAFE MOTOR CONTROL (Null Check)
            if (intakeMotor != null) {
                if (gamepad1.right_trigger > 0.1) {
                    intakeMotor.setPower(gamepad1.right_trigger);
                } else {
                    intakeMotor.setPower(0.0);
                }
            } else {
                telemetry.addData("Intake Status", "DISABLED (Motor Missing)");
            }

            // SAFE SENSOR READING (Null Check & Exception Handling)
            if (distanceSensor != null) {
                try {
                    double dist = distanceSensor.getDistance(DistanceUnit.INCH);
                    telemetry.addData("Distance", "%.2f in", dist);
                } catch (Exception e) {
                    telemetry.addData("Distance Status", "Sensor Read Error!");
                }
            } else {
                telemetry.addData("Distance Status", "DISABLED (Sensor Missing)");
            }

            telemetry.update();
        }
    }
}
