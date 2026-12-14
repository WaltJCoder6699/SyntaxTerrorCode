package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Turret {
    private HardwareMap hardwareMap;
    CRServo turret;

    public void initTurret() {
        turret = hardwareMap.get(CRServo.class, "turretServo");
    }
    /**
     * This controls the Turret.
     * @param turretPower set to the gamepad control you want to assign to the turret
     */
    public void setTurretPower(double turretPower) {
        turret.setPower(turretPower);
    }
}

//FTC AprilTag Values:
// Side One: 38, 39, 40, 41,
// Side Two: 42, 43, 44, 45