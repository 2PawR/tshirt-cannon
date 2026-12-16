package frc.robot.subsystems;

import static frc.robot.Constants.CannonConstants.*;

import edu.wpi.first.wpilibj.Compressor;
import edu.wpi.first.wpilibj.PneumaticsModuleType;
import edu.wpi.first.wpilibj.Solenoid;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.telemetry.TelemetryManager;
import frc.robot.telemetry.TelemetryPaths;
import frc.robot.telemetry.TelemetrySubsystem;

/**
 * Pneumatic t-shirt cannon: three barrels, each with its own firing valve on a CTRE PCM.
 *
 * <p>The compressor object is only used to read status for telemetry. The PCM keeps running its
 * compressor in closed-loop mode on the pressure switch, same as before.
 */
public class Cannon extends SubsystemBase implements TelemetrySubsystem {
  private final Solenoid[] m_barrelValves = new Solenoid[kBarrelSolenoidChannels.length];
  private final int[] m_shotCounts = new int[kBarrelSolenoidChannels.length];
  private final double[] m_valveOpenedAt = new double[kBarrelSolenoidChannels.length];

  private final Compressor m_compressor = new Compressor(PneumaticsModuleType.CTREPCM);

  private TelemetryManager m_telemetry;

  public Cannon() {
    for (int i = 0; i < m_barrelValves.length; i++) {
      m_barrelValves[i] = new Solenoid(PneumaticsModuleType.CTREPCM, kBarrelSolenoidChannels[i]);
    }
  }

  /** Number of barrels on the cannon. */
  public int getBarrelCount() {
    return m_barrelValves.length;
  }

  /**
   * Lets the cannon log shot events the moment they happen. Without this, firing still works;
   * only the events are skipped.
   */
  public void setTelemetry(TelemetryManager telemetry) {
    m_telemetry = telemetry;
  }

  /**
   * Opens one barrel's valve while the command runs and closes it when the command ends. Bind it
   * with whileTrue so the valve stays open while the button is held. The valve also closes if
   * the robot is disabled, because disabling cancels the command.
   *
   * <p>These commands deliberately don't require the Cannon subsystem, so more than one barrel
   * can fire at the same time (same as the old periodic() code).
   *
   * @param barrel barrel number, starting at 1
   */
  public Command fireCommand(int barrel) {
    int index = barrel - 1;
    if (index < 0 || index >= m_barrelValves.length) {
      throw new IllegalArgumentException(
          "Barrel must be 1 to " + m_barrelValves.length + ", got " + barrel);
    }
    return Commands.startEnd(() -> openValve(index), () -> closeValve(index))
        .withName("FireBarrel" + barrel);
  }

  private void openValve(int index) {
    m_barrelValves[index].set(true);
    m_shotCounts[index]++;
    m_valveOpenedAt[index] = Timer.getFPGATimestamp();
    logEvent(String.format("FIRE barrel=%d shot=%d", index + 1, m_shotCounts[index]));
  }

  private void closeValve(int index) {
    m_barrelValves[index].set(false);
    double openSeconds = Timer.getFPGATimestamp() - m_valveOpenedAt[index];
    logEvent(
        String.format(
            "CLOSE barrel=%d shot=%d open_s=%.3f", index + 1, m_shotCounts[index], openSeconds));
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
    for (int i = 0; i < m_barrelValves.length; i++) {
      String barrel = "Barrel" + (i + 1);
      telemetry.logBoolean(TelemetryPaths.of(subsystem, barrel, "ValveOpen"), m_barrelValves[i].get());
      telemetry.logInteger(TelemetryPaths.of(subsystem, barrel, "ShotCount"), m_shotCounts[i]);
    }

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
