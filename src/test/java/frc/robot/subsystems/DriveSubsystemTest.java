package frc.robot.subsystems;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.wpi.first.hal.HAL;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Translation2d;
import edu.wpi.first.math.kinematics.SwerveModuleState;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import frc.robot.Constants.DriveConstants;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * SWERVE MATH TESTS: drives the real DriveSubsystem in simulation and checks the angle and speed
 * each wheel is commanded to.
 *
 * <p>These catch mistakes like swapped modules (front-left wired as front-right), wrong rotation
 * direction, the speed limit not being applied, or a broken X-lock.
 *
 * <p>Module order everywhere is FL, FR, BL, BR. Angles: 0 deg = wheel points to the robot's front,
 * +90 deg = points to the robot's left.
 */
class DriveSubsystemTest {
  private static final double SPEED_TOLERANCE = 1e-3; // meters per second
  private static final double ANGLE_TOLERANCE_DEG = 0.5;

  private static final String[] MODULE_NAMES = {"Front Left", "Front Right", "Back Left", "Back Right"};

  /**
   * Where each wheel sits relative to the robot center, written out here on purpose (not copied
   * from Constants) so a swapped module in Constants or DriveSubsystem is caught.
   */
  private static final Translation2d[] MODULE_LOCATIONS = {
    new Translation2d(DriveConstants.kWheelBase / 2, DriveConstants.kTrackWidth / 2), // FL
    new Translation2d(DriveConstants.kWheelBase / 2, -DriveConstants.kTrackWidth / 2), // FR
    new Translation2d(-DriveConstants.kWheelBase / 2, DriveConstants.kTrackWidth / 2), // BL
    new Translation2d(-DriveConstants.kWheelBase / 2, -DriveConstants.kTrackWidth / 2) // BR
  };

  // One drivetrain for the whole class: each motor's CAN ID can only be opened once.
  private static DriveSubsystem drive;

  @BeforeAll
  static void createDrive() {
    assertTrue(HAL.initialize(500, 0), "WPILib HAL (simulation) failed to start");
    drive = new DriveSubsystem();
  }

  @AfterAll
  static void cleanUp() {
    CommandScheduler.getInstance().unregisterAllSubsystems();
  }

  @BeforeEach
  void resetRobotPose() {
    drive.resetPose(Pose2d.kZero);
    drive.drive(0, 0, 0, false);
  }

  @Test
  void drivingForwardPointsEveryWheelForward() {
    drive.drive(1.0, 0, 0, false);
    for (int i = 0; i < 4; i++) {
      assertWheel(i, 1.0, 0);
    }
  }

  @Test
  void drivingLeftPointsEveryWheelLeft() {
    drive.drive(0, 1.0, 0, false);
    for (int i = 0; i < 4; i++) {
      assertWheel(i, 1.0, 90);
    }
  }

  @Test
  void stoppingCommandsZeroSpeed() {
    drive.drive(2.0, 1.0, 1.0, false);
    drive.drive(0, 0, 0, false);
    SwerveModuleState[] states = drive.getDesiredModuleStates();
    for (int i = 0; i < 4; i++) {
      assertEquals(0, states[i].speedMetersPerSecond, SPEED_TOLERANCE, MODULE_NAMES[i]);
    }
  }

  @Test
  void spinningCounterClockwisePointsWheelsAroundTheCenter() {
    double omega = 1.0; // radians per second, counter-clockwise
    drive.drive(0, 0, omega, false);
    for (int i = 0; i < 4; i++) {
      Translation2d r = MODULE_LOCATIONS[i];
      // A point on a spinning robot moves at (-omega * y, omega * x).
      double expectedAngle = Math.toDegrees(Math.atan2(omega * r.getX(), -omega * r.getY()));
      assertWheel(i, omega * r.getNorm(), expectedAngle);
    }
  }

