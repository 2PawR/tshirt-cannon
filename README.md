# tshirt-cannon

Robot code for a drivable pneumatic t-shirt cannon. It's built on WPILib's 2026 command-based Java template and runs on a roboRIO. The robot drives with a tank-style differential drivetrain and fires by opening a solenoid from an Xbox controller.

## Hardware

| Component | Device | ID / Channel | Notes |
|---|---|---|---|
| Left front drive motor | REV SPARK MAX (brushed) | CAN 37 | Left side leader, **inverted** |
| Left rear drive motor | REV SPARK MAX (brushed) | CAN 5 | Follows CAN 37 |
| Right front drive motor | REV SPARK MAX (brushed) | CAN 53 | Right side leader |
| Right rear drive motor | REV SPARK MAX (brushed) | CAN 11 | Follows CAN 53 |
| Barrel 1 firing valve | Solenoid on CTRE PCM | Channel 0 | Opens while B is held |
| Barrel 2 firing valve | Solenoid on CTRE PCM | Channel 1 | Opens while Y is held |
| Barrel 3 firing valve | Solenoid on CTRE PCM | Channel 2 | Opens while X is held |
| Driver controller | Xbox controller | USB port 0 | |

If any of your CAN IDs or the solenoid channel are different, update them in `src/main/java/frc/robot/Constants.java`.

The follower and inversion settings are saved to each SPARK MAX's flash memory (`PersistMode.kPersistParameters`) when the robot code starts up.

## Controls

| Input | Action |
|---|---|
| Left stick, up/down | Drive forward / backward |
| Right stick, left/right | Turn |
| **B button** (button 2) | **Fire barrel 1.** The valve stays open while B is held. |
| **Y button** (button 4) | **Fire barrel 2.** The valve stays open while Y is held. |
| **X button** (button 3) | **Fire barrel 3.** The valve stays open while X is held. |

More than one barrel can fire at the same time.

Driving uses WPILib's `DifferentialDrive.arcadeDrive`, which squares the joystick inputs by default. That makes small stick movements gentler.

> ⚠️ **Safety:** The cannon fires whenever the robot is enabled and A is pressed. Point it somewhere safe before you enable, keep people out of the line of fire, and treat the cannon as live any time the tank is pressurized, even when the robot is disabled. Dump the air pressure before you work on the pneumatics.

## Requirements

- [WPILib 2026](https://docs.wpilib.org/en/stable/docs/zero-to-robot/step-2/wpilib-setup.html), which includes VS Code, the JDK 17 toolchain, and the GradleRIO plugin (2026.1.1)
- REVLib 2026.0.5 (already included in `vendordeps/REVLib.json`)
- FRC Driver Station and an imaged roboRIO
- Your team number set in `.wpilib/wpilib_preferences.json`. Deploying will fail if it can't find a team number.

## Build and deploy

From the project folder:

```bash
# Build and run tests
./gradlew build          # Windows: gradlew.bat build

# Deploy to the roboRIO (connect over USB, Ethernet, or the robot radio first)
./gradlew deploy
```

In WPILib VS Code, you can also use **WPILib: Build Robot Code** and **WPILib: Deploy Robot Code** from the command palette.

Simulation isn't set up yet. To try it, set `includeDesktopSupport = true` in `build.gradle`, then run `./gradlew simulateJava`.

## Project layout

```
tshirt-cannon/
├── build.gradle                  # GradleRIO build and deploy config (Java 17)
├── settings.gradle
├── gradlew / gradlew.bat         # Gradle wrapper (Gradle 8.11)
├── vendordeps/
│   ├── REVLib.json               # SPARK MAX library
│   └── WPILibNewCommands.json    # Command-based framework
└── src/main/
    ├── deploy/                   # Copied to /home/lvuser/deploy on the roboRIO
    └── java/frc/robot/
        ├── Main.java             # Entry point. Don't edit.
        ├── Robot.java            # TimedRobot; runs the CommandScheduler
        ├── RobotContainer.java   # Subsystems, controller, and button bindings
        ├── Constants.java        # Controller port, CAN IDs, solenoid channel, log rate
        ├── commands/
        │   └── Autos.java        # Do-nothing autonomous
        ├── subsystems/
        │   ├── Drivetrain.java   # Four brushed SPARK MAX motors, arcade drive
        │   └── Cannon.java       # Firing valve and compressor status
        └── telemetry/            # Logging framework from FRC-5462-Robot-Telemetry
```

## How it works

- **Drivetrain** runs `arcadeDriveCommand` as its default command. Every 20 ms it sends the left stick Y and right stick X to `arcadeDrive` on the two leader motors. The rear motors follow their leaders.
- **Cannon** has one `fireCommand(barrel)` per barrel, bound to B, Y and X. Each command opens its valve when it starts and closes it when it ends (button released, or the robot disabled). The fire commands don't require the Cannon subsystem, so barrels can fire together.
- **Autonomous** does nothing.

## Telemetry

The `telemetry` package comes from [Carterprograms/FRC-5462-Robot-Telemetry](https://github.com/Carterprograms/FRC-5462-Robot-Telemetry) (branch `12/12/2026-V1`). Two fixes were made in this copy: the rate limit allows for loop timing jitter, and the robot mode is reported correctly while disabled.

Logs are WPILib DataLog (`.wpilog`) files. They go to a USB stick on the roboRIO if one is plugged in, otherwise to `/home/lvuser/logs`. Open them in AdvantageScope.

| Path | What it is |
|---|---|
| `/Robot/BatteryVoltage`, `/Robot/BrownedOut` | Battery health. Look here first if the robot cuts out. |
| `/Robot/Enabled`, `/Robot/Mode` | Robot state |
| `/Drivetrain/<Motor>/AppliedOutput`, `OutputCurrent`, `BusVoltage` | Each SPARK MAX (LeftFront, LeftRear, RightFront, RightRear) |
| `/Cannon/Barrel<N>/ValveOpen`, `ShotCount` | Valve state and shots since boot for barrels 1–3 |
| `/Cannon/Compressor/Running`, `PressureSwitchFull`, `Current` | Compressor status from the PCM |
| `/Events/Cannon` | One `FIRE` and one `CLOSE` entry per shot, with the barrel and how long the valve was open |

Joystick inputs and Driver Station state are also logged (`DriverStation.startDataLog`).

To log something new, have the subsystem implement `TelemetrySubsystem` and register it in `RobotContainer.registerTelemetry`.

## Known issues and TODO

- **Consider a timed shot.** Each valve stays open as long as its button is held. A command that pulses the solenoid for a fixed time would make each shot more consistent and save air. The `CLOSE` events in the log show how long drivers actually hold the buttons, which helps pick the pulse length.
- **Not tested on hardware yet.** This branch has only been compile-checked. Before using it at an event, deploy it with the tank empty and check that the drive directions, that B/Y/X fire the right barrels, and the logs all look right.
- **Shared library.** The telemetry package is copied into this repo for now. If more robots use it, move it to a shared library so fixes only have to be made once.

## License

This project is based on the WPILib project template. WPILib is distributed under the BSD license in [`WPILib-License.md`](WPILib-License.md).
