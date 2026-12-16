// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import frc.robot.Constants.OperatorConstants;
import frc.robot.commands.Autos;
import frc.robot.subsystems.Cannon;
import frc.robot.subsystems.Drivetrain;
import frc.robot.telemetry.TelemetryManager;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;

/** Subsystems, the driver controller, and button bindings. */
public class RobotContainer {
  private final Drivetrain m_drivetrain = new Drivetrain();
  private final Cannon m_cannon = new Cannon();

  // The only controller object on port 0
  private final CommandXboxController m_driverController =
      new CommandXboxController(OperatorConstants.kDriverControllerPort);

  public RobotContainer() {
    configureBindings();
  }

  private void configureBindings() {
    // Left stick Y drives forward/back, right stick X turns (same as before).
    m_drivetrain.setDefaultCommand(
        m_drivetrain.arcadeDriveCommand(
            () -> -m_driverController.getLeftY(), () -> -m_driverController.getRightX()));

    // Fire: each barrel's valve stays open while its button is held.
    m_driverController.b().whileTrue(m_cannon.fireCommand(1)); // PCM channel 0
    m_driverController.y().whileTrue(m_cannon.fireCommand(2)); // PCM channel 1
    m_driverController.x().whileTrue(m_cannon.fireCommand(3)); // PCM channel 2
  }

  /** Registers every subsystem that publishes telemetry. */
  public void registerTelemetry(TelemetryManager telemetry) {
    telemetry.registerSubsystem(m_drivetrain);
    telemetry.registerSubsystem(m_cannon);
    m_cannon.setTelemetry(telemetry);
  }

  public Command getAutonomousCommand() {
    return Autos.doNothing();
  }
}
