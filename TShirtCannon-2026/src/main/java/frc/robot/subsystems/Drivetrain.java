package frc.robot.subsystems;

import static frc.robot.Constants.DriveConstants.*;

import java.util.function.DoubleSupplier;

import com.revrobotics.PersistMode;
import com.revrobotics.ResetMode;
import com.revrobotics.spark.SparkLowLevel.MotorType;
import com.revrobotics.spark.SparkMax;
import com.revrobotics.spark.config.SparkMaxConfig;

import edu.wpi.first.util.sendable.SendableRegistry;
import edu.wpi.first.wpilibj.drive.DifferentialDrive;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.telemetry.TelemetryManager;
import frc.robot.telemetry.TelemetryPaths;
import frc.robot.telemetry.TelemetrySubsystem;

/** Tank-style differential drivetrain: four brushed motors on SPARK MAX controllers. */
public class Drivetrain extends SubsystemBase implements TelemetrySubsystem {
  private final SparkMax m_leftFront = new SparkMax(kLeftFrontId, MotorType.kBrushed);
  private final SparkMax m_leftRear = new SparkMax(kLeftRearId, MotorType.kBrushed);
  private final SparkMax m_rightFront = new SparkMax(kRightFrontId, MotorType.kBrushed);
  private final SparkMax m_rightRear = new SparkMax(kRightRearId, MotorType.kBrushed);

  private final DifferentialDrive m_robotDrive = new DifferentialDrive(m_leftFront, m_rightFront);

  public Drivetrain() {
    SparkMaxConfig leftFrontConfig = new SparkMaxConfig();
    leftFrontConfig.inverted(true);

    SparkMaxConfig leftRearConfig = new SparkMaxConfig();
    leftRearConfig.follow(kLeftFrontId);

    SparkMaxConfig rightRearConfig = new SparkMaxConfig();
    rightRearConfig.follow(kRightFrontId);

    m_leftFront.configure(
        leftFrontConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
    m_leftRear.configure(
        leftRearConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);
    m_rightRear.configure(
        rightRearConfig, ResetMode.kResetSafeParameters, PersistMode.kPersistParameters);

    SendableRegistry.addChild(m_robotDrive, m_leftFront);
    SendableRegistry.addChild(m_robotDrive, m_rightFront);
  }

  /**
   * Drives with arcade controls for as long as the command runs. Used as the default command.
   *
   * @param forward forward/backward, -1 to 1 (positive is forward)
   * @param rotation turn, -1 to 1
   */
  public Command arcadeDriveCommand(DoubleSupplier forward, DoubleSupplier rotation) {
    return run(() -> m_robotDrive.arcadeDrive(forward.getAsDouble(), rotation.getAsDouble()))
        .withName("ArcadeDrive");
  }

  @Override
  public String getTelemetryName() {
    return "Drivetrain";
  }

  @Override
  public void publishTelemetry(TelemetryManager telemetry) {
    logMotor(telemetry, "LeftFront", m_leftFront);
    logMotor(telemetry, "LeftRear", m_leftRear);
    logMotor(telemetry, "RightFront", m_rightFront);
    logMotor(telemetry, "RightRear", m_rightRear);
  }

  // These are brushed motors with no encoders, so current is the best health signal we have.
  private void logMotor(TelemetryManager telemetry, String name, SparkMax motor) {
    String subsystem = getTelemetryName();
    telemetry.logDouble(
        TelemetryPaths.of(subsystem, name, "AppliedOutput"), motor.getAppliedOutput());
    telemetry.logDouble(
        TelemetryPaths.of(subsystem, name, "OutputCurrent"), motor.getOutputCurrent());
    telemetry.logDouble(
        TelemetryPaths.of(subsystem, name, "BusVoltage"), motor.getBusVoltage());
  }
}
