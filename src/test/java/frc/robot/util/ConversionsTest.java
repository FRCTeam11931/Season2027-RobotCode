package frc.robot.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * EXAMPLE UNIT TEST — copy this pattern when you write your own tests.
 *
 * <p>Each test method:
 *
 * <ol>
 *   <li>has the {@code @Test} annotation,
 *   <li>has a name that says what it checks,
 *   <li>calls your code with known inputs,
 *   <li>uses {@code assertEquals} / {@code assertThrows} / {@code assertTrue} to check the answer.
 * </ol>
 *
 * <p>Run all tests with {@code ./gradlew test} (or WPILib menu -> "Test Robot Code").
 */
class ConversionsTest {
  /** Allowed rounding error when comparing decimal numbers. */
  private static final double DELTA = 1e-9;

  private static final double WHEEL_DIAMETER_METERS = 0.1016; // 4 inch wheel
  private static final double GEAR_RATIO = 6.75;

  @Test
  void oneWheelRotationTravelsOneCircumference() {
    double meters = Conversions.motorRotationsToMeters(GEAR_RATIO, WHEEL_DIAMETER_METERS, GEAR_RATIO);
    assertEquals(Math.PI * WHEEL_DIAMETER_METERS, meters, DELTA);
  }

  @Test
  void zeroRotationsIsZeroMeters() {
    assertEquals(0.0, Conversions.motorRotationsToMeters(0, WHEEL_DIAMETER_METERS, GEAR_RATIO), DELTA);
  }

  @Test
  void backwardRotationGivesNegativeDistance() {
    double meters = Conversions.motorRotationsToMeters(-GEAR_RATIO, WHEEL_DIAMETER_METERS, GEAR_RATIO);
    assertEquals(-Math.PI * WHEEL_DIAMETER_METERS, meters, DELTA);
  }

  @Test
  void convertingThereAndBackGivesTheSameNumber() {
    double startRotations = 42.5;
    double meters = Conversions.motorRotationsToMeters(startRotations, WHEEL_DIAMETER_METERS, GEAR_RATIO);
    double rotations = Conversions.metersToMotorRotations(meters, WHEEL_DIAMETER_METERS, GEAR_RATIO);
    assertEquals(startRotations, rotations, DELTA);
  }

  @Test
  void badGearRatioIsRejected() {
    assertThrows(
        IllegalArgumentException.class,
        () -> Conversions.motorRotationsToMeters(10, WHEEL_DIAMETER_METERS, 0));
  }

  @Test
  void badWheelDiameterIsRejected() {
    assertThrows(
        IllegalArgumentException.class,
        () -> Conversions.metersToMotorRotations(1.0, -0.1, GEAR_RATIO));
  }
}
