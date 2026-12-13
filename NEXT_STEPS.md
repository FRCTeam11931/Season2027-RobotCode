# RevSwerveTK – Next Steps

## 1. First test (robot on blocks, wheels off the ground)

1. Deploy, enable Teleop, and open SmartDashboard/Shuffleboard/Elastic.
2. **Left stick forward only.** All four wheels should point straight forward and spin the
   same direction.
   - If a wheel points sideways or backward, set that module's offset in
     `Constants.DriveConstants.k...ChassisAngularOffset`. The comments there list REV's
     standard values. The `Swerve/<module>/Raw Angle (deg)` values show what each encoder reads.
3. **Right stick only.** The wheels should form a diamond (each one ~45°), and the robot should
   want to spin counter-clockwise when the stick is pushed left.
4. Check `ModuleConstants.kDrivingMotorPinionTeeth` (12, 13, or 14) matches your MAXSwerve
   pinions. A wrong value makes speeds and auto distances wrong.

## Controls (Xbox, port 0)

| Input | Action |
|---|---|
| Left stick | Drive |
| Right stick X | Rotate |
| X (hold) | Lock wheels in an X |
| Start | Reset heading (robot's current facing = forward) |
| Back | Toggle field-relative / robot-relative |

## 2. PathPlanner autos

Autos stay disabled until `src/main/deploy/pathplanner/settings.json` exists. The Driver
Station shows a warning until then.

1. Open this project folder in the PathPlanner app.
2. Go to **Settings → Robot Config** and enter:
   - Robot mass and MOI (weigh the robot with bumpers and battery)
   - Wheel radius: 0.0381 m
   - Drive gearing: 4.71 (14T pinion) – use `(45*22)/(pinion*15)`
   - True max drive speed: about 4.8 m/s
   - Drive motor: NEO Vortex, current limit 50 A
   - Module offsets: FL (0.34, 0.30), FR (0.34, -0.30), BL (-0.34, 0.30), BR (-0.34, -0.30)
3. Save, then deploy. The autos in `deploy/pathplanner/autos` appear in the "Auto Chooser" on
   the dashboard.
4. For autos that run mechanisms, register them in `RobotContainer.registerNamedCommands()`.

Until the gyro is installed, the robot's heading comes from wheel odometry only. Short autos
will work, but expect drift if the wheels slip.

## 3. Adding the gyro

1. Install the gyro's vendor library (WPILib command palette → *Manage Vendor Libraries*):
   Pigeon 2 → Phoenix 6, navX → Studica. The ADIS16470 is built into WPILib.
2. In `DriveSubsystem`:
   - Create the gyro object.
   - Replace the body of `getGyroHeading()` with the gyro's yaw. **Counter-clockwise must be
     positive.** For example, `return m_gyro.getRotation2d();`.
   - Delete `m_wheelHeading`, `m_lastModulePositions`, and the wheel-heading lines in
     `periodic()`.
3. Set `DriveConstants.kFieldRelativeByDefault = true`.
4. Test: rotate the robot by hand counter-clockwise. `Swerve/Heading (deg)` should go **up**.

## 4. PhotonVision (AprilTags)

1. Use the PhotonLib version that matches the version on your coprocessor, for the **2026**
   season. The default "online" PhotonLib URL currently points at a 2027 *alpha*, so don't use
   it. Instead, download the `photonlib-*.json` from the matching PhotonVision GitHub release
   and put it in `vendordeps/`.
2. Create a `VisionSubsystem` with a `PhotonCamera` and `PhotonPoseEstimator` for each
   camera. Each loop, pass every new estimate to
   `m_robotDrive.addVisionMeasurement(pose, timestamp, stdDevs)`.
3. Put camera names and robot-to-camera transforms in `Constants.VisionConstants`.
4. Vision only helps correct position once the gyro is installed. Without it, the heading
   estimate is too noisy.
