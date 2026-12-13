package frc.robot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import frc.robot.Constants.AutoConstants;
import frc.robot.Constants.DriveConstants;
import frc.robot.Constants.ModuleConstants;
import frc.robot.Constants.OperatorConstants;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * SANITY CHECKS on Constants.java. These catch typos before they reach the robot: a duplicated
 * CAN ID, a negative wheelbase, a speed the motors can't reach, or a current limit that would cook
 * a motor.
 *
 * <p>If one of these fails after you changed a constant on purpose, double-check the new value
 * with a mentor. If it really is right, update the limit in this test in the same pull request and
 * explain why in the PR description.
 */
class ConstantsTest {

  // ---------------- CAN IDs ----------------

  private static final List<Integer> DRIVE_CAN_IDS =
      List.of(
          DriveConstants.kFrontLeftDrivingCanId,
          DriveConstants.kFrontLeftTurningCanId,
          DriveConstants.kFrontRightDrivingCanId,
          DriveConstants.kFrontRightTurningCanId,
          DriveConstants.kBackLeftDrivingCanId,
          DriveConstants.kBackLeftTurningCanId,
          DriveConstants.kBackRightDrivingCanId,
          DriveConstants.kBackRightTurningCanId);

  @Test
  void driveCanIdsAreUnique() {
    Set<Integer> seen = new HashSet<>();
    for (int id : DRIVE_CAN_IDS) {
      assertTrue(seen.add(id), "CAN ID " + id + " is used by more than one swerve motor");
    }
  }

  @Test
  void driveCanIdsAreInValidRange() {
    // 0 is the factory default for new SPARKs (so a new, unconfigured motor would collide with it)
    // and 63 is the broadcast ID. Valid device IDs are 1-62.
    for (int id : DRIVE_CAN_IDS) {
      assertTrue(id >= 1 && id <= 62, "CAN ID " + id + " must be between 1 and 62");
    }
  }

  // ---------------- Chassis geometry ----------------

  @Test
  void chassisDimensionsAreRealistic() {
    // Wheel-center distances in meters. Anything outside 0.3-1.0 m is almost certainly a typo
    // (for example inches typed instead of meters).
    assertTrue(
        DriveConstants.kTrackWidth >= 0.3 && DriveConstants.kTrackWidth <= 1.0,
        "kTrackWidth should be in meters (0.3 to 1.0), was " + DriveConstants.kTrackWidth);
    assertTrue(
        DriveConstants.kWheelBase >= 0.3 && DriveConstants.kWheelBase <= 1.0,
        "kWheelBase should be in meters (0.3 to 1.0), was " + DriveConstants.kWheelBase);
  }

  @Test
  void moduleAngularOffsetsAreWithinOneTurn() {
    double[] offsets = {
      DriveConstants.kFrontLeftChassisAngularOffset,
      DriveConstants.kFrontRightChassisAngularOffset,
      DriveConstants.kBackLeftChassisAngularOffset,
      DriveConstants.kBackRightChassisAngularOffset
    };
    for (double offset : offsets) {
      // Offsets are in RADIANS. A value like 90 means someone typed degrees.
      assertTrue(
          Math.abs(offset) <= 2 * Math.PI,
          "Module offsets are radians (use Math.PI / 2, not 90). Got " + offset);
    }
  }

  // ---------------- Speeds and gearing ----------------

  @Test
  void drivingGearReductionMatchesPinion() {
    // MAXSwerve: 45T bevel x 22T spur / (pinion x 15T bevel pinion). 14T pinion -> about 4.71:1.
    double expected = (45.0 * 22.0) / (ModuleConstants.kDrivingMotorPinionTeeth * 15.0);
    assertEquals(expected, ModuleConstants.kDrivingMotorReduction, 1e-9);
    assertTrue(
        ModuleConstants.kDrivingMotorPinionTeeth >= 12
            && ModuleConstants.kDrivingMotorPinionTeeth <= 16,
        "MAXSwerve pinions come in 12-16 teeth");
  }

