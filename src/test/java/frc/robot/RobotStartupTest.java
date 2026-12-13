package frc.robot;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.pathplanner.lib.auto.NamedCommands;
import edu.wpi.first.hal.HAL;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.simulation.DriverStationSim;
import edu.wpi.first.wpilibj.simulation.SimHooks;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import java.util.concurrent.TimeUnit;

/**
 * SMOKE TEST: starts the whole robot in simulation and runs it through every mode.
 *
 * <p>This catches the most common way robot code gets broken: code that compiles but CRASHES when
 * the robot turns on (for example a subsystem that is null, a command that is set up wrong in
 * RobotContainer, or two devices on the same port).
 *
 * <p>If this test fails on your pull request, scroll up in the build log to find the stack trace —
 * the first line that starts with "frc.robot" is usually where the problem is.
 *
 * <p>Students: you normally do NOT need to change this file.
 */
class RobotStartupTest {
  /** How many 20 ms robot loops to run in each mode (150 loops = 3 seconds of robot time). */
  private static final int LOOPS_PER_MODE = 150;

  private static final double LOOP_PERIOD_SECONDS = 0.02;

  @BeforeEach
  void setUp() {
    assertTrue(HAL.initialize(500, 0), "WPILib HAL (simulation) failed to start");
    SimHooks.pauseTiming(); // we step time ourselves so the test runs fast
    DriverStationSim.setDsAttached(true);
  }

  @AfterEach
  void tearDown() {
    CommandScheduler.getInstance().cancelAll();
    CommandScheduler.getInstance().unregisterAllSubsystems();
    DriverStationSim.resetData();
    SimHooks.resumeTiming();
  }

  @Test
  // Fail instead of hanging forever (e.g. a student's infinite while-loop).
  @Timeout(value = 60, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
  @SuppressWarnings("deprecation") // robotInit() is still called in case our Robot uses it
  void robotStartsAndRunsInEveryMode() throws Exception {
    Robot robot =
        assertDoesNotThrow(
            Robot::new,
            "The robot crashed while starting up (in Robot or RobotContainer constructor).");

    try {
      assertDoesNotThrow(robot::robotInit, "The robot crashed in robotInit().");
      assertDoesNotThrow(robot::simulationInit, "The robot crashed in simulationInit().");

      // Every "named command" an auto uses must be registered in
      // RobotContainer.registerNamedCommands(), or that part of the auto silently does nothing.
      for (String name : PathPlannerFilesTest.namedCommandsUsedByAutos()) {
        assertTrue(
            NamedCommands.hasCommand(name),
            "An auto uses the named command \"" + name + "\", but it is not registered in "
                + "RobotContainer.registerNamedCommands()");
      }

      runMode(robot, "DISABLED", false, false, false, robot::disabledInit, robot::disabledPeriodic);
      runMode(
          robot, "AUTONOMOUS", true, true, false, robot::autonomousInit, robot::autonomousPeriodic);
      runMode(robot, "DISABLED", false, false, false, robot::disabledInit, robot::disabledPeriodic);
      runMode(robot, "TELEOP", true, false, false, robot::teleopInit, robot::teleopPeriodic);
      runMode(robot, "TEST", true, false, true, robot::testInit, robot::testPeriodic);
    } finally {
      robot.close();
    }
  }

  private static void runMode(
      Robot robot,
      String modeName,
      boolean enabled,
      boolean autonomous,
      boolean test,
      Runnable init,
      Runnable periodic) {
    DriverStationSim.setEnabled(enabled);
    DriverStationSim.setAutonomous(autonomous);
    DriverStationSim.setTest(test);
    DriverStationSim.notifyNewData();
    DriverStation.refreshData();

    assertDoesNotThrow(init::run, "The robot crashed when entering " + modeName + " mode.");

    for (int loop = 0; loop < LOOPS_PER_MODE; loop++) {
      final int loopNumber = loop;
      DriverStationSim.notifyNewData();
      DriverStation.refreshData();
      assertDoesNotThrow(
          () -> {
            periodic.run();
            robot.robotPeriodic(); // runs the CommandScheduler
            robot.simulationPeriodic();
          },
          () -> "The robot crashed in " + modeName + " mode on loop " + loopNumber + ".");
      // Async: advances simulated time without waiting for TimedRobot's own loop timer,
      // which never runs here because this test calls the robot methods directly.
      SimHooks.stepTimingAsync(LOOP_PERIOD_SECONDS);
    }
  }
}
