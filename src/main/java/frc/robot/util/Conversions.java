package frc.robot.util;

/**
 * Helper math for converting between motor rotations and distance traveled by a wheel.
 *
 * <p>This is also the EXAMPLE used for unit testing — see {@code ConversionsTest} in src/test/java.
 */
public final class Conversions {
  private Conversions() {}

  /**
   * Converts motor rotations into meters traveled by a wheel.
   *
   * @param motorRotations how many times the motor shaft turned
   * @param wheelDiameterMeters wheel diameter in meters
   * @param gearRatio motor rotations per one wheel rotation (e.g. 6.75 for a 6.75:1 gearbox)
   * @return distance the wheel traveled, in meters
   */
  public static double motorRotationsToMeters(
      double motorRotations, double wheelDiameterMeters, double gearRatio) {
    checkInputs(wheelDiameterMeters, gearRatio);
    double wheelRotations = motorRotations / gearRatio;
    return wheelRotations * Math.PI * wheelDiameterMeters;
  }

  /**
   * Converts meters traveled by a wheel into motor rotations (the reverse of {@link
   * #motorRotationsToMeters}).
   */
  public static double metersToMotorRotations(
      double meters, double wheelDiameterMeters, double gearRatio) {
    checkInputs(wheelDiameterMeters, gearRatio);
    double wheelRotations = meters / (Math.PI * wheelDiameterMeters);
    return wheelRotations * gearRatio;
  }

  private static void checkInputs(double wheelDiameterMeters, double gearRatio) {
    if (wheelDiameterMeters <= 0) {
      throw new IllegalArgumentException("Wheel diameter must be greater than 0");
    }
    if (gearRatio <= 0) {
      throw new IllegalArgumentException("Gear ratio must be greater than 0");
    }
  }
}
