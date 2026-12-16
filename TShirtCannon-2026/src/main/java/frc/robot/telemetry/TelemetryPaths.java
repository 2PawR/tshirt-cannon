package frc.robot.telemetry;

/**
 * Builds log paths in the form /Subsystem/Component/Measurement.
 *
 * <p>Copied from Carterprograms/FRC-5462-Robot-Telemetry (branch 12/12/2026-V1).
 */
public final class TelemetryPaths {

    private TelemetryPaths() {
        // Utility class
    }

    public static String of(
        String subsystem,
        String component,
        String measurement
    ) {
        validate(subsystem);
        validate(component);
        validate(measurement);

        return "/" + subsystem + "/" + component + "/" + measurement;
    }

    private static void validate(String segment) {
        if (segment == null || segment.isBlank()) {
            throw new IllegalArgumentException(
                "Telemetry path segments cannot be null or blank."
            );
        }

        if (segment.contains("/")) {
            throw new IllegalArgumentException(
                "Telemetry path segments cannot contain '/'."
            );
        }
    }
}
