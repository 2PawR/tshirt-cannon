// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.PersistMode;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkMaxConfig;

import edu.wpi.first.util.sendable.SendableRegistry;
import edu.wpi.first.wpilibj.PneumaticsModuleType;
import edu.wpi.first.wpilibj.Solenoid;
import edu.wpi.first.wpilibj.XboxController;
import edu.wpi.first.wpilibj.drive.DifferentialDrive;

public class ExampleSubsystem extends SubsystemBase {
    SparkMax m_leftFront = new SparkMax(37, MotorType.kBrushed);
    SparkMax m_rightFront = new SparkMax(53, MotorType.kBrushed);
    SparkMax m_rightRear = new SparkMax(11, MotorType.kBrushed);
    SparkMax m_leftRear = new SparkMax(5, MotorType.kBrushed);


    Solenoid m_solenoid1 = new Solenoid(PneumaticsModuleType.CTREPCM, 0);
    Solenoid m_solenoid2 = new Solenoid(PneumaticsModuleType.CTREPCM, 1);
    Solenoid m_solenoid3 = new Solenoid(PneumaticsModuleType.CTREPCM, 2);

    
    DifferentialDrive m_robotDrive = new DifferentialDrive(m_leftFront, m_rightFront);

    XboxController m_controller = new XboxController(0);
  public ExampleSubsystem(){
    SparkMaxConfig rightRearConfig = new SparkMaxConfig();
    rightRearConfig
    .follow(53);

    SparkMaxConfig leftRearConfig = new SparkMaxConfig();
    leftRearConfig
    .follow(37);

    SparkMaxConfig leftFrontConfig = new SparkMaxConfig();
    leftFrontConfig
    .inverted(true);

    m_leftRear.configure(leftRearConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
    m_rightRear.configure(rightRearConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
    m_leftFront.configure(leftFrontConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);

    SendableRegistry.addChild(m_robotDrive, m_leftFront);
    SendableRegistry.addChild(m_robotDrive, m_rightFront);
  }

  /**
   * Example command factory method.
   *
   * @return a command
   */
  public Command exampleMethodCommand() {
    // Inline construction of command goes here.
    // Subsystem::RunOnce implicitly requires `this` subsystem.
    return runOnce(
        () -> {
          /* one-time action goes here */
        });
  }

  /**
   * An example method querying a boolean state of the subsystem (for example, a digital sensor).
   *
   * @return value of some boolean subsystem state, such as a digital sensor.
   */
  public boolean exampleCondition() {
    // Query some boolean state, such as a digital sensor.
    return false;
  }

  @Override
  public void periodic() {
    // This method will be called once per scheduler run
    m_robotDrive.arcadeDrive(-m_controller.getLeftY(), -m_controller.getRightX());
    m_solenoid1.set(m_controller.getRawButton(2));
    m_solenoid2.set(m_controller.getRawButton(4));
    m_solenoid3.set(m_controller.getRawButton(3));
  }

  @Override
  public void simulationPeriodic() {
    // This method will be called once per scheduler run during simulation
  }
}
