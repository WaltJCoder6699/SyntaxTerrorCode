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
    private static Limelight3A limelight;
    //    protected static final List<Integer> sideOne = new ArrayList<>(List.of(38, 39, 40, 41));
    //List side one AprilTag IDs
//    protected static final List<Integer> sideTwo = new ArrayList<>(List.of(42, 43, 44, 45));
    //List side one AprilTag IDs
    private static final int sideOne = 39;
    private static final int sideTwo = 43;
    private static List<LLResultTypes.FiducialResult> fiducialResults;
    /**
     * Provides the Fiducial ID for a detected AprilTag
     */
    private int FidId;
    /**
     * Provides the Family of a detected AprilTag
     */
    private String Fam;
    /**
     * Provides the amount the AprilTag is off from center of the camera view horizontally, in degrees
     */
    private double TxD;
    /**
     * Provides the amount the AprilTag is off from the center of the camera view vertically, in degrees
     */
    private double TyD;

    String FidIdString = String.valueOf(FidId);
    String TxDString = String.valueOf(TxD);
    String TyDString = String.valueOf(TyD);

    private static double DRIVE_CONTROL;
    private static double STRAFE_CONTROL;
    private static double TURN_CONTROL;
    /**
     * Hardware Class Implementations
     */
    Drivetrain drivetrain; //Controls drivetrain

    {
        this.drivetrain = new Drivetrain();
    }
    MecanumDrive mecanumDrive; //Controls the mecanumDrive specifically

    {
        this.mecanumDrive = new MecanumDrive();
    }

    Intake intake; //Controls t

    {
        this.intake = new Intake();
    }

    Turret turret;

    {
        this.turret = new Turret();
    }

    ElapsedTime runtime;

    {
        this.runtime =  new ElapsedTime();
    }


    @Override
    public void init() {
        drivetrain.drivetrainInit(); //Bring in the Drivetrain functionality to the OpMode
        turret.initTurret();
        intake.intakeInit();

        limelight = hardwareMap.get(Limelight3A.class, "limelight");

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

        getLimelightStatus();


        telemetry.addData(">", "Hello!");
        telemetry.addData(">", "Robot Ready.  Press Play.");
    }

    @Override
    public void start() {
        runtime.reset();
    }

    @Override
    public void loop() {
        runtime.time();

        if(gamepad1.crossWasPressed() && gamepad2.crossWasPressed()) {

            telemetry.addData(">", "OpMode terminated");
            End();
        }


        DRIVE_CONTROL = gamepad1.left_stick_y;
        STRAFE_CONTROL = gamepad1.right_stick_x;
        TURN_CONTROL = gamepad1.left_stick_x;


        autoTurret();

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

        if (result.isValid() && limelight.isRunning() && result != null) {
            fiducialResults = result.getFiducialResults();

            for (LLResultTypes.FiducialResult fr : fiducialResults) {
                telemetry.addData("Fiducial", "ID: %d, Family: %s, X: %.2f, Y: %.2f",
                        fr.getFiducialId(),      //Get the specific ID of the AprilTag
                        fr.getFamily(),          //Get the specific family that the AprilTag belongs in?
                        fr.getTargetXDegrees(),  //Get the Degrees X (Horizontal) from the AprilTag
                        fr.getTargetYDegrees()   //Get the Degrees Y (Vertical) from the AprilTag
                );
            }
        }
    }

    public String getFamilyId() {
        LLResult result = limelight.getLatestResult();

        if (result.isValid() && limelight.isRunning() && result != null) {
            fiducialResults = result.getFiducialResults();

            for (LLResultTypes.FiducialResult fr : fiducialResults) {
                Fam = fr.getFamily();    //Get the specific ID of the AprilTag
            }
        }
        return Fam;
    }

    public String getTargetXDegrees() {
        LLResult result = limelight.getLatestResult();

        if (result.isValid() && limelight.isRunning() result != null) {
            fiducialResults = result.getFiducialResults();

            for (LLResultTypes.FiducialResult fr : fiducialResults) {
                TxD = fr.getTargetXDegrees();    //Get the specific ID of the AprilTag
            }
            TxDString = String.valueOf(TxD);
        }
        return TxDString;
    }

    public String getTargetYDegrees() {
        LLResult result = limelight.getLatestResult();

        if (result.isValid() && limelight.isRunning() result != null) {
            fiducialResults = result.getFiducialResults();

            for (LLResultTypes.FiducialResult fr : fiducialResults) {
                TyD = fr.getTargetYDegrees();    //Get the specific ID of the AprilTag
            }
            TyDString = String.valueOf(TyD);
        }
        return TyDString;
    }

    public String getFiducialId() {
        LLResult result = limelight.getLatestResult();

        if (result.isValid() && limelight.isRunning() result != null) {
            fiducialResults = result.getFiducialResults();

            for (LLResultTypes.FiducialResult fr : fiducialResults) {
                FidId = fr.getFiducialId();    //Get the specific ID of the AprilTag
            }
            FidIdString = String.valueOf(FidId);
        }
        return FidIdString;
    }

    public void dumpLimeLight() {
        LLResult result = limelight.getLatestResult();
        if (result.isValid() && limelight.isRunning() && result != null) {
            // Access general information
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

            telemetry.update();
        }
    }

    public void autoTurret() {


        getLatestAprilTagResult();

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

            double yError = Double.parseDouble(getTargetYDegrees());
            double xError = Double.parseDouble(getTargetXDegrees());

            double allowedXRange;
            double allowedYRange;

            for (allowedXRange = 0; xError != allowedXRange; xError = Double.parseDouble(getTargetXDegrees())) {
                double alignDrive = -xError;

                double drive = alignDrive + DRIVE_CONTROL;


                for (allowedYRange = 0; yError != allowedYRange; yError = Double.parseDouble(getTargetYDegrees())) {
                    double alignStrafe = -yError;

                    double strafe = alignStrafe + STRAFE_CONTROL;

                    double turn = TURN_CONTROL;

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

                    if(powersCombined > 1.0) {
                        leftFrontPower /= powersCombined;
                        leftBackPower /= powersCombined;
                        rightFrontPower /= powersCombined;
                        rightBackPower /= powersCombined;
                    }

                    //For debug only

                    if(leftFrontPower > 1.0) {
                        telemetry.addData("Error:", "LeftFront is over 1");

                        End();
                    }
                    if(leftBackPower > 1.0) {
                        telemetry.addData("Error:", "LeftBack is over 1");

                        End();
                    }
                    if(rightFrontPower > 1.0) {
                        telemetry.addData("Error:", "RightFront is over 1");

                        End();
                    }
                    if(rightBackPower > 1.0) {
                        telemetry.addData("Error:", "RightBack is over 1");

                        End();
                    }


                    // Send the finished motor powers to the actual hardware
                    drivetrain.setPowers(leftFrontPower, leftBackPower, rightFrontPower, rightBackPower);
                }
            }
        }
    }
    public void End() {
        terminateOpModeNow();
    }
}





