package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.teamcode.mechanisms.Drivetrain;
import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.MecanumDrive;
import org.firstinspires.ftc.teamcode.mechanisms.Turret;
import org.firstinspires.ftc.teamcode.mechanisms.LimelightHandling;

@TeleOp(name="TeamOpMode")
public class TeamOpMode extends OpMode  {

    Drivetrain drivetrain;
    MecanumDrive mecanumDrive;
    Intake intake;
    Turret turret;
    ElapsedTime runtime;
    LimelightHandling llhandling;
    Limelight3A limelight;


    @Override
    public void init() {
        // Initialize Class Objects //
        drivetrain = new Drivetrain();
        drivetrain.drivetrainInit(hardwareMap);

        mecanumDrive = new MecanumDrive(drivetrain);

        turret = new Turret();
        turret.turretInit(hardwareMap);

        intake = new Intake();
        intake.intakeInit(hardwareMap);

        runtime = new ElapsedTime();

        limelight = hardwareMap.get(Limelight3A.class, "limelight");

        llhandling = new LimelightHandling(
                limelight,
                telemetry,
                turret
        );

        /*
        This is for setting up the Limelight;
            1) Shorten the Transmission Interval so that the camera feed updates within 11 milliseconds
            2) Default Image processing pipeline
            3) Starts polling for data.
            4) Tells telemetry to update the Driver Hub with current results

         */
        telemetry.setMsTransmissionInterval(10);

        limelight.pipelineSwitch(0);
        limelight.setPollRateHz(100);
        // Telemetry will update 10x as fast as limelight; just keep that in mind

        /*
         * Starts polling for data.  If you neglect to call start(), getLatestResult() will return null.
         */
        limelight.start();

        llhandling.update();

        telemetry.addData(">", "Hello!");
        telemetry.update();
    }

    @Override
    public void start() {
        runtime.reset();
    }

    @Override
    public void loop() {


        double driveControl = gamepad1.left_stick_y;
        double strafeControl = gamepad1.right_stick_x;
        double turnControl = gamepad1.left_stick_x;

        llhandling.update();

        double alignDrive = llhandling.getAlignDrive();
        double alignStrafe = llhandling.getAlignStrafe();

        turret.setOuttakePower(gamepad1.right_trigger);

        if(!gamepad1.left_bumper) {
            mecanumDrive.mecanumDrive(driveControl, strafeControl, turnControl);
        } else {
            mecanumDrive.mecanumDrive(driveControl + alignDrive, strafeControl + alignStrafe, turnControl);
            telemetry.addData(">", "Auto Travel to AprilTag Active");
        }

        if (gamepad1.right_bumper) {
                intake.runIntake(1);
        }

        telemetry.update();
    }
}




