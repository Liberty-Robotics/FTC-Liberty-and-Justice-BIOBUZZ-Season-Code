package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoImplEx;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class driveModule {
    private final Servo servo;
    private final DcMotorEx motor;

    // TODO update value after testing
    final double maxVelocity = 0.0;

    public driveModule(DcMotorEx motor, Servo servo) {
        this.motor = motor;
        this.servo = servo;
    }

    public void update(double motorSpeed, double targetAngle) {
        if (Math.abs(motorSpeed) < 0.05) {
            motorSpeed = 0.0;
        }

        while (targetAngle > 180.0) targetAngle -= 360.0;
        while (targetAngle < -180.0) targetAngle += 360.0;

        if (targetAngle > 90.0) {
            targetAngle -= 180.0;
            motorSpeed = -motorSpeed;
        } else if (targetAngle < -90.0) {
            targetAngle += 180.0;
            motorSpeed = -motorSpeed;
        }

        double targetPosition = (targetAngle + 90.0) / 180.0;
        targetPosition = Math.max(0.0, Math.min(1.0, targetPosition));

        if (servo != null) {
            servo.setPosition(targetPosition);
        }

        if (motor != null) {
            motor.setVelocity(motorSpeed * (maxVelocity * 0.85));
        }
    }

    public void displayTelemetry(Telemetry telemetry, double angle, double speed, Servo servo, String moduleName) {
        if (telemetry == null) return;
        telemetry.addData(moduleName + " Angle", angle);
        telemetry.addData(moduleName + " Speed", speed);
        telemetry.addData(moduleName + " Servo Pos", servo != null ? servo.getPosition() : "NOT CONNECTED");
    }
}
