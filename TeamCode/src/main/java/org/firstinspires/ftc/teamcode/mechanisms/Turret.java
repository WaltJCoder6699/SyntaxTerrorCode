package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.DcMotor;

public class Turret {
    CRServo turret;

    DcMotor shooter1;
    DcMotor shooter2;
    public void turretInit(HardwareMap hardwareMap) {
        turret = hardwareMap.get(CRServo.class, "turretServo");

        shooter1 = hardwareMap.get(DcMotor.class, "shooter1");
        shooter2 = hardwareMap.get(DcMotor.class, "shooter2");

        shooter2.setDirection(DcMotorSimple.Direction.REVERSE);
        shooter1.setDirection(DcMotorSimple.Direction.REVERSE);
    }
    /**
     * This controls the Turret.
     * @param turretPower set to the gamepad control you want to assign to the turret
     */
    public void setTurretPower(double turretPower) {
        shooter1.setPower(turretPower);
        shooter2.setPower(turretPower);
    }
}

//FTC AprilTag Values:
// Side One: 38, 39, 40, 41,e
// Side Two: 42, 43, 44, 45