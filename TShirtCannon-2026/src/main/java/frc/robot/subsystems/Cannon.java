package frc.robot.subsystems;

import static frc.robot.Constants.CannonConstants.*;

import edu.wpi.first.wpilibj.Compressor;
import edu.wpi.first.wpilibj.PneumaticsModuleType;
import edu.wpi.first.wpilibj.Solenoid;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.telemetry.TelemetryManager;
import frc.robot.telemetry.TelemetryPaths;
import frc.robot.telemetry.TelemetrySubsystem;

/**
 * Pneumatic t-shirt cannon: one firing valve on a CTRE PCM.
 *
 * <p>The compressor object is only used to read status for telemetry. The PCM keeps running its
 * compressor in closed-loop mode on the pressure switch, same as before.
 */
public class Cannon extends SubsystemBase implements TelemetrySubsystem {
  private final Solenoid m_fireValve =
      new Solenoid(PneumaticsModuleType.CTREPCM, kFireSolenoidChannel);
  private final Compressor m_compressor = new Compressor(PneumaticsModuleType.CTREPCM);

  private TelemetryManager m_telemetry;
  private int m_shotCount = 0;
  private double m_valveOpenedAt = 0.0;

  /**
   * Lets the cannon log shot events the moment they happen. Without this, firing still works;
   * only the events are skipped.
   */
  public void setTelemetry(TelemetryManager telemetry) {
    m_telemetry = telemetry;
  }

  /**
   * Opens the firing valve while the command runs and closes it when the command ends. Bound to
   * the A button with whileTrue, so this matches the old "open while A is held" behavior. The
   * valve also closes if the robot is disabled, because disabling cancels the command.
   */
  public Command fireCommand() {
    return startEnd(this::openValve, this::closeValve).withName("Fire");
  }

  private void openValve() {
    m_fireValve.set(true);
    m_shotCount++;
    m_valveOpenedAt = Timer.getFPGATimestamp();
    logEvent("FIRE shot=" + m_shotCount);
  }

  private void closeValve() {
    m_fireValve.set(false);
    double openSeconds = Timer.getFPGATimestamp() - m_valveOpenedAt;
    logEvent(String.format("CLOSE shot=%d open_s=%.3f", m_shotCount, openSeconds));
  }

  private void logEvent(String event) {
    if (m_telemetry != null) {
      m_telemetry.logEvent(getTelemetryName(), event);
    }
  }

  @Override
  public String getTelemetryName() {
    return "Cannon";
  }

  @Override
  public void publishTelemetry(TelemetryManager telemetry) {
    String subsystem = getTelemetryName();
    telemetry.logBoolean(TelemetryPaths.of(subsystem, "FireValve", "Open"), m_fireValve.get());
    telemetry.logInteger(TelemetryPaths.of(subsystem, "FireValve", "ShotCount"), m_shotCount);

    telemetry.logBoolean(
        TelemetryPaths.of(subsystem, "Compressor", "Running"), m_compressor.isEnabled());
    // True when the pressure switch reports the tank is full.
    telemetry.logBoolean(
        TelemetryPaths.of(subsystem, "Compressor", "PressureSwitchFull"),
        m_compressor.getPressureSwitchValue());
    telemetry.logDouble(
        TelemetryPaths.of(subsystem, "Compressor", "Current"), m_compressor.getCurrent());
  }
}