  @Test
  void maxSpeedIsBelowWheelFreeSpeed() {
    // The robot can't drive faster than the wheels' free speed. If kMaxSpeedMetersPerSecond is
    // higher, the code asks for a speed the motors can never reach and driving feels wrong.
    assertTrue(
        DriveConstants.kMaxSpeedMetersPerSecond > 0,
        "kMaxSpeedMetersPerSecond must be positive");
    assertTrue(
        DriveConstants.kMaxSpeedMetersPerSecond <= ModuleConstants.kDriveWheelFreeSpeedMps,
        String.format(
            "kMaxSpeedMetersPerSecond (%.2f m/s) is faster than the wheel free speed (%.2f m/s)",
            DriveConstants.kMaxSpeedMetersPerSecond, ModuleConstants.kDriveWheelFreeSpeedMps));
  }

  @Test
  void maxAngularSpeedIsReasonable() {
    // Between a quarter turn and two full turns per second.
    assertTrue(
        DriveConstants.kMaxAngularSpeed >= Math.PI / 2
            && DriveConstants.kMaxAngularSpeed <= 4 * Math.PI,
        "kMaxAngularSpeed is in radians per second; got " + DriveConstants.kMaxAngularSpeed);
  }

  @Test
  void wheelDiameterIsThreeInches() {
    // MAXSwerve uses 3 inch wheels. A different number here throws off odometry and autos.
    assertEquals(0.0762, ModuleConstants.kWheelDiameterMeters, 0.002);
  }

  // ---------------- Motor safety ----------------

  @Test
  void currentLimitsAreSafe() {
    // NEO Vortex drive motors: keep at or below 80 A. NEO 550 turning motors overheat quickly
    // above about 40 A.
    assertTrue(
        ModuleConstants.kDrivingMotorCurrentLimit > 0
            && ModuleConstants.kDrivingMotorCurrentLimit <= 80,
        "Drive current limit should be 1-80 A, was " + ModuleConstants.kDrivingMotorCurrentLimit);
    assertTrue(
        ModuleConstants.kTurningMotorCurrentLimit > 0
            && ModuleConstants.kTurningMotorCurrentLimit <= 40,
        "Turning (NEO 550) current limit should be 1-40 A, was "
            + ModuleConstants.kTurningMotorCurrentLimit);
  }

  // ---------------- Driver controls ----------------

  @Test
  void driverControlSettingsAreInRange() {
    assertTrue(
        OperatorConstants.kDriverControllerPort >= 0 && OperatorConstants.kDriverControllerPort <= 5,
        "Driver Station controller ports are 0-5");
    assertTrue(
        OperatorConstants.kDriveDeadband >= 0 && OperatorConstants.kDriveDeadband < 0.3,
        "Deadband should be 0 to 0.3 (bigger makes the sticks feel dead)");
    assertTrue(
        OperatorConstants.kTeleopSpeedScale > 0 && OperatorConstants.kTeleopSpeedScale <= 1,
        "kTeleopSpeedScale is a fraction of max speed (0 to 1)");
    assertTrue(
        OperatorConstants.kTeleopRotationScale > 0 && OperatorConstants.kTeleopRotationScale <= 1,
        "kTeleopRotationScale is a fraction of max rotation speed (0 to 1)");
    assertTrue(OperatorConstants.kTranslationSlewRate > 0, "Slew rates must be positive");
    assertTrue(OperatorConstants.kRotationSlewRate > 0, "Slew rates must be positive");
  }

  // ---------------- Autonomous ----------------

  @Test
  void pathFollowingGainsArePositive() {
    assertTrue(AutoConstants.kTranslationP > 0, "kTranslationP must be positive");
    assertTrue(AutoConstants.kRotationP > 0, "kRotationP must be positive");
  }
}
