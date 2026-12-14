package frc.robot.subsystems;

import com.revrobotics.AbsoluteEncoder;
import com.revrobotics.PersistMode;
import com.revrobotics.RelativeEncoder;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkBase.ControlType;
import com.revrobotics.spark.SparkClosedLoopController;
import com.revrobotics.spark.SparkFlex;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkFlexConfig;
import edu.wpi.first.math.geometry.Rotation2d;
import edu.wpi.first.math.kinematics.SwerveModulePosition;
import edu.wpi.first.math.kinematics.SwerveModuleState;
import frc.robot.Configs;

/** One REV MAXSwerve module: a SPARK Flex drive motor and a SPARK MAX turning motor. */
public class MAXSwerveModule {
  private final SparkFlex m_drivingSpark;
  private final SparkMax m_turningSpark;

  private final RelativeEncoder m_drivingEncoder;
  private final AbsoluteEncoder m_turningEncoder;

  private final SparkClosedLoopController m_drivingClosedLoopController;
  private final SparkClosedLoopController m_turningClosedLoopController;

  private final double m_chassisAngularOffset;
  private SwerveModuleState m_desiredState = new SwerveModuleState(0.0, new Rotation2d());

  /**
   * @param drivingCANId CAN ID of the SPARK Flex driving motor
   * @param turningCANId CAN ID of the SPARK MAX turning motor
   * @param chassisAngularOffset radians added so that 0 points toward the robot's front
   * @param drivingInverted true if this module's drive motor spins backward (see
   *     DriveConstants "Drive motor inversion")
   */
  public MAXSwerveModule(
      int drivingCANId, int turningCANId, double chassisAngularOffset, boolean drivingInverted) {
    m_drivingSpark = new SparkFlex(drivingCANId, MotorType.kBrushless);
    m_turningSpark = new SparkMax(turningCANId, MotorType.kBrushless);

    m_drivingEncoder = m_drivingSpark.getEncoder();
    m_turningEncoder = m_turningSpark.getAbsoluteEncoder();

    m_drivingClosedLoopController = m_drivingSpark.getClosedLoopController();
    m_turningClosedLoopController = m_turningSpark.getClosedLoopController();

    // kResetSafeParameters does NOT erase the absolute encoder zero ("Duty Cycle Offset")
    // that was set with the REV Hardware Client and calibration jig.
    // Start from the shared driving config, then set this module's own inversion.
    SparkFlexConfig drivingConfig = new SparkFlexConfig();
    drivingConfig.apply(Configs.MAXSwerveModule.drivingConfig).inverted(drivingInverted);

    m_drivingSpark.configure(
        drivingConfig,
        ResetMode.kResetSafeParameters,
        PersistMode.kPersistParameters);
    m_turningSpark.configure(
        Configs.MAXSwerveModule.turningConfig,
        ResetMode.kResetSafeParameters,
        PersistMode.kPersistParameters);

    m_chassisAngularOffset = chassisAngularOffset;
    m_desiredState.angle = new Rotation2d(m_turningEncoder.getPosition());
    m_drivingEncoder.setPosition(0);
  }

  /** Current speed and angle of the module, relative to the chassis. */
  public SwerveModuleState getState() {
    return new SwerveModuleState(
        m_drivingEncoder.getVelocity(),
        new Rotation2d(m_turningEncoder.getPosition() - m_chassisAngularOffset));
  }

  /** Current distance driven and angle of the module, relative to the chassis (for odometry). */
  public SwerveModulePosition getPosition() {
    return new SwerveModulePosition(
        m_drivingEncoder.getPosition(),
        new Rotation2d(m_turningEncoder.getPosition() - m_chassisAngularOffset));
  }

  /** Raw absolute encoder angle in degrees (no chassis offset). Useful for checking offsets. */
  public double getRawAngleDegrees() {
    return Math.toDegrees(m_turningEncoder.getPosition());
  }

  /** Commands the module to a speed (m/s) and angle (relative to the chassis). */
  public void setDesiredState(SwerveModuleState desiredState) {
    // Convert the chassis-relative angle into this module's encoder frame.
    SwerveModuleState correctedDesiredState =
        new SwerveModuleState(
            desiredState.speedMetersPerSecond,
            desiredState.angle.plus(Rotation2d.fromRadians(m_chassisAngularOffset)));

    Rotation2d currentAngle = new Rotation2d(m_turningEncoder.getPosition());

    // Never rotate the wheel more than 90 degrees; reverse the drive direction instead.
    correctedDesiredState.optimize(currentAngle);

    // Slow the wheel down while it is still pointing the wrong way. This stops the wheel from
    // being dragged sideways at full power while it turns (a major cause of the skipping noise).
    correctedDesiredState.cosineScale(currentAngle);

    m_drivingClosedLoopController.setSetpoint(
        correctedDesiredState.speedMetersPerSecond, ControlType.kVelocity);
    m_turningClosedLoopController.setSetpoint(
        correctedDesiredState.angle.getRadians(), ControlType.kPosition);

    m_desiredState = desiredState;
  }

  /** The last state this module was asked to reach (chassis-relative). */
  public SwerveModuleState getDesiredState() {
    return m_desiredState;
  }

  /** Zeroes the driving encoder distance. */
  public void resetEncoders() {
    m_drivingEncoder.setPosition(0);
  }
}
