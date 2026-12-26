package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.mechanisms.Drivetrain;
import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.MecanumDrive;
import org.firstinspires.ftc.teamcode.mechanisms.Turret;
import java.util.List;

@TeleOp
public class TeamOpMode extends OpMode {
    private double DRIVE_CONTROL;
    private double STRAFE_CONTROL;
    private double TURN_CONTROL;
    private double FidId;
    Drivetrain drivetrain = new Drivetrain();
    MecanumDrive mecanumDrive = new MecanumDrive(drivetrain);
    Intake intake = new Intake();
    Turret turret = new Turret();
    ElapsedTime runtime = new ElapsedTime();
    LimelightHandling llhandling;


    @Override
    public void init() {
        drivetrain.drivetrainInit(hardwareMap); //Bring in the Drivetrain functionality to the OpMode
        turret.turretInit(hardwareMap);
        intake.intakeInit(hardwareMap);

        Limelight3A limelight = hardwareMap.get(Limelight3A.class, "limelight");

        llhandling = new LimelightHandling(limelight);

        /*
        This is for setting up the Limelight;
            1) Shorten the Transmission Interval so that the camera feed updates within 11 milliseconds
            2) Default Image processing pipeline
            3) Starts polling for data.  If you neglect to call start(), getLatestResult() will return null
            4) Tells telemetry to update the Driver Hub with current results

         */
        telemetry.setMsTransmissionInterval(11);

        limelight.pipelineSwitch(0);

        /*
         * Starts polling for data.  If you neglect to call start(), getLatestResult() will return null.
         */
        limelight.start();

        telemetry.update();

        llhandling.getLimelightStatus();
        llhandling.update();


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
            End();
        }

        DRIVE_CONTROL = gamepad1.left_stick_y;
        STRAFE_CONTROL = gamepad1.right_stick_x;
        TURN_CONTROL = gamepad1.left_stick_x;

        llhandling.update();

        TyD = llhandling.getTyD();
        TxD = llhandling.getTxD();
        FidId = llhandling.getFidId();

