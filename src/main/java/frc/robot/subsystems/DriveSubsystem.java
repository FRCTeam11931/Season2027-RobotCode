package frc.robot.subsystems;

import com.pathplanner.lib.auto.AutoBuilder;
import com.pathplanner.lib.config.PIDConstants;
import com.pathplanner.lib.config.RobotConfig;
import com.pathplanner.lib.controllers.PPHolonomicDriveController;
import edu.wpi.first.math.Matrix;
import edu.wpi.first.math.estimator.SwerveDrivePoseEstimator;
import edu.wpi.first.math.geometry.Pose2d;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.geometry.Twist2d;
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import edu.wpi.first.math.kinematics.SwerveDriveKinematics;
import edu.wpi.first.math.kinematics.SwerveModulePosition;
import edu.wpi.first.math.kinematics.SwerveModuleState;
import edu.wpi.first.math.numbers.N1;
import edu.wpi.first.math.numbers.N3;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.DriverStation.Alliance;
import edu.wpi.first.wpilibj.smartdashboard.Field2d;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants.AutoConstants;
import frc.robot.Constants.DriveConstants;

/** The swerve drivetrain: four MAXSwerve modules, pose estimation, and PathPlanner setup. */
public class DriveSubsystem extends SubsystemBase {
  // Module order everywhere: FL, FR, BL, BR (matches DriveConstants.kDriveKinematics).
  private final MAXSwerveModule m_frontLeft =
      new MAXSwerveModule(
          DriveConstants.kFrontLeftDrivingCanId,
          DriveConstants.kFrontLeftTurningCanId,
          DriveConstants.kFrontLeftChassisAngularOffset,
          DriveConstants.kFrontLeftDrivingInverted);

  private final MAXSwerveModule m_frontRight =
      new MAXSwerveModule(
          DriveConstants.kFrontRightDrivingCanId,
          DriveConstants.kFrontRightTurningCanId,
          DriveConstants.kFrontRightChassisAngularOffset,
          DriveConstants.kFrontRightDrivingInverted);

  private final MAXSwerveModule m_backLeft =
      new MAXSwerveModule(
          DriveConstants.kBackLeftDrivingCanId,
          DriveConstants.kBackLeftTurningCanId,
          DriveConstants.kBackLeftChassisAngularOffset,
          DriveConstants.kBackLeftDrivingInverted);

  private final MAXSwerveModule m_backRight =
      new MAXSwerveModule(
          DriveConstants.kBackRightDrivingCanId,
          DriveConstants.kBackRightTurningCanId,
          DriveConstants.kBackRightChassisAngularOffset,
          DriveConstants.kBackRightDrivingInverted);

  // ---------------- Heading ----------------
  // TODO(gyro): Until the gyro arrives, heading is estimated by integrating wheel odometry.
  // It works for short autos and testing, but it drifts whenever the wheels slip. When the gyro
  // is installed, replace getGyroHeading() below (see NEXT_STEPS.md) and delete
  // m_wheelHeading / m_lastModulePositions.
  private Rotation2d m_wheelHeading = Rotation2d.kZero;
  private SwerveModulePosition[] m_lastModulePositions;

  // Pose estimator = odometry that can also accept AprilTag (PhotonVision) measurements later.
  private final SwerveDrivePoseEstimator m_poseEstimator;

  private final Field2d m_field = new Field2d();

  public DriveSubsystem() {
    m_lastModulePositions = getModulePositions();
    m_poseEstimator =
        new SwerveDrivePoseEstimator(
            DriveConstants.kDriveKinematics,
            getGyroHeading(),
            m_lastModulePositions,
            Pose2d.kZero);

    SmartDashboard.putData("Field", m_field);
    configurePathPlanner();
  }

  private void configurePathPlanner() {
    try {
      // Reads src/main/deploy/pathplanner/settings.json (PathPlanner app -> Settings -> Robot
      // Config). If that file is missing or broken, autos are disabled and the dashboard's
      // Auto Chooser only offers "None (PathPlanner not configured)".
      RobotConfig config = RobotConfig.fromGUISettings();

      AutoBuilder.configure(
          this::getPose,
          this::resetPose,
          this::getRobotRelativeSpeeds,
          (speeds, feedforwards) -> driveRobotRelative(speeds),
          new PPHolonomicDriveController(
              new PIDConstants(AutoConstants.kTranslationP, 0.0, 0.0),
              new PIDConstants(AutoConstants.kRotationP, 0.0, 0.0)),
          config,
          // PathPlanner paths are drawn on the blue side; flip them when we are red.
          () ->
              DriverStation.getAlliance().map(alliance -> alliance == Alliance.Red).orElse(false),
          this);
    } catch (Exception e) {
      DriverStation.reportWarning(
          "PathPlanner is not configured (open the PathPlanner app and fill in Settings -> "
              + "Robot Config to create deploy/pathplanner/settings.json): "
              + e.getMessage(),
          false);
    }
  }

  @Override
  public void periodic() {
    SwerveModulePosition[] positions = getModulePositions();

    // Wheel-odometry heading (temporary until the gyro is installed).
    Twist2d twist = DriveConstants.kDriveKinematics.toTwist2d(m_lastModulePositions, positions);
    m_wheelHeading = m_wheelHeading.plus(Rotation2d.fromRadians(twist.dtheta));
    m_lastModulePositions = positions;

    m_poseEstimator.update(getGyroHeading(), positions);
    m_field.setRobotPose(getPose());

    // Dashboard values for checking the modules on blocks.
    publishModule("Front Left", m_frontLeft);
    publishModule("Front Right", m_frontRight);
    publishModule("Back Left", m_backLeft);
    publishModule("Back Right", m_backRight);
    SmartDashboard.putNumber("Swerve/Heading (deg)", getHeading().getDegrees());
  }

