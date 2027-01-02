package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.DcMotor;

public class Turret {
    Servo turret;

    DcMotor shooter1;
    DcMotor shooter2;
    public void turretInit(HardwareMap hardwareMap) {
        turret = hardwareMap.get(Servo.class, "turretServo");

        shooter1 = hardwareMap.get(DcMotor.class, "shooter1");
        shooter2 = hardwareMap.get(DcMotor.class, "shooter2");

        shooter1.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        shooter2.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        shooter1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        shooter2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        shooter2.setDirection(DcMotorSimple.Direction.REVERSE);
        shooter1.setDirection(DcMotorSimple.Direction.REVERSE);
    }
    /**
     * This controls the Turret.
     * @param outtakePower set to the gamepad control you want to assign to the turret
     */
    public void setOuttakePower(double outtakePower) {
        shooter1.setPower(outtakePower);
        shooter2.setPower(outtakePower);
    }
    public void setTurretRotation(double turretRotation) {
        turret.setPosition(turretRotation);
    }
}

//FTC AprilTag Values:
// Side One: 38, 39, 40, 41,e
// Side Two: 42, 43, 44, 45