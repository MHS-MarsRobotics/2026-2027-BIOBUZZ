package org.firstinspires.ftc.newbie.ftc_tutorial.architecture;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;

/**
 * ====================================================================
 * ARCHITECTURE BEST PRACTICE: CENTRAL HARDWARE MAP CLASS
 * ====================================================================
 * Instead of writing hardwareMap.get(...) in every single OpMode,
 * create a central RobotHardware class!
 *
 * Usage in OpMode:
 *   RobotHardware robot = new RobotHardware();
 *   robot.init(hardwareMap);
 */
public class RobotHardware {

    // Drivetrain Motors
    public DcMotor leftFront = null;
    public DcMotor leftBack = null;
    public DcMotor rightFront = null;
    public DcMotor rightBack = null;

    // Mechanism Motors & Servos
    public DcMotor armMotor = null;
    public Servo clawServo = null;

    // Sensors
    public IMU imu = null;

    public void init(HardwareMap hwMap) {
        // Initialize Drivetrain Motors
        leftFront  = hwMap.get(DcMotor.class, "leftFront");
        leftBack   = hwMap.get(DcMotor.class, "leftBack");
        rightFront = hwMap.get(DcMotor.class, "rightFront");
        rightBack  = hwMap.get(DcMotor.class, "rightBack");

        leftFront.setDirection(DcMotorSimple.Direction.REVERSE);
        leftBack.setDirection(DcMotorSimple.Direction.REVERSE);
        rightFront.setDirection(DcMotorSimple.Direction.FORWARD);
        rightBack.setDirection(DcMotorSimple.Direction.FORWARD);

        leftFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Initialize Mechanisms
        try {
            armMotor = hwMap.get(DcMotor.class, "armMotor");
            armMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        } catch (Exception ignored) {}

        try {
            clawServo = hwMap.get(Servo.class, "clawServo");
        } catch (Exception ignored) {}

        // Initialize IMU
        try {
            imu = hwMap.get(IMU.class, "imu");
            IMU.Parameters parameters = new IMU.Parameters(new RevHubOrientationOnRobot(
                    RevHubOrientationOnRobot.LogoFacingDirection.UP,
                    RevHubOrientationOnRobot.UsbFacingDirection.FORWARD
            ));
            imu.initialize(parameters);
        } catch (Exception ignored) {}
    }

    public void driveRobotCentric(double y, double x, double rx) {
        double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1.0);
        leftFront.setPower((y + x + rx) / denominator);
        leftBack.setPower((y - x + rx) / denominator);
        rightFront.setPower((y - x - rx) / denominator);
        rightBack.setPower((y + x - rx) / denominator);
    }
}
