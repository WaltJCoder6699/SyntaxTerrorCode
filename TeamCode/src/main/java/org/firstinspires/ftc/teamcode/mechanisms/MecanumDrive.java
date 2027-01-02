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
     * Move robot according to desired axes motions
     * Positive X is forward
     * Positive Y is strafe left
     * Positive Yaw is counter-clockwise
     */
    public void mecanumDrive(double x, double y, double yaw) {
        // Calculate wheel powers.
        double frontLeftPower    =  x - y - yaw;
        double frontRightPower   =  x + y + yaw;
        double backLeftPower     =  x + y - yaw;
        double backRightPower    =  x - y + yaw;

        // Normalize wheel powers to be less than 1.0
        double max = Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower));
        max = Math.max(max, Math.abs(backLeftPower));
        max = Math.max(max, Math.abs(backRightPower));

        if (max > 1.0) {
            frontLeftPower /= max;
            frontRightPower /= max;
            backLeftPower /= max;
            backRightPower /= max;
        }

        // Send powers to the wheels.
        drivetrain.setPowers(frontLeftPower, frontRightPower, backLeftPower, backRightPower);
    }

}
