package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes.FiducialResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.teamcode.mechanisms.Drivetrain;
import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.MecanumDrive;
import org.firstinspires.ftc.teamcode.mechanisms.Turret;
import java.util.List;

@TeleOp(name="TeamOpMode")
public class TeamOpMode extends OpMode {
    private double driveControl;
    private double strafeControl;
    private double turnControl;

    Drivetrain drivetrain;
    MecanumDrive mecanumDrive;
    Intake intake;
    Turret turret;
    ElapsedTime runtime;
  //;  LimelightHandling llhandling;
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

    //    llhandling = new LimelightHandling(limelight);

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

    //    llhandling.update();


        telemetry.addData(">", "Hello!");
        telemetry.addData(">", "Robot Ready.  Press Play.");
        telemetry.update();
    }

    @Override
    public void start() {
        runtime.reset();
    }

    @Override
    public void loop() {
        if (gamepad1.crossWasPressed() && gamepad2.crossWasPressed()) {
            telemetry.addData(">", "OpMode terminated");
            terminateOpModeNow();
        }

        driveControl = gamepad1.left_stick_y;
        strafeControl = gamepad1.right_stick_x;
        turnControl = gamepad1.left_stick_x;

      //  llhandling.update();

        turret.setTurretPower(gamepad1.right_trigger);
        mecanumDrive.mecanumDrive(driveControl, strafeControl, turnControl);
        telemetry.update();
    }

    public class LimelightHandling {

        Limelight3A limelight;
        private double _FidId;
        private double _TxD;
        private double _TyD;
        private boolean isTargetFound;

        private LimelightHandling(Limelight3A limelight) {
            this.limelight = limelight;
        }

        public double getTxD() {
            return _TxD;
        }

        public double getTyD() {
            return _TyD;
        }

        public double getFidId() {
            return _FidId;
        }

        public boolean getIsTargetFound() {
            return isTargetFound;
        }

        public void update() {
            getLatestLimelightResult();
        }

        private void getLatestLimelightResult() {
            LLResult result = limelight.getLatestResult();

            if (limelight.isRunning() && result != null) {
                if (result.isValid()) {
                    List<FiducialResult> fiducialResults = result.getFiducialResults();

                    if (!fiducialResults.isEmpty()) {
                        FiducialResult fr = fiducialResults.get(0);
                        telemetry.addData("Fiducial", "ID: %d, Family: %s, X: %.2f, Y: %.2f",
                                fr.getFiducialId(),      //Get the specific ID of the AprilTag
                                fr.getFamily(),          //Get the specific family that the AprilTag belongs in?
                                fr.getTargetXDegrees(),  //Get the Degrees X (Horizontal) from the AprilTag
                                fr.getTargetYDegrees()   //Get the Degrees Y (Vertical) from the AprilTag
                        );
                        //Update the class fields for the Limelight
                        _FidId = fr.getFiducialId();
                        _TxD = fr.getTargetXDegrees();
                        _TyD = fr.getTargetYDegrees();
                    }
                }
            } else {
                isTargetFound = false;
            }
        }


        private void autoAimingCalculation() {

            double sideTwo = 43;
            double sideOne = 39;

            double xError = Normalize(1, 360, 0);
            double yError = Normalize(1, 360, 0);


            if (1 == sideOne || 1 == sideTwo) {
                // The Turret is aligned
                if (xError <= 0.1) {
                    telemetry.addData(">", "Turret Aligned X");
                } else if (xError > 0.1) { //The Turret is reversed until the camera aligns
                    turret.setTurretPower(-xError);
                } else if (-xError < -0.1) { //The Turret is forwarded until the camera aligns
                    turret.setTurretPower(xError);
                }
                //Handles the turret vertical offset, driving the robot based on the camera offset vertically.

                // create error double - amount camera is facing away from center of AprilTag, in double type
                double allowedXRange = 0;
                double allowedYRange = 0;

                double drive;
                double strafe;
                double turn;

                if (xError != allowedXRange) {
                    double alignDrive = -xError;

                    drive = alignDrive + driveControl;

                    if (yError != allowedYRange) {
                        double alignStrafe = -yError;

                        strafe = alignStrafe + strafeControl;

                        turn = turnControl;

                        // Create power vars
                        double leftFrontPower;
                        double leftBackPower;
                        double rightFrontPower;
                        double rightBackPower;

                        // Assign power vars with drive vars
                        leftFrontPower = drive + strafe + turn;
                        leftBackPower = drive - strafe + turn;
                        rightFrontPower = drive - strafe - turn;
                        rightBackPower = drive + strafe - turn;

                        double powersCombined = Math.max(Math.abs(leftFrontPower), Math.abs(leftBackPower));
                        powersCombined = Math.max(powersCombined, Math.abs(rightFrontPower));
                        powersCombined = Math.max(powersCombined, Math.abs(rightBackPower));

                        if (powersCombined > 1.0) {
                            leftFrontPower /= powersCombined;
                            leftBackPower /= powersCombined;
                            rightFrontPower /= powersCombined;
                            rightBackPower /= powersCombined;
                        }

                        // Send the finished motor powers to the actual hardware
                        drivetrain.setPowers(leftFrontPower, leftBackPower, rightFrontPower, rightBackPower);
                    }
                }
            }
        }
    }

    public double returnCurrentTime() {
        time = runtime.milliseconds();

        telemetry.addData("Time", time);

        return time;
    }

    public double Normalize(double x, double max, double min) {
        return (x - min) / (max - min);
    }
}