  @Test
  void tooFastIsScaledDownToMaxSpeed() {
    drive.drive(100.0, 0, 0, false); // way faster than the robot can go
    SwerveModuleState[] states = drive.getDesiredModuleStates();
    for (int i = 0; i < 4; i++) {
      assertTrue(
          Math.abs(states[i].speedMetersPerSecond)
              <= DriveConstants.kMaxSpeedMetersPerSecond + SPEED_TOLERANCE,
          MODULE_NAMES[i] + " was asked to go faster than kMaxSpeedMetersPerSecond");
    }
    assertWheel(0, DriveConstants.kMaxSpeedMetersPerSecond, 0);
  }

  @Test
  void drivingAndSpinningAtFullSpeedStaysUnderMaxSpeed() {
    drive.drive(
        DriveConstants.kMaxSpeedMetersPerSecond,
        DriveConstants.kMaxSpeedMetersPerSecond,
        DriveConstants.kMaxAngularSpeed,
        false);
    for (SwerveModuleState state : drive.getDesiredModuleStates()) {
      assertTrue(
          Math.abs(state.speedMetersPerSecond)
              <= DriveConstants.kMaxSpeedMetersPerSecond + SPEED_TOLERANCE,
          "A wheel was asked to go faster than kMaxSpeedMetersPerSecond");
    }
  }

  @Test
  void fieldRelativeForwardDependsOnHeading() {
    // Facing the field's +X: field-forward is robot-forward.
    drive.drive(1.0, 0, 0, true);
    assertWheel(0, 1.0, 0);

    // Robot turned 90 deg to the left: field-forward is now to the robot's RIGHT (-90 deg).
    drive.resetPose(new Pose2d(0, 0, Rotation2d.fromDegrees(90)));
    drive.drive(1.0, 0, 0, true);
    for (int i = 0; i < 4; i++) {
      assertWheel(i, 1.0, -90);
    }
  }

  @Test
  void xLockPointsEveryWheelAtTheCenter() {
    drive.setX();
    SwerveModuleState[] states = drive.getDesiredModuleStates();
    for (int i = 0; i < 4; i++) {
      assertEquals(0, states[i].speedMetersPerSecond, SPEED_TOLERANCE, MODULE_NAMES[i]);
      // The wheel should lie along the line from the robot center to that wheel (either
      // direction), which is what makes the robot hard to push.
      double toCenterDeg = MODULE_LOCATIONS[i].getAngle().getDegrees();
      double diff = Math.abs(lineAngleDifference(states[i].angle.getDegrees(), toCenterDeg));
      assertTrue(
          diff <= 10,
          MODULE_NAMES[i] + " X-lock angle is " + diff + " deg off the line to the robot center");
    }
  }

  @Test
  void resetPoseSetsPoseAndHeading() {
    Pose2d target = new Pose2d(2.0, 7.0, Rotation2d.fromDegrees(180));
    drive.resetPose(target);
    assertEquals(2.0, drive.getPose().getX(), 1e-6);
    assertEquals(7.0, drive.getPose().getY(), 1e-6);
    assertEquals(180, Math.abs(drive.getHeading().getDegrees()), 1e-6);

    drive.zeroHeading();
    assertEquals(0, drive.getHeading().getDegrees(), 1e-6);
    assertEquals(2.0, drive.getPose().getX(), 1e-6, "zeroHeading should not move the robot");
  }

  // ---------------- helpers ----------------

  private static void assertWheel(int module, double expectedSpeed, double expectedAngleDeg) {
    SwerveModuleState state = drive.getDesiredModuleStates()[module];
    assertEquals(
        expectedSpeed,
        state.speedMetersPerSecond,
        SPEED_TOLERANCE,
        MODULE_NAMES[module] + " speed");
    double angleError =
        state.angle.minus(Rotation2d.fromDegrees(expectedAngleDeg)).getDegrees();
    assertEquals(0, angleError, ANGLE_TOLERANCE_DEG, MODULE_NAMES[module] + " angle");
  }

  /** Difference between two lines' directions, ignoring which way along the line (-90..90). */
  private static double lineAngleDifference(double aDeg, double bDeg) {
    double d = ((aDeg - bDeg) % 180 + 180) % 180;
    return d > 90 ? d - 180 : d;
  }
}
