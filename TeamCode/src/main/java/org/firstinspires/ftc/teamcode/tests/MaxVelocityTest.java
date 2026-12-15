package org.firstinspires.ftc.teamcode.tests;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp
public class MaxVelocityTest extends LinearOpMode {
    DcMotorEx motor;
    double currentVelocity;
    double maxVelocity = 0.0;
    boolean isMotorPowered = false;

    @Override
    public void runOpMode() {
        motor = hardwareMap.get(DcMotorEx.class, "frontLeftDrive");
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        waitForStart();

        while (opModeIsActive()) {
            // toggle motor on/off
            telemetry.addLine("Press A to toggle motor on/off");

            if (gamepad1.aWasPressed()) {
                isMotorPowered = !isMotorPowered;
                motor.setPower(isMotorPowered ? 1.0 : 0.0);
            }

            if (isMotorPowered) {
                currentVelocity = motor.getVelocity();

                if (currentVelocity > maxVelocity) {
                    maxVelocity = currentVelocity;
                }
            }

            telemetry.addData("Current Velocity", currentVelocity);
            telemetry.addData("Maximum Velocity", maxVelocity); // ~2,796 for our gobilda motor

            if (maxVelocity > 0) {
                calculatePIDFValues(maxVelocity);
            }

            telemetry.update();
        }
    }

    public void calculatePIDFValues(double maxVelocity) {
        double kF = 32767 / maxVelocity;
        double kP = 0.1 * kF;
        double kI = 0.1 * kP;
        double kD = 0;

        telemetry.addLine("PIDF Values: ");

        telemetry.addData("kF", kF);
        telemetry.addData("kP", kP);
        telemetry.addData("kI", kI);
        telemetry.addData("kD", kD);

        telemetry.addLine();
    }
}