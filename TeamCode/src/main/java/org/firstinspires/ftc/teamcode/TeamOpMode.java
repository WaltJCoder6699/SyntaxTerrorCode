package org.firstinspires.ftc.teamcode;

import static org.firstinspires.ftc.teamcode.mechanisms.LimelightHandling.Normalize;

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
    boolean intakeActive;
    boolean currentLeftBumper;
    boolean previousLeftBumper;
    boolean currentRightBumper;
    boolean previousRightBumper;
    double driveControl;
    double strafeControl;
    double turnControl;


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
        telemetry.setMsTransmissionInterval(1);

        limelight.pipelineSwitch(0);
        limelight.setPollRateHz(100);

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


        // Dead zone and imprecision handling //
        if (Math.abs(gamepad1.left_stick_y) > 0.1) {
            driveControl = Normalize(gamepad1.left_stick_y, 0.75, -0.75);
        } else {
            driveControl = 0;
        }
        if (Math.abs(gamepad1.left_stick_x) > 0.1) {
            strafeControl = Normalize(gamepad1.left_stick_x, 0.75, -0.75);
        } else {
            strafeControl = 0;
        }
        if (Math.abs(gamepad1.right_stick_x) > 0.1) {
            turnControl = Normalize(gamepad1.right_stick_x, 0.75, -0.75);
        } else {
            turnControl = 0;
        }

        mecanumDrive.mecanumDrive(driveControl, strafeControl, turnControl);

        llhandling.update();

        turret.setOuttakePower(gamepad1.right_trigger);

        currentRightBumper = gamepad1.right_bumper;
        currentLeftBumper = gamepad1.left_bumper;

        if (currentRightBumper && !previousRightBumper) {
            intakeActive = !intakeActive;
            intake.runIntake(intakeActive ? 1 : 0);
        } else if (currentRightBumper && intakeActive && currentLeftBumper) {
            intake.runIntake(-0.25);
        }
        previousRightBumper = currentRightBumper;

        telemetry.update();
    }
    @Override
    public void stop() {
        mecanumDrive.mecanumDrive(0, 0, 0);
        limelight.stop();
        turret.setOuttakePower(0);
        intake.runIntake(0);
        telemetry.addData(">", "Bye!");
        telemetry.addData("Courtesy of", "Walter Johnston");
    }
}




