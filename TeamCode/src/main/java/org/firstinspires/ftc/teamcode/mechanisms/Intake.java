package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class Intake {
    HardwareMap hardwareMap;
    DcMotor intakeMotor;



    public void intakeInit() {
        //Assign hardware
        intakeMotor = hardwareMap.get(DcMotor.class, "intakeMotor");

        //Set motor settings to preferred settings
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intakeMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    /**
     * This is to run the intake manually via Gamepad left trigger
     * @param gamepad set to gamepad
     * @param telemetry set to telemetry
     */
    public void runIntake(double intakeInput) {
        intakeMotor.setPower(intakeInput);
    }
}