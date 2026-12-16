// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

/**
 * Robot-wide constants. Hardware IDs live here so they can be changed in one place.
 *
 * <p>It is advised to statically import this class (or one of its inner classes) wherever the
 * constants are needed, to reduce verbosity.
 */
public final class Constants {
  private Constants() {}

  public static final class OperatorConstants {
    public static final int kDriverControllerPort = 0;
  }

  public static final class DriveConstants {
    // REV SPARK MAX CAN IDs (brushed motors)
    public static final int kLeftFrontId = 37; // left leader, inverted
    public static final int kLeftRearId = 5; // follows left front
    public static final int kRightFrontId = 53; // right leader
    public static final int kRightRearId = 11; // follows right front
  }

  public static final class CannonConstants {
    // Firing valves on the CTRE PCM, one per barrel. Index 0 is barrel 1.
    public static final int[] kBarrelSolenoidChannels = {0, 1, 2};
  }

  public static final class TelemetryConstants {
    // Samples per second for periodic measurements. Events (like shots) are always logged.
    public static final double kFrequencyHz = 50.0;
  }
}
