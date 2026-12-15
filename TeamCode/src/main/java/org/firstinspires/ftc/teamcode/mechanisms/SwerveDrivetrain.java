package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoImplEx;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

public class SwerveDrivetrain {
    private static final double TRACK_WIDTH = 14.6;
    private static final double WHEEL_BASE = 11.125;
    private static final double R = Math.hypot(WHEEL_BASE, TRACK_WIDTH);

    private final DcMotorEx[] driveMotors = new DcMotorEx[4];
    private final Servo[] steeringServos = new Servo[4];
    private final driveModule[] modules = new driveModule[4];
    private IMU imu;

    public void init(HardwareMap hwMap) {
        driveMotors[0] = hwMap.get(DcMotorEx.class, "frontLeftDrive");
        driveMotors[1] = hwMap.get(DcMotorEx.class, "frontRightDrive");
        driveMotors[2] = hwMap.get(DcMotorEx.class, "backLeftDrive");
        driveMotors[3] = hwMap.get(DcMotorEx.class, "backRightDrive");



        steeringServos[0] = hwMap.get(Servo.class, "frontLeftSteer");
        steeringServos[1] = hwMap.get(Servo.class, "frontRightSteer");
        steeringServos[2] = hwMap.get(Servo.class, "backLeftSteer");
        steeringServos[3] = hwMap.get(Servo.class, "backRightSteer");

        // set PIDF values; TODO update after testing
        for (int i = 0; i < 4; i++) {
            double kP = 0.00;
            double kI = 0.00;
            double kD = 0.00;
            double kF = 0.00;

            driveMotors[i].setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
            driveMotors[i].setMode(DcMotorEx.RunMode.RUN_USING_ENCODER);
            driveMotors[i].setVelocityPIDFCoefficients(kP, kI, kD, kF);

            if (steeringServos[i] instanceof ServoImplEx) {
                ((ServoImplEx) steeringServos[i]).setPwmRange(new PwmControl.PwmRange(500, 2500));
            }

            modules[i] = new driveModule(driveMotors[i], steeringServos[i]);
        }

        IMU.Parameters IMUparameters = new IMU.Parameters(
                new RevHubOrientationOnRobot(
                        RevHubOrientationOnRobot.LogoFacingDirection.RIGHT,
                        RevHubOrientationOnRobot.UsbFacingDirection.UP
                )
        );

        imu = hwMap.get(IMU.class, "imu");
        imu.initialize(IMUparameters);
        imu.resetYaw();
    }

    public void drive(Gamepad gamepad, Telemetry telemetry) {
        if (gamepad.options || gamepad.back) {
            imu.resetYaw();
        }

        double headingRadians = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);

        double deadzone = 0.5;

        double turn = -gamepad.right_stick_x;
        double joystickX = gamepad.left_stick_x;
        double joystickY = gamepad.left_stick_y;

        if (Math.abs(joystickX) < deadzone) joystickX = 0.0;
        if (Math.abs(joystickY) < deadzone) joystickY = 0.0;

        if (telemetry != null) {
            telemetry.addData("Heading", headingRadians);
            telemetry.addLine();
        }

        // Field Centric Conversion
        double cosHeading = Math.cos(headingRadians);
        double sinHeading = Math.sin(headingRadians);

        double fwd = joystickY * cosHeading + joystickX * sinHeading;
        double strafe = -joystickY * sinHeading + joystickX * cosHeading;

        // Swerve Drivetrain Math
        double a = strafe - turn * (WHEEL_BASE / R);
        double b = strafe + turn * (WHEEL_BASE / R);
        double c = fwd - turn * (TRACK_WIDTH / R);
        double d = fwd + turn * (TRACK_WIDTH / R);

        // Calculate Target Speeds for each module
        double flSpeed = Math.hypot(b, c); // Front Left
        double frSpeed = Math.hypot(b, d); // Front Right
        double blSpeed = Math.hypot(a, c); // Back Left
        double brSpeed = Math.hypot(a, d); // Back Right

        // Calculate Target Angles for each module
        double flAngle = Math.toDegrees(Math.atan2(b, c));
        double frAngle = Math.toDegrees(Math.atan2(b, d));
        double blAngle = Math.toDegrees(Math.atan2(a, c));
        double brAngle = Math.toDegrees(Math.atan2(a, d));

        // Normalize speeds so they never try to exceed 1.0 power scale
        double maxSpeed = Math.max(Math.max(flSpeed, frSpeed), Math.max(blSpeed, brSpeed));
        if (maxSpeed > 1.0) {
            flSpeed /= maxSpeed;
            frSpeed /= maxSpeed;
            blSpeed /= maxSpeed;
            brSpeed /= maxSpeed;
        }

        if (telemetry != null) {
            modules[0].displayTelemetry(telemetry, flAngle, flSpeed, steeringServos[0], "Front Left");
            telemetry.addLine();
            modules[1].displayTelemetry(telemetry, frAngle, frSpeed, steeringServos[1], "Front Right");
            telemetry.addLine();
            modules[2].displayTelemetry(telemetry, blAngle, blSpeed, steeringServos[2], "Back Left");
            telemetry.addLine();
            modules[3].displayTelemetry(telemetry, brAngle, brSpeed, steeringServos[3], "Back Right");
            telemetry.addLine();
        }

        modules[0].update(flSpeed, flAngle);
        modules[1].update(frSpeed, frAngle);
        modules[2].update(blSpeed, blAngle);
        modules[3].update(brSpeed, brAngle);
    }

    public void setServoPosition(double servoPos) {
        for (Servo servo : steeringServos) {
            if (servo != null) {
                servo.setPosition(servoPos);
            }
        }
    }

    public void setDefensiveStance() {
//        still testing
        modules[0].update(0, 135);
        modules[1].update(0, 45);
        modules[2].update(0, 45);
        modules[3].update(0, 135);
    }
}
