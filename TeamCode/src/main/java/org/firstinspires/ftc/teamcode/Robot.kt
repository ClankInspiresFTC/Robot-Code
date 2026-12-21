package org.firstinspires.ftc.teamcode

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot.LogoFacingDirection
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot.UsbFacingDirection
import com.qualcomm.robotcore.hardware.CRServo
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorEx
import com.qualcomm.robotcore.hardware.DcMotorSimple
import com.qualcomm.robotcore.hardware.HardwareMap
import com.qualcomm.robotcore.hardware.IMU
import com.qualcomm.robotcore.util.ElapsedTime
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sign
import kotlin.math.sin


class

Robot(
    hardwareMap: HardwareMap,
    val opModeActiveFn: () -> Boolean,
    val telemetry: Telemetry
) {
    val runtime = ElapsedTime();

    val frontLeft: DcMotor = hardwareMap.dcMotor.get("front_left_drive")
    val frontRight: DcMotor = hardwareMap.dcMotor.get("front_right_drive")
    val backLeft: DcMotor = hardwareMap.dcMotor.get("back_left_drive")
    val backRight: DcMotor = hardwareMap.dcMotor.get("back_right_drive")
    val intake: DcMotor = hardwareMap.dcMotor.get("intake")

    val imu: IMU = hardwareMap.get(IMU::class.java, "imu")
    val shooter: DcMotorEx = hardwareMap.get(DcMotorEx::class.java, "shooter")

    val transfer: DcMotor = hardwareMap.dcMotor.get("transfer")
    val flower: CRServo = hardwareMap.get(CRServo::class.java, "flower");

    val pinpoint = hardwareMap.get(GoBildaPinpointDriver::class.java, "pinpoint");

    init {
        pinpoint.setOffsets(0.0, 0.0, DistanceUnit.CM);

        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setEncoderDirections(
            GoBildaPinpointDriver.EncoderDirection.FORWARD,
            GoBildaPinpointDriver.EncoderDirection.FORWARD
        )

        pinpoint.recalibrateIMU()
        pinpoint.resetPosAndIMU()

        frontLeft.direction = DcMotorSimple.Direction.REVERSE
        backLeft.direction = DcMotorSimple.Direction.REVERSE
        frontRight.direction = DcMotorSimple.Direction.FORWARD
        backRight.direction = DcMotorSimple.Direction.FORWARD

        intake.direction = DcMotorSimple.Direction.FORWARD
        shooter.direction = DcMotorSimple.Direction.FORWARD

        for (motor in listOf(
            frontLeft, frontRight, backLeft, backRight, shooter,
            intake, transfer
        )) {
            motor.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
            motor.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        }

        val imuParams = RevHubOrientationOnRobot(LogoFacingDirection.BACKWARD, UsbFacingDirection.LEFT)
        imu.initialize(IMU.Parameters(imuParams))

        imu.resetYaw()
    }

    enum class CardinalDirection{
        FORWARD, BACKWARD, LEFT, RIGHT
    }




    /**
     * Drive to a field-relative target pose
     *
     * @param targetX        target X in cm
     * @param targetY        target Y in cm
     * @param targetHeading  target heading in degrees left is positive
     */
    fun driveAndTurnWithOdometry(targetXPos: Double, targetYPos: Double, targetHeading: Double) {
        val tolerancePos     = 5.0      // mm
        val toleranceHeading = 3.0     // degrees (~1.1°)

        val kPpos     = 0.03     // (motor power / cm)
        val kPheading = 0.20       // (motor power / radians) — start ~0.5, tune up
        val maxPower  = 1.0

        while (opModeActiveFn()) {
            pinpoint.update()

            val pose = pinpoint.getPosition()
            val curX = pose.getX(DistanceUnit.CM)
            val curY = pose.getY(DistanceUnit.CM)
            val curH = pose.getHeading(AngleUnit.RADIANS)  // or pose.heading if you use Pose2D directly

            val errX = targetXPos - curX
            val errY = targetYPos - curY
            val errH = angleErrorRadians(targetHeading, curH)

            val atTarget = abs(errX) < tolerancePos &&
                    abs(errY) < tolerancePos &&
                    abs(errH) < toleranceHeading
            if (atTarget) break

            // ---- field-relative command ----
            val driveStrafe = (kPpos * errY).coerceIn(-maxPower, maxPower)
            val driveForward  = (kPpos * errX).coerceIn(-maxPower, maxPower)
            val driveTurn    = (kPheading * errH).coerceIn(-maxPower, maxPower)

            // rotate the field-relative (forward, strafe) into robot frame
            val cosH = cos(curH)
            val sinH = sin(curH)
            val robotForward =  driveForward * cosH + driveStrafe * sinH
            val robotStrafe  = -driveForward * sinH + driveStrafe * cosH

            setMecanumPower(robotForward, -robotStrafe, -driveTurn)

            telemetry.addData("curX", curX)
            telemetry.addData("curY", curY)
            telemetry.addData("curH", curH)

            telemetry.addData("errX", errX)
            telemetry.addData("errY", errY)
            telemetry.addData("errH", errH)
            telemetry.update()
        }

        setMecanumPower(0.0, 0.0, 0.0)
    }
    /**
     * Drive to a field-relative target pose
     *
     * @param targetX        target X in cm
     * @param targetY        target Y in cm
     */
    fun driveWithOdometry(targetXPos: Double, targetYPos: Double) {
        val tolerancePos     = 5.0      // mm
        val toleranceHeading = 3.0     // degrees (~1.1°)

        val kPpos     = 0.03     // (motor power / cm)
        val kPheading = 0.001       // (motor power / degrees) — start ~0.5, tune up
        val maxPower  = 0.5

        while (opModeActiveFn()) {
            pinpoint.update()

            val pose = pinpoint.getPosition()
            val curX = pose.getX(DistanceUnit.CM)
            val curY = pose.getY(DistanceUnit.CM)

            val errX = targetXPos - curX
            val errY = targetYPos - curY

            val atTarget = abs(errX) < tolerancePos &&
                    abs(errY) < tolerancePos
            if (atTarget) break

            // ---- field-relative command ----
            val driveStrafe = (kPpos * errY).coerceIn(-maxPower, maxPower)
            val driveForward  = (kPpos * errX).coerceIn(-maxPower, maxPower)

            setMecanumPower(driveForward, -driveStrafe, 0.0)

            telemetry.addData("curX", curX)
            telemetry.addData("curY", curY)

            telemetry.addData("errX", errX)
            telemetry.addData("errY", errY)
            telemetry.update()
        }

        setMecanumPower(0.0, 0.0, 0.0)
    }
    /**
        +forward = forward
        +strafe = right
        +turn = right
     */
    fun odometryTelemetry(){
        while (opModeActiveFn()) {
            pinpoint.update()
            val pose = pinpoint.getPosition()
            val curX = pose.getX(DistanceUnit.CM)
            val curY = pose.getY(DistanceUnit.CM)
            val curH = pose.getHeading(AngleUnit.RADIANS)  // or pose.heading if you use Pose2D directly
            telemetry.addData("curX", curX)
            telemetry.addData("curY", curY)
            telemetry.addData("curH", curH)
            telemetry.update()
        }
    }
    public fun setMecanumPower(forward: Double, strafe: Double, turn: Double) {
        val lf = forward + strafe + turn
        val rf = forward - strafe - turn
        val lb = forward - strafe + turn
        val rb = forward + strafe - turn

        val max = listOf(lf, rf, lb, rb).maxOf { abs(it) }.coerceAtLeast(1.0)
        frontLeft.power = lf / max
        frontRight.power = rf / max
        backLeft.power = lb / max
        backRight.power = rb / max
    }


    fun driveWithEncoders(direction: Robot.CardinalDirection, targetPosition: Int, timeSeconds: Int){
        frontLeft.mode = DcMotor.RunMode.STOP_AND_RESET_ENCODER
        frontRight.mode = DcMotor.RunMode.STOP_AND_RESET_ENCODER
        backLeft.mode = DcMotor.RunMode.STOP_AND_RESET_ENCODER
        backRight.mode = DcMotor.RunMode.STOP_AND_RESET_ENCODER

        frontLeft.mode = DcMotor.RunMode.RUN_USING_ENCODER
        frontRight.mode = DcMotor.RunMode.RUN_USING_ENCODER
        backLeft.mode = DcMotor.RunMode.RUN_USING_ENCODER
        backRight.mode = DcMotor.RunMode.RUN_USING_ENCODER

        when(direction){
            CardinalDirection.FORWARD -> {
                frontLeft.targetPosition = targetPosition
                frontRight.targetPosition = targetPosition
                backLeft.targetPosition = targetPosition
                backRight.targetPosition = targetPosition
            }
            CardinalDirection.BACKWARD -> {
                frontLeft.targetPosition = -targetPosition
                frontRight.targetPosition = -targetPosition
                backLeft.targetPosition = -targetPosition
                backRight.targetPosition = -targetPosition
            }
            CardinalDirection.LEFT -> {
                frontLeft.targetPosition = -targetPosition
                frontRight.targetPosition = targetPosition
                backLeft.targetPosition = targetPosition
                backRight.targetPosition = -targetPosition
            }
            CardinalDirection.RIGHT -> {
                frontLeft.targetPosition = targetPosition
                frontRight.targetPosition = -targetPosition
                backLeft.targetPosition = -targetPosition
                backRight.targetPosition = targetPosition
            }
        }

        frontLeft.mode = DcMotor.RunMode.RUN_TO_POSITION
        frontRight.mode = DcMotor.RunMode.RUN_TO_POSITION
        backLeft.mode = DcMotor.RunMode.RUN_TO_POSITION
        backRight.mode = DcMotor.RunMode.RUN_TO_POSITION

        frontLeft.power = 0.8
        frontRight.power = 0.8
        backLeft.power = 0.8
        backRight.power = 0.8

        runtime.reset()
        while(opModeActiveFn() && anyMotorIsBusy() && runtime.seconds() < timeSeconds) {

            telemetry.addData("FL Current Position", frontLeft.currentPosition)
            telemetry.addData("FR Current Position", frontRight.currentPosition)
            telemetry.addData("BL Current Position", backLeft.currentPosition)
            telemetry.addData("BR Current Position", backRight.currentPosition)
            telemetry.addData("Time Elapsed", runtime.seconds())
            telemetry.update()
        }

        backRight.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        backLeft.mode  = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        frontRight.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        frontLeft.mode  = DcMotor.RunMode.RUN_WITHOUT_ENCODER

        frontLeft.power = 0.0
        frontRight.power = 0.0
        backRight.power = 0.0
        backLeft.power = 0.0
    }

    fun anyMotorIsBusy(): Boolean {
        return frontLeft.isBusy || frontRight.isBusy || backLeft.isBusy || backRight.isBusy
    }

    /**
        positive angle is to the left, So 90 degrees is a left turn and -90 is a right turn.
        This is the same direction as arctangent
     */
    fun turnWithGyroscope(targetAngleDeg: Double, timeSeconds: Int) {
        backRight.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        backLeft.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        frontRight.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        frontLeft.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER

        runtime.reset()

        while (opModeActiveFn() && runtime.seconds() < timeSeconds) {

            val yaw   = imu.robotYawPitchRollAngles.getYaw(AngleUnit.DEGREES)
            val error = angleErrorDegrees(targetAngleDeg, yaw)

            telemetry.addData("Yaw", "%.1f°", yaw)
            telemetry.addData("Error", "%.1f°", error)
            telemetry.addData("Time Elapsed", runtime.seconds())
            telemetry.update()

            if (abs(error) <= TOLERANCE_DEG) break // done!

            // P-control: power scales with error, so it slows down as it approaches
            var power = KP * error

            // clamp to max, but keep a floor so we don't creep forever / stall
            power = power.coerceIn(-MAX_POWER, MAX_POWER)
            if (abs(power) < MIN_POWER) power = MIN_POWER * sign(error)

            telemetry.addData("Turn Power", power)

            telemetry.addData("backLeft.power", backLeft.power)
            telemetry.addData("frontLeft.power", frontLeft.power)
            telemetry.addData("backRight.power", backRight.power)
            telemetry.addData("frontRight.power", frontRight.power)

            backLeft.power = -power
            frontLeft.power = -power
            backRight.power = power
            frontRight.power = power
        }

        backLeft.power = 0.0
        backRight.power = 0.0
        frontLeft.power = 0.0
        frontRight.power = 0.0
    }

    // shortest-path error, always in -PI..PI so we never turn the long way around
    public fun angleErrorRadians(target: Double, current: Double): Double {
        var e = (target - current) % (2*PI)
        if (e > PI)  e -= (2*PI)
        if (e < -PI) e += (2*PI)
        return e
    }
    // shortest-path error, always in -180..180 so we never turn the long way around
    public fun angleErrorDegrees(target: Double, current: Double): Double {
        var e = (target - current) % 360.0
        if (e > 180.0)  e -= 360.0
        if (e < -180.0) e += 360.0
        return e
    }
    companion object {
        const val TOLERANCE_DEG = 1.0   // stop within this many degrees
        const val KP           = 0.02  // proportional gain
        const val MIN_POWER    = 0.05   // floor so friction doesn't stall us near the target
        const val MAX_POWER    = 0.60   // cap so we don't lunge at the start
    }
    fun shootForTime(shootPower: Double, timeSpinningUp: Int, timeShooting: Int){

        runtime.reset()
        shooter.power = shootPower
        while(opModeActiveFn() && runtime.seconds() < timeSpinningUp){
            telemetry.addLine("Shooter Spinning up")
            telemetry.addData("Time Elapsed", runtime.seconds())
            telemetry.update()
        }

        runtime.reset()
        intake.power = 1.0
        shooter.power = shootPower
        transfer.power = 1.0
        while(opModeActiveFn() && runtime.seconds() < timeShooting) {
            telemetry.addLine("Shooter")
            telemetry.addData("Time Elapsed", runtime.seconds())
            telemetry.update()
        }

        shooter.power = 0.0
        intake.power = 0.0
        transfer.power = 1.0
    }


    /**
     * @param translationAngle direction to drive in radians, 0 = right, PI/2 = forward
     * @param translationPower how fast to drive, 0.0 to 1.0
     * @param turnPower how fast to turn, -1.0 to 1.0, positive = clockwise
     */
    fun setDrive(translationAngle: Double, translationPower: Double, turnPower: Double) {
        // calculate motor power for the diagonal wheel pairs
        // A/D = front left + back right, B/C = front right + back left
        var ADPower = sin(translationAngle) + cos(translationAngle)
        var BCPower = sin(translationAngle) - cos(translationAngle)

        // scale so the larger pair is at full power, otherwise driving straight forward only reaches ~70% power
        val translationScale = max(abs(ADPower), abs(BCPower))
        if (translationScale > 0.0) {
            ADPower = ADPower / translationScale * translationPower
            BCPower = BCPower / translationScale * translationPower
        }
        // check if turning power will interfere with normal translation
        // check ADPower to see if trying to apply turnPower would put motor power over 1.0 or under -1.0
        var turningScale = max(abs(ADPower + turnPower), abs(ADPower - turnPower))
        // check BCPower to see if trying to apply turnPower would put motor power over 1.0 or under -1.0
        turningScale = max(turningScale, max(abs(BCPower + turnPower), abs(BCPower - turnPower)))

        // adjust turn power scale correctly
        if (turningScale < 1.0) {
            turningScale = 1.0
        }

        // set the motors, and divide them by turningScale to make sure none of them go over the top, which would alter the translation angle
        frontLeft.power = (ADPower + turnPower) / turningScale
        backLeft.power = (BCPower + turnPower) / turningScale
        frontRight.power = (BCPower - turnPower) / turningScale
        backRight.power = (ADPower - turnPower) / turningScale
    }

    fun intakeTrigger(power: Double) {
        intake.power = power
    }
    fun intakeReverseTrigger() {
        intake.power = -0.5
    }


    var oldPosition = 0;
    var oldTime = 0.0;
    var currentPower = 0.0
    //2500 Max ish
    fun shootBalls(wantSpeed : Double) {
        val kSpeed = 0.0005;

        val pos = shooter.currentPosition
        val seconds = runtime.seconds()
        val dt = (seconds - oldTime)

        val currentSpeed = (pos - oldPosition).toDouble() / dt

        oldPosition = pos
        oldTime = seconds

        val speedChange = (wantSpeed - currentSpeed)
        currentPower += speedChange * kSpeed * dt;

        telemetry.addData("speed", currentSpeed)
        telemetry.addData("wantSpeed", wantSpeed)

        if(currentPower <= 0.0 || wantSpeed == 0.0){
            currentPower = 0.0
        }

        shooter.power = currentPower
    }
}
