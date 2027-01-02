package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class Intake {
    DcMotor intakeMotor;



    public void intakeInit(HardwareMap hardwareMap) {
        //Assign hardware
        intakeMotor = hardwareMap.get(DcMotor.class, "intakeMotor");

        //Set motor settings to preferred settings
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intakeMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    /**
     * This is to run the intake manually via Gamepad left trigger
     */
    public void runIntake(double intakePower) {
        intakeMotor.setPower(intakePower);
    }
}