        autoTurret();
    }

    public class LimelightHandling {

        Limelight3A limelight;
        private int FidId;
        private String Fam;
        private double TxD;
        private double TyD;
        private boolean isTargetFound;

        private LimelightHandling(Limelight3A limelight) {
            this.limelight = limelight;
        }

        public String getFam() {
            return Fam;
        }

        public double getTxD() {
            return TxD;
        }

        public double getTyD() {
            return TyD;
        }

        public double getFidId() {
            return FidId;
        }

        public boolean getIsTargetFound() {
            return isTargetFound;
        }

        public void update() {
            getLatestAprilTagResult();
        }

        public void dumpLimeLightTelemetry() {
            LLResult result = limelight.getLatestResult();
            if (limelight.isRunning() && result != null) {
                if (result.isValid()) {
                    // Post to Telemetry general information
                    Pose3D Botpose = result.getBotpose();
                    double captureLatency = result.getCaptureLatency();
                    double targetingLatency = result.getTargetingLatency();
                    double parseLatency = result.getParseLatency();
                    double LLlatency = captureLatency + targetingLatency;
                    String pythonOutput = java.util.Arrays.toString(result.getPythonOutput());
                    telemetry.addData("LL Latency", LLlatency);
                    telemetry.addData("Parse Latency", parseLatency);
                    telemetry.addData("PythonOutput", pythonOutput);

                    telemetry.addData("tx", result.getTx());
                    telemetry.addData("txnc", result.getTxNC());
                    telemetry.addData("ty", result.getTy());
                    telemetry.addData("tync", result.getTyNC());

                    telemetry.addData("Botpose", Botpose.toString());

                    // Access fiducial results
                    List<LLResultTypes.FiducialResult> fiducialResults = result.getFiducialResults();
                    for (LLResultTypes.FiducialResult fr : fiducialResults) {
                        telemetry.addData("Fiducial", "ID: %d, Family: %s, X: %.2f, Y: %.2f", fr.getFiducialId(), fr.getFamily(), fr.getTargetXDegrees(), fr.getTargetYDegrees());
                    }
                }

                telemetry.update();
            } else {
                isTargetFound = false;
            }
        }

        public void getLimelightStatus() {
            LLStatus status = limelight.getStatus();
            telemetry.addData("Name", "%s",
                    status.getName());
            telemetry.addData("LL", "Temp: %.1fC, CPU: %.1f%%, FPS: %d",
                    status.getTemp(), status.getCpu(), (int) status.getFps());
            telemetry.addData("Pipeline", "Index: %d, Type: %s",
                    status.getPipelineIndex(), status.getPipelineType());
            //Post to Telemetry the current stats of Limelight Hardware
            limelight.getStatus();
            telemetry.addData("Name", "%s",
                    status.getName());
            telemetry.addData("LL", "Temp: %.1fC, CPU: %.1f%%, FPS: %d",
                    status.getTemp(), status.getCpu(), (int) status.getFps());
            telemetry.addData("Pipeline", "Index: %d, Type: %s",
                    status.getPipelineIndex(), status.getPipelineType());
        }

        public void getLatestAprilTagResult() {
            LLResult result = limelight.getLatestResult();

            if (limelight.isRunning() && result != null) {
                if (result.isValid()) {
                    List<LLResultTypes.FiducialResult> fiducialResults = result.getFiducialResults();

                    for (LLResultTypes.FiducialResult fr : fiducialResults) {
                        telemetry.addData("Fiducial", "ID: %d, Family: %s, X: %.2f, Y: %.2f",
                                fr.getFiducialId(),      //Get the specific ID of the AprilTag
                                fr.getFamily(),          //Get the specific family that the AprilTag belongs in?
                                fr.getTargetXDegrees(),  //Get the Degrees X (Horizontal) from the AprilTag
                                fr.getTargetYDegrees()   //Get the Degrees Y (Vertical) from the AprilTag
                        );
                        //Update the class fields for the Limelight
                        FidId = fr.getFiducialId();
                        TxD = fr.getTargetXDegrees();
                        TyD = fr.getTargetYDegrees();
                        Fam = fr.getFamily();
                    }
                }
            } else {
                isTargetFound = false;
            }
        }
    }

    public void autoTurret(double TxD, double TyD) {

        int sideTwo = 43;
        int sideOne = 39;
        //    protected static final List<Integer> sideOne = new ArrayList<>(List.of(38, 39, 40, 41));
        //List side one AprilTag IDs
        //    protected static final List<Integer> sideTwo = new ArrayList<>(List.of(42, 43, 44, 45));
        //List side one AprilTag IDs

        if (FidId == sideOne || FidId == sideTwo) {
            // The Turret is aligned
            if (TxD == 0) {
                telemetry.addData(">", "Turret Aligned X");
                telemetry.update();
            }
            //The Turret is reversed until the camera aligns
            else if (TxD > 0.1) {
                turret.setTurretPower(-TxD);
            }
            //The Turret is forwarded until the camera aligns
            else if (TxD < -0.1) {
                turret.setTurretPower(TxD);
            }
            //Handles the turret vertical offset, driving the robot based on the camera offset vertically.

            // create error double - amount camera is facing away from center of AprilTag, in double type
            double allowedXRange = 0;
            double allowedYRange = 0;
            
            double drive = 0;
            double strafe;
            double turn;

            if(TxD !=  allowedXRange) {
                double alignDrive = -TxD;

                drive = alignDrive + DRIVE_CONTROL;
            }
                if(TyD != allowedYRange) {
                    double alignStrafe = -TyD;

                    strafe = alignStrafe + STRAFE_CONTROL;

                    turn = TURN_CONTROL;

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

    public double CurrentTime() {
        time = runtime.milliseconds();

        telemetry.addData("Time", time);

        return time;
    }

    public void End() {
        terminateOpModeNow();
    }
}




