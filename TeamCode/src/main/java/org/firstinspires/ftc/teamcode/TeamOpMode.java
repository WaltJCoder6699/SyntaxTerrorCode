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
    //Creates new "runtime" class for OpMode time
    private final ElapsedTime runtime = new ElapsedTime();
    private final Limelight3A limelight = hardwareMap.get(Limelight3A.class, "limelight");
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


    @Override
    public void init() {
        drivetrain.drivetrainInit(hardwareMap); //Bring in the Drivetrain functionality to the OpMode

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
        /* ?Provide instant end to OpMode if gamepad 1 or 2 presses start - Still in Question?
         * if (gamepad1.start || gamepad2.start) {
         *  terminateOpModeNow();
         *}
         */
        mecanumDrive.mecanumDrive(-gamepad1.left_stick_y, gamepad1.right_stick_x, gamepad1.left_stick_x);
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

        if (result.isValid() && limelight.isRunning()) {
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

    public String getFiducialId() {
        LLResult result = limelight.getLatestResult();

        if (result.isValid() && limelight.isRunning()) {
            fiducialResults = result.getFiducialResults();

            for (LLResultTypes.FiducialResult fr : fiducialResults) {
                FidId = fr.getFiducialId();    //Get the specific ID of the AprilTag
            }
            FidIdString = String.valueOf(FidId);
        }
        return FidIdString;
    }

    public String getFamilyId() {
        LLResult result = limelight.getLatestResult();

        if (result.isValid() && limelight.isRunning()) {
            fiducialResults = result.getFiducialResults();

            for (LLResultTypes.FiducialResult fr : fiducialResults) {
                Fam = fr.getFamily();    //Get the specific ID of the AprilTag
            }
        }
        return Fam;
    }

    public String getTargetXDegrees() {
        LLResult result = limelight.getLatestResult();

        if (result.isValid() && limelight.isRunning()) {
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

        if (result.isValid() && limelight.isRunning()) {
            fiducialResults = result.getFiducialResults();

            for (LLResultTypes.FiducialResult fr : fiducialResults) {
                TyD = fr.getTargetYDegrees();    //Get the specific ID of the AprilTag
            }
            TyDString = String.valueOf(TyD);
        }
        return TyDString;
    }


    public void getLatestResult() {
        LLResult result = limelight.getLatestResult();
        if (result != null && result.isValid()) {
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
        boolean targetFound = false;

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


            mecanumDrive.mecanumDrive();
//This will be where the turret aligning the robot to the BeeHive based on camera TargetYDegrees
        }
    }
}





