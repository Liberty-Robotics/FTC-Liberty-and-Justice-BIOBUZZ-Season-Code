package org.firstinspires.ftc.teamcode.autos;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.mechanisms.SwerveDrivetrain;

@Autonomous(name="simpleTimeAuto", group="pollenspire robot")
public class simpleTimeAuto extends LinearOpMode {

    private ElapsedTime runtime = new ElapsedTime();

    @Override
    public void runOpMode() {
        SwerveDrivetrain swerve = new SwerveDrivetrain();
        Gamepad virtualGamepad = new Gamepad();

        telemetry.addData("Status", "Ready to run");
        telemetry.update();

        swerve.init(hardwareMap);
        telemetry.addLine("swerve initialization was a success!");
        telemetry.update();

        waitForStart();

        runtime.reset();
        virtualGamepad.left_stick_y = -0.6f;
        while (opModeIsActive() && (runtime.seconds() < 1.5)) {
            swerve.drive(virtualGamepad, telemetry);
            telemetry.addData("Path", "Leg 1: %4.1f S Elapsed", runtime.seconds());
            telemetry.update();
        }

        runtime.reset();
        virtualGamepad.left_stick_y = 0.6f;
        while (opModeIsActive() && (runtime.seconds() < 1.25)) {
            swerve.drive(virtualGamepad, telemetry);
            telemetry.addData("Path", "Leg 2: %4.1f S Elapsed", runtime.seconds());
            telemetry.update();
        }

        virtualGamepad.left_stick_y = 0.0f;
        swerve.drive(virtualGamepad, telemetry);

        telemetry.addData("Path", "Complete");
        telemetry.update();
        sleep(1000);
    }
}
