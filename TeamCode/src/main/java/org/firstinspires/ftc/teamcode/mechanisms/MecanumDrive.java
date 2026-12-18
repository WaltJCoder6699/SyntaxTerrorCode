package org.firstinspires.ftc.teamcode.mechanisms;

/**
 * This is the class for running a Mecanum Drive robot
 * Implement it at the start of your class like so:
 * @code MecanumDrive mecanumDrive = new MecanumDrive();
 */

public class MecanumDrive {
    private final Drivetrain drivetrain;

    public MecanumDrive(Drivetrain drivetrain) {
        this.drivetrain = drivetrain;
    }



    /**
     * Instantiate this as a method to give control for a mecanum drive robot
     * You can set the params drive, strafe, and turn to the Gamepad controls
     * you wish to set them to
     */
    public void mecanumDrive(double drive, double strafe, double turn) {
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

        // Send the finished motor powers to the actual hardware
        drivetrain.setPowers(leftFrontPower, leftBackPower, rightFrontPower, rightBackPower);
    }
}
