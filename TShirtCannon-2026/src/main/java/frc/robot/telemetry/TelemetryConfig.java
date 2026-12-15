package frc.robot.telemetry;

/**
 * Settings for {@link TelemetryManager}.
 *
 * <p>Copied from Carterprograms/FRC-5462-Robot-Telemetry (branch 12/12/2026-V1).
 */
public class TelemetryConfig {

    // Default logging frequency
    private double frequencyHz = 50.0;

    // Global logging controls
    private boolean loggingEnabled = true;
    private boolean logWhenDisabled = true;

    public double getFrequencyHz() {
        return frequencyHz;
    }

    public void setFrequency(double frequencyHz) {
        if (frequencyHz <= 0) {
            throw new IllegalArgumentException(
                "Frequency must be greater than zero."
            );
        }

        this.frequencyHz = frequencyHz;
    }

    public boolean isLoggingEnabled() {
        return loggingEnabled;
    }

    public void setLoggingEnabled(boolean enabled) {
        this.loggingEnabled = enabled;
    }

    public boolean isLogWhenDisabled() {
        return logWhenDisabled;
    }

    public void setLogWhenDisabled(boolean enabled) {
        this.logWhenDisabled = enabled;
    }
}
