// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import edu.wpi.first.wpilibj.DataLogManager;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.RobotController;
import edu.wpi.first.wpilibj.TimedRobot;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import frc.robot.Constants.TelemetryConstants;
import frc.robot.telemetry.TelemetryConfig;
import frc.robot.telemetry.TelemetryManager;

/**
 * The methods in this class are called automatically corresponding to each mode, as described in
 * the TimedRobot documentation. If you change the name of this class or the package after creating
 * this project, you must also update the Main.java file in the project.
 */
public class Robot extends TimedRobot {
  private Command m_autonomousCommand;

  private final RobotContainer m_robotContainer;
  private final TelemetryManager m_telemetry;

  /** Runs once when the robot code starts. */
  public Robot() {
    // Start logging first so everything after this is captured. Logs go to a USB stick on the
    // roboRIO if one is plugged in, otherwise to /home/lvuser/logs.
    DataLogManager.start();
    // Also record joystick inputs and Driver Station state (enabled, mode, match info).
    DriverStation.startDataLog(DataLogManager.getLog());

    m_robotContainer = new RobotContainer();

    TelemetryConfig telemetryConfig = new TelemetryConfig();
    telemetryConfig.setFrequency(TelemetryConstants.kFrequencyHz);
    m_telemetry = new TelemetryManager(telemetryConfig);
    m_robotContainer.registerTelemetry(m_telemetry);
  }

  /** Runs every 20 ms in every mode, after the mode-specific periodic method. */
  @Override
  public void robotPeriodic() {
    // Runs the scheduler: polls buttons, runs commands, and calls subsystem periodic() methods.
    CommandScheduler.getInstance().run();

    m_telemetry.logDouble("/Robot/BatteryVoltage", RobotController.getBatteryVoltage());
    m_telemetry.logBoolean("/Robot/Enabled", DriverStation.isEnabled());
    m_telemetry.logBoolean("/Robot/BrownedOut", RobotController.isBrownedOut());
    m_telemetry.logString("/Robot/Mode", currentMode());

    m_telemetry.publishAll();
  }

  // Check disabled first: isTeleop() is also true while the robot is disabled.
  private static String currentMode() {
    if (DriverStation.isDisabled()) {
      return "Disabled";
    }
    if (DriverStation.isAutonomous()) {
      return "Autonomous";
    }
    if (DriverStation.isTest()) {
      return "Test";
    }
    return "TeleOp";
  }

  @Override
  public void disabledInit() {}

  @Override
  public void disabledPeriodic() {}

  @Override
  public void autonomousInit() {
    m_autonomousCommand = m_robotContainer.getAutonomousCommand();

    if (m_autonomousCommand != null) {
      CommandScheduler.getInstance().schedule(m_autonomousCommand);
    }
  }

  @Override
  public void autonomousPeriodic() {}

  @Override
  public void teleopInit() {
    if (m_autonomousCommand != null) {
      m_autonomousCommand.cancel();
    }
  }

  @Override
  public void teleopPeriodic() {}

  @Override
  public void testInit() {
    // Cancels all running commands at the start of test mode.
    CommandScheduler.getInstance().cancelAll();
  }

  @Override
  public void testPeriodic() {}

  @Override
  public void simulationInit() {}

  @Override
  public void simulationPeriodic() {}
}
