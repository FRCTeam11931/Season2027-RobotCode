// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.kinematics.SwerveDriveKinematics;

/**
 * Robot-wide numerical constants. Nothing functional belongs here.
 *
 * <p>WPILib coordinate convention: +X points toward the FRONT of the robot, +Y points to the
 * robot's LEFT, and positive rotation is COUNTER-CLOCKWISE when viewed from above.
 */
public final class Constants {
  private Constants() {}

  public static final class OperatorConstants {
    public static final int kDriverControllerPort = 0;

    // Stick values inside this band are treated as zero. Outside it, the output is rescaled so
    // it starts smoothly from 0 instead of jumping (MathUtil.applyDeadband).
    // Raise this if your controller drifts (robot creeps with hands off the sticks).
    // 0.1 still let stick drift through, so it is now 0.15. Keep it under 0.3 or the sticks
    // feel dead.
    public static final double kDriveDeadband = 0.15;

    // Fraction of the robot's max speed the driver can command (0.75 = 75%, same as before).
    public static final double kTeleopSpeedScale = 0.75;
    public static final double kTeleopRotationScale = 0.75;

    // Joystick slew rate limits (acceleration limits), in "stick units per second".
    // Time from 0 to full stick = 1 / rate:  3.0 -> ~0.33 s,  2.0 -> 0.5 s,  1.5 -> ~0.67 s.
    // This is what stops the wheels from sliding/chirping when you start, stop, or reverse.
    // Lower = smoother, less sliding, but less responsive.
    // History: 3.0 slid, 2.0 still slid, now 0.5 (2 s to full stick). Raise toward 1.0 if the
    // robot feels too sluggish. These only affect driver control, not autonomous paths.
    public static final double kTranslationSlewRate = .5;
    public static final double kRotationSlewRate = .5;
  }

  public static final class DriveConstants {
    // ---------------- CAN IDs (matches the physical robot) ----------------
    public static final int kFrontLeftDrivingCanId = 1;
    public static final int kFrontLeftTurningCanId = 2;

    public static final int kFrontRightDrivingCanId = 3;
    public static final int kFrontRightTurningCanId = 4;

    public static final int kBackRightDrivingCanId = 5;
    public static final int kBackRightTurningCanId = 6;

    public static final int kBackLeftDrivingCanId = 7;
    public static final int kBackLeftTurningCanId = 8;

    // ---------------- Chassis geometry ----------------
    // Distance between the centers of the left and right wheels (meters).
    public static final double kTrackWidth = 0.60;
    // Distance between the centers of the front and back wheels (meters).
    public static final double kWheelBase = 0.68;

    // Module order everywhere in this project is: FL, FR, BL, BR.
    public static final SwerveDriveKinematics kDriveKinematics =
        new SwerveDriveKinematics(
            new Translation2d(kWheelBase / 2, kTrackWidth / 2), // Front Left
            new Translation2d(kWheelBase / 2, -kTrackWidth / 2), // Front Right
            new Translation2d(-kWheelBase / 2, kTrackWidth / 2), // Back Left
            new Translation2d(-kWheelBase / 2, -kTrackWidth / 2)); // Back Right

    // ---------------- Module angular offsets (radians) ----------------
    // Added to each module's absolute encoder so that "0" means the wheel points toward the
    // robot's front.
    //
    // These are 0 because the old code had no offsets and driving straight (left stick only)
    // behaved. If, on blocks, a wheel points sideways or backward when you push the left stick
    // forward, set that module's offset here. REV's MAXSwerve template values (for modules
    // installed per REV's recommended orientation and zeroed with the jig) are:
    //   FL = -Math.PI / 2,  FR = 0,  BL = Math.PI,  BR = Math.PI / 2
    // The SmartDashboard keys "Swerve/<module>/Raw Angle (deg)" help you check this.
    public static final double kFrontLeftChassisAngularOffset = 0;
    public static final double kFrontRightChassisAngularOffset = 0;
    public static final double kBackLeftChassisAngularOffset = 0;
    public static final double kBackRightChassisAngularOffset = 0;

    // ---------------- Drive motor inversion (per module) ----------------
    // If a wheel spins the WRONG WAY when you push the left stick forward (on blocks, with the
    // wheel pointing forward), flip that module's value below: false <-> true.
    //
    // Before flipping one, check that the wheel is actually pointing forward. A wheel turned
    // 180 degrees also looks "reversed"; that is fixed with the angular offsets above instead.
    //
    // Inverting the motor also inverts its built-in encoder, so odometry stays correct.
    public static final boolean kFrontLeftDrivingInverted = true; // reversed on the robot
    public static final boolean kFrontRightDrivingInverted = false;
    public static final boolean kBackLeftDrivingInverted = false;
    public static final boolean kBackRightDrivingInverted = true; // reversed on the robot

    // ---------------- Speed limits ----------------
    // Maximum speeds the drivetrain is allowed to command (not the theoretical free speed).
    public static final double kMaxSpeedMetersPerSecond = 4.8;
    public static final double kMaxAngularSpeed = 2 * Math.PI; // radians per second

    // Until a gyro is installed, field-relative driving is unreliable (the heading comes only
    // from wheel odometry and drifts). Set this to true once the gyro is wired in.
    public static final boolean kFieldRelativeByDefault = false;
  }

  public static final class ModuleConstants {
    // MAXSwerve pinion options: 12T (low), 13T (medium), 14T (high), plus extra-high kits.
    // CHECK THIS against your modules: it affects speed and odometry distance accuracy.
    public static final int kDrivingMotorPinionTeeth = 14;

    // NEO Vortex free speed.
    public static final double kDrivingMotorFreeSpeedRps = 6784.0 / 60.0;

    public static final double kWheelDiameterMeters = 0.0762; // 3 inch MAXSwerve wheel
    public static final double kWheelCircumferenceMeters = kWheelDiameterMeters * Math.PI;

    // 45 teeth on the wheel's bevel gear, 22 teeth on the first-stage spur gear,
    // 15 teeth on the bevel pinion.
    public static final double kDrivingMotorReduction =
        (45.0 * 22.0) / (kDrivingMotorPinionTeeth * 15.0);

    public static final double kDriveWheelFreeSpeedMps =
        (kDrivingMotorFreeSpeedRps * kWheelCircumferenceMeters) / kDrivingMotorReduction;

    // Current limits (amps). 50A on the Vortex reduces wheel slip compared to the old 60A.
    public static final int kDrivingMotorCurrentLimit = 50;
    public static final int kTurningMotorCurrentLimit = 20;
  }

  public static final class AutoConstants {
    // PathPlanner path-following PID gains. Tune these once the robot is driving well.
    public static final double kTranslationP = 5.0;
    public static final double kRotationP = 5.0;
  }

  public static final class VisionConstants {
    // Placeholder for PhotonVision settings (camera names, robot-to-camera transforms,
    // standard deviations). See NEXT_STEPS.md.
  }
}
