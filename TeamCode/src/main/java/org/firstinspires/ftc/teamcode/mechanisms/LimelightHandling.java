package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import org.firstinspires.ftc.robotcore.external.Telemetry;

import java.util.List;

public class LimelightHandling {

    Telemetry telemetry;
    Limelight3A limelight;
    Turret turret;
    private int i = 0;
    private double _FidId;
    private double _TxD;
    private double _TyD;
    private double alignDrive = 0;
    private double alignStrafe = 0;
    private boolean isTargetFound;
    private boolean isTurretAligned;
    private List<LLResultTypes.FiducialResult> fiducialResults;

    public LimelightHandling(Limelight3A limelight, Telemetry telemetry, Turret turret) {
        this.limelight = limelight;
        this.telemetry = telemetry;
        this.turret = turret;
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
    public boolean getIsTurretAligned() {
        return isTurretAligned;
    }
    public double getAlignDrive() {
        return alignDrive;
    }
    public double getAlignStrafe() {
        return alignStrafe;
    }
    public List<LLResultTypes.FiducialResult> getFiducialResults() {
        return fiducialResults;
    }

    public void setFiducialResults(List<LLResultTypes.FiducialResult> fiducialResults) {
        this.fiducialResults = fiducialResults;
    }

    public void update() {
        getLatestLimelightResult();
        autoAimingCalculation();
    }

    private void getLatestLimelightResult() {
        LLResult result = limelight.getLatestResult();

        if (!getIsTargetFound()) {
            i = 0;
        } else {
            i++;
        }

        if (limelight.isRunning() && result != null) {
            if (result.isValid()) {
               setFiducialResults(result.getFiducialResults());

                if (!fiducialResults.isEmpty()) {
                    try {
                        LLResultTypes.FiducialResult fr = fiducialResults.get(i);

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
                        isTargetFound = true;
                    }
                    catch (NullPointerException e) {
                        LLResultTypes.FiducialResult fr = fiducialResults.get(0);
                        i = 0;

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
                        isTargetFound = true;
                    }

                } else {
                    isTargetFound = false;
                }
            } else {
                isTargetFound = false;
            }
        } else {
            isTargetFound = false;
        }
    }


    private void autoAimingCalculation() {

        double xError = Normalize(_TxD, 360, 0);
        double yError = Normalize(_TyD, 360, 0);

        if(isTargetFound) {
                double allowedXRange = 0;
                double allowedYRange = 0;

                if (xError != allowedXRange) {
                    alignDrive = -xError;
                    if (yError != allowedYRange) {
                        alignStrafe = -yError;
                    }
                }

        }
    }
    public static double Normalize(double x, double max, double min) {
        return (x - min) / (max - min);
    }
}