  private void publishModule(String name, MAXSwerveModule module) {
    SmartDashboard.putNumber("Swerve/" + name + "/Raw Angle (deg)", module.getRawAngleDegrees());
    SmartDashboard.putNumber(
        "Swerve/" + name + "/Angle (deg)", module.getState().angle.getDegrees());
    SmartDashboard.putNumber(
        "Swerve/" + name + "/Speed (mps)", module.getState().speedMetersPerSecond);
  }

  /**
   * The robot's yaw from the gyro, counter-clockwise positive.
   *
   * <p>TODO(gyro): replace the body with your gyro, for example {@code
   * m_gyro.getRotation2d()}. Make sure counter-clockwise is positive.
   */
  private Rotation2d getGyroHeading() {
    return m_wheelHeading;
  }

  // ---------------- Pose ----------------

  /** The robot's estimated position on the field. */
  public Pose2d getPose() {
    return m_poseEstimator.getEstimatedPosition();
  }

  /** Resets the estimated position to the given pose (PathPlanner calls this at auto start). */
  public void resetPose(Pose2d pose) {
    m_poseEstimator.resetPosition(getGyroHeading(), getModulePositions(), pose);
  }

  /** The robot's heading on the field (from the pose estimator). */
  public Rotation2d getHeading() {
    return getPose().getRotation();
  }

  /** Makes the direction the robot is currently facing "forward" for field-relative driving. */
  public void zeroHeading() {
    resetPose(new Pose2d(getPose().getTranslation(), Rotation2d.kZero));
  }

  /**
   * Adds an AprilTag pose measurement (from PhotonVision) to the pose estimate.
   *
   * @param visionPose the robot pose calculated from the camera
   * @param timestampSeconds when the camera image was captured (FPGA time)
   * @param stdDevs how much to trust it: [x meters, y meters, heading radians]; bigger = less
   */
  public void addVisionMeasurement(
      Pose2d visionPose, double timestampSeconds, Matrix<N3, N1> stdDevs) {
    m_poseEstimator.addVisionMeasurement(visionPose, timestampSeconds, stdDevs);
  }

  // ---------------- Driving ----------------

  /**
   * Drives the robot.
   *
   * @param xSpeed forward speed, meters per second (+ = forward)
   * @param ySpeed sideways speed, meters per second (+ = left)
   * @param rot rotation speed, radians per second (+ = counter-clockwise)
   * @param fieldRelative true = speeds are relative to the field, false = relative to the robot
   */
  public void drive(double xSpeed, double ySpeed, double rot, boolean fieldRelative) {
    ChassisSpeeds speeds =
        fieldRelative
            ? ChassisSpeeds.fromFieldRelativeSpeeds(xSpeed, ySpeed, rot, getHeading())
            : new ChassisSpeeds(xSpeed, ySpeed, rot);
    driveRobotRelative(speeds);
  }

  /** Drives with robot-relative speeds. PathPlanner uses this during autonomous. */
  public void driveRobotRelative(ChassisSpeeds speeds) {
    // Compensates for the robot curving when driving and spinning at the same time.
    ChassisSpeeds discretized = ChassisSpeeds.discretize(speeds, 0.02);
    SwerveModuleState[] states = DriveConstants.kDriveKinematics.toSwerveModuleStates(discretized);
    setModuleStates(states);
  }

  /** Sets each module's state, in FL, FR, BL, BR order. */
  public void setModuleStates(SwerveModuleState[] desiredStates) {
    SwerveDriveKinematics.desaturateWheelSpeeds(
        desiredStates, DriveConstants.kMaxSpeedMetersPerSecond);
    m_frontLeft.setDesiredState(desiredStates[0]);
    m_frontRight.setDesiredState(desiredStates[1]);
    m_backLeft.setDesiredState(desiredStates[2]);
    m_backRight.setDesiredState(desiredStates[3]);
  }

  /** Points the wheels in an X so the robot resists being pushed. */
  public void setX() {
    m_frontLeft.setDesiredState(new SwerveModuleState(0, Rotation2d.fromDegrees(45)));
    m_frontRight.setDesiredState(new SwerveModuleState(0, Rotation2d.fromDegrees(-45)));
    m_backLeft.setDesiredState(new SwerveModuleState(0, Rotation2d.fromDegrees(-45)));
    m_backRight.setDesiredState(new SwerveModuleState(0, Rotation2d.fromDegrees(45)));
  }

  /** Current robot-relative speeds measured from the modules. */
  public ChassisSpeeds getRobotRelativeSpeeds() {
    return DriveConstants.kDriveKinematics.toChassisSpeeds(getModuleStates());
  }

  /**
   * The speed and angle each module was last told to reach, in FL, FR, BL, BR order
   * (chassis-relative, after speed limiting). Read-only; used by the unit tests.
   */
  public SwerveModuleState[] getDesiredModuleStates() {
    return new SwerveModuleState[] {
      m_frontLeft.getDesiredState(),
      m_frontRight.getDesiredState(),
      m_backLeft.getDesiredState(),
      m_backRight.getDesiredState()
    };
  }

  private SwerveModuleState[] getModuleStates() {
    return new SwerveModuleState[] {
      m_frontLeft.getState(), m_frontRight.getState(), m_backLeft.getState(), m_backRight.getState()
    };
  }

  private SwerveModulePosition[] getModulePositions() {
    return new SwerveModulePosition[] {
      m_frontLeft.getPosition(),
      m_frontRight.getPosition(),
      m_backLeft.getPosition(),
      m_backRight.getPosition()
    };
  }
}
