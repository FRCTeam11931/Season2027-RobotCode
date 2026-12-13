package frc.robot;

import com.revrobotics.spark.FeedbackSensor;
import com.revrobotics.spark.config.SparkBaseConfig.IdleMode;
import com.revrobotics.spark.config.SparkFlexConfig;
import com.revrobotics.spark.config.SparkMaxConfig;
import frc.robot.Constants.ModuleConstants;

/** SPARK motor controller configurations for the MAXSwerve modules. */
public final class Configs {
  private Configs() {}

  public static final class MAXSwerveModule {
    public static final SparkFlexConfig drivingConfig = new SparkFlexConfig();
    public static final SparkMaxConfig turningConfig = new SparkMaxConfig();

    static {
      // ---------------- Driving motor (SPARK Flex + NEO Vortex) ----------------
      // Convert motor rotations -> wheel meters, and RPM -> meters per second.
      double drivingFactor =
          ModuleConstants.kWheelCircumferenceMeters / ModuleConstants.kDrivingMotorReduction;
      // Feedforward: volts needed per (m/s). 12V gives roughly free speed.
      double drivingKv = 12.0 / ModuleConstants.kDriveWheelFreeSpeedMps;

      drivingConfig
          .idleMode(IdleMode.kBrake)
          .smartCurrentLimit(ModuleConstants.kDrivingMotorCurrentLimit);
      drivingConfig
          .encoder
          .positionConversionFactor(drivingFactor) // meters
          .velocityConversionFactor(drivingFactor / 60.0); // meters per second
      drivingConfig
          .closedLoop
          .feedbackSensor(FeedbackSensor.kPrimaryEncoder)
          // Velocity closed loop: the SPARK holds the wheel speed we ask for, so autonomous
          // paths are followed accurately. Tune P if wheels lag or oscillate.
          .pid(0.04, 0, 0)
          .outputRange(-1, 1)
          .feedForward
          .kV(drivingKv);

      // ---------------- Turning motor (SPARK MAX + NEO 550) ----------------
      turningConfig
          .idleMode(IdleMode.kBrake)
          .smartCurrentLimit(ModuleConstants.kTurningMotorCurrentLimit);
      turningConfig
          .absoluteEncoder
          // The MAXSwerve output shaft rotates opposite the steering motor, so invert.
          .inverted(true)
          .positionConversionFactor(2 * Math.PI) // radians
          .velocityConversionFactor((2 * Math.PI) / 60.0); // radians per second
      turningConfig
          .closedLoop
          .feedbackSensor(FeedbackSensor.kAbsoluteEncoder)
          .pid(1, 0, 0) // Tune if wheels overshoot (lower P / add D) or are sluggish (raise P)
          .outputRange(-1, 1)
          // Let the controller go "through" 0 rad to reach the setpoint the short way.
          .positionWrappingEnabled(true)
          .positionWrappingInputRange(0, 2 * Math.PI);
    }
  }
}
