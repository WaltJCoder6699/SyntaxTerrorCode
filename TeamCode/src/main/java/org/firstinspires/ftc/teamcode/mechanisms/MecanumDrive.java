package org.firstinspires.ftc.teamcode.mechanisms;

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
    public void mecanumDrive(double y, double x, double yaw) {
        // Calculate wheel powers.
        double frontLeftPower    =  y - x - yaw;
        double frontRightPower   =  y + x + yaw;
        double backLeftPower     =  y + x - yaw;
        double backRightPower    =  y - x + yaw;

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
        drivetrain.setPowers(frontLeftPower, backLeftPower, frontRightPower, backRightPower);
    }

}
