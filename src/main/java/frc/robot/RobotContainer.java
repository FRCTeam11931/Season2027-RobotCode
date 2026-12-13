// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import com.pathplanner.lib.auto.AutoBuilder;
import edu.wpi.first.math.MathUtil;
import edu.wpi.first.math.filter.SlewRateLimiter;
import edu.wpi.first.wpilibj.smartdashboard.SendableChooser;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.Constants.DriveConstants;
import frc.robot.Constants.OperatorConstants;
import frc.robot.subsystems.DriveSubsystem;

/**
 * Declares the robot's subsystems, controller bindings, and autonomous chooser.
 *
 * <p>Controls (Xbox controller, port 0):
 *
 * <ul>
 *   <li>Left stick: drive (forward/back, left/right)
 *   <li>Right stick X: rotate
 *   <li>X button (hold): lock wheels in an X
 *   <li>Start button: reset heading (the way the robot faces becomes "forward")
 *   <li>Back button: toggle field-relative / robot-relative driving
 * </ul>
 */
public class RobotContainer {
  // ---------------- Subsystems ----------------
  private final DriveSubsystem m_robotDrive = new DriveSubsystem();

  // ---------------- Controllers ----------------
  private final CommandXboxController m_driverController =
      new CommandXboxController(OperatorConstants.kDriverControllerPort);

  // Limit how fast the joystick inputs can change so the wheels don't break traction.
  private final SlewRateLimiter m_xLimiter =
      new SlewRateLimiter(OperatorConstants.kTranslationSlewRate);
  private final SlewRateLimiter m_yLimiter =
      new SlewRateLimiter(OperatorConstants.kTranslationSlewRate);
  private final SlewRateLimiter m_rotLimiter =
      new SlewRateLimiter(OperatorConstants.kRotationSlewRate);

  private boolean m_fieldRelative = DriveConstants.kFieldRelativeByDefault;

  private final SendableChooser<Command> m_autoChooser;

  public RobotContainer() {
    // PathPlanner "Named Commands" must be registered BEFORE the auto chooser is built.
    registerNamedCommands();

    configureBindings();

    // Default command: drive with the joysticks whenever nothing else is using the drivetrain.
    m_robotDrive.setDefaultCommand(
        Commands.run(
            () ->
                m_robotDrive.drive(
                    // Xbox sticks: pushing up gives -Y, pushing left gives -X, so negate both.
                    m_xLimiter.calculate(-stick(m_driverController.getLeftY()))
                        * DriveConstants.kMaxSpeedMetersPerSecond
                        * OperatorConstants.kTeleopSpeedScale,
                    m_yLimiter.calculate(-stick(m_driverController.getLeftX()))
                        * DriveConstants.kMaxSpeedMetersPerSecond
                        * OperatorConstants.kTeleopSpeedScale,
                    m_rotLimiter.calculate(-stick(m_driverController.getRightX()))
                        * DriveConstants.kMaxAngularSpeed
                        * OperatorConstants.kTeleopRotationScale,
                    m_fieldRelative),
            m_robotDrive));

    // Autonomous chooser populated from the autos in src/main/deploy/pathplanner/autos.
    if (AutoBuilder.isConfigured()) {
      m_autoChooser = AutoBuilder.buildAutoChooser();
    } else {
      m_autoChooser = new SendableChooser<>();
      m_autoChooser.setDefaultOption("None (PathPlanner not configured)", Commands.none());
    }
    SmartDashboard.putData("Auto Chooser", m_autoChooser);
  }

  /** Applies the deadband and rescales so the output starts smoothly from 0. */
  private static double stick(double value) {
    return MathUtil.applyDeadband(value, OperatorConstants.kDriveDeadband);
  }

  private void configureBindings() {
    // Hold X to lock the wheels in an X pattern (hard to push).
    m_driverController.x().whileTrue(Commands.run(m_robotDrive::setX, m_robotDrive));

    // Start: the direction the robot faces right now becomes "forward".
    m_driverController.start().onTrue(Commands.runOnce(m_robotDrive::zeroHeading));

    // Back: switch between field-relative and robot-relative driving.
    m_driverController
        .back()
        .onTrue(
            Commands.runOnce(
                () -> {
                  m_fieldRelative = !m_fieldRelative;
                  SmartDashboard.putBoolean("Field Relative", m_fieldRelative);
                }));
    SmartDashboard.putBoolean("Field Relative", m_fieldRelative);
  }

  /**
   * Register commands that PathPlanner autos can call by name (the "Named Commands" in the
   * PathPlanner app). Example, once you have an intake subsystem:
   *
   * <pre>
   * NamedCommands.registerCommand("Intake", m_intake.intakeCommand());
   * </pre>
   */
  private void registerNamedCommands() {}

  /** The command to run in autonomous, chosen on the dashboard. */
  public Command getAutonomousCommand() {
    return m_autoChooser.getSelected();
  }
}
