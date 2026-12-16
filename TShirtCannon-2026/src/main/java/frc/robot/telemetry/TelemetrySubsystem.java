package frc.robot.telemetry;

/**
 * Anything that wants to publish telemetry implements this and registers with the
 * {@link TelemetryManager}.
 *
 * <p>Copied from Carterprograms/FRC-5462-Robot-Telemetry (branch 12/12/2026-V1).
 */
public interface TelemetrySubsystem {

    /**
     * Returns the name of this subsystem. Used as the first segment of its log paths.
     */
    String getTelemetryName();

    /**
     * Publishes this subsystem's telemetry measurements.
     */
    void publishTelemetry(TelemetryManager telemetry);
}
