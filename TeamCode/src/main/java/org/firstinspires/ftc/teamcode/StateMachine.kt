package org.firstinspires.ftc.teamcode

import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.util.ElapsedTime
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit
import org.firstinspires.ftc.teamcode.Robot.CardinalDirection
import org.firstinspires.ftc.teamcode.Robot.Companion.KP
import org.firstinspires.ftc.teamcode.Robot.Companion.MAX_POWER
import org.firstinspires.ftc.teamcode.Robot.Companion.MIN_POWER
import org.firstinspires.ftc.teamcode.Robot.Companion.TOLERANCE_DEG
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sign
import kotlin.math.sin


/**
 * Shoot
 * SpinUpShooter
 * IntakeTransfer
 * MoveFlower
 */



const val INTAKE_POWER: Double = 0.6
const val TRANSFER_POWER: Double = 0.6

interface State {
    /**
     * runs once when the state starts
     */
    fun start(robot: Robot) {}

    /**
     * return TRUE if you want to run again
     * return FALSE if you are done
     */
    fun run(robot: Robot): Boolean

    /**
     * runs once when the state ends. Meaning immedietly after run returns false
     */
    fun stop(robot: Robot) {}

}

class StateMachine(
    val robot: Robot,
    val maxTime: Double,
    val states: Array<out State>
) {
    var index = -1

    fun runBlocking() {
        val runtime = ElapsedTime()
        runtime.reset()
        while(robot.opModeActiveFn() && this.run() && runtime.seconds() < maxTime) {}
    }
    fun run(): Boolean {
        robot.pinpoint.update()

        if(index < 0){
            index += 1;
            this.states[index].start(this.robot)
        }

        val shouldRepeatState = this.states[index].run(this.robot)

        if (!shouldRepeatState) {

            this.states[index].stop(this.robot)

            this.index++
            if (index < states.count()) {
                this.states[index].start(this.robot)
            }else{
                return false
            }
        }
        return true
    }
}

class SetMotorPower(val motor: DcMotor, val power: Double): State {
    override fun start(robot: Robot) {
        motor.power = power
    }
    override fun run(robot: Robot): Boolean {
        return false
    }
}

//class Combine(val Array<out State> )

class Shoot(val shootPower: Double, val time: Double): State {
    val runtime = ElapsedTime()
    override fun start(robot: Robot) {
        runtime.reset()
        robot.transfer.power = TRANSFER_POWER
        robot.intake.power = INTAKE_POWER
        robot.shooter.power = shootPower
    }
    override fun run(robot: Robot): Boolean {
        return (runtime.seconds() < time)
    }

    override fun stop(robot: Robot) {
        robot.transfer.power = 0.0
        robot.shooter.power = 0.0
    }
}
class SpinUpShooter(val power: Double, val time: Double): State {
    val runtime = ElapsedTime()
    override fun start(robot: Robot) {
        runtime.reset()
        robot.shooter.power = power
    }
    override fun run(robot: Robot): Boolean {
        return (runtime.seconds() < time)
    }
}

/**
    +X is Forward

    +Y is Left

    +H is Left

    60CM is the size of a tile

    X and Y are swapped and represent the other's intuitive values
 */
class DriveWithOdometry(val targetXPos: Double, val targetYPos: Double, val targetHeading: Double): State {

    var maxTime: Double? = null
    val runtime = ElapsedTime()
    constructor(targetXPos: Double, targetYPos: Double, targetHeading: Double, maxTime: Double) : this(targetXPos, targetYPos, targetHeading) {
        this.maxTime = maxTime
    }

    val tolerancePos     = 5.0      // cm
    val toleranceHeading = PI / 7.5     // degrees (~1.1°)

    val kPpos     = 0.03     // (motor power / cm)
    val kPheading = 0.22       // (motor power / radians) — start ~0.5, tune up
    val maxPower  = 1.0

    override fun start(robot: Robot) {
        runtime.reset()
        robot.backRight.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        robot.backLeft.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        robot.frontRight.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        robot.frontLeft.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
    }
    override fun run(robot: Robot): Boolean {

        robot.pinpoint.update()

        val pose = robot.pinpoint.getPosition()
        val curX = pose.getX(DistanceUnit.CM)
        val curY = pose.getY(DistanceUnit.CM)
        val curH = pose.getHeading(AngleUnit.RADIANS)  // or pose.heading if you use Pose2D directly

        val errX = targetXPos - curX
        val errY = targetYPos - curY
        val errH = robot.angleErrorRadians(targetHeading, curH)

        val atTarget = abs(errX) < tolerancePos &&
                abs(errY) < tolerancePos &&
                abs(errH) < toleranceHeading
        if (atTarget) return false
        if (maxTime !== null && runtime.seconds() < this.maxTime as Double) return false


        // ---- field-relative command ----
        val driveStrafe = (kPpos * errY).coerceIn(-maxPower, maxPower)
        val driveForward  = (kPpos * errX).coerceIn(-maxPower, maxPower)
        val driveTurn    = (kPheading * errH).coerceIn(-maxPower, maxPower)

        // rotate the field-relative (forward, strafe) into robot frame
        val cosH = cos(curH)
        val sinH = sin(curH)
        val robotForward =  driveForward * cosH + driveStrafe * sinH
        val robotStrafe  = -driveForward * sinH + driveStrafe * cosH

        robot.setMecanumPower(robotForward, -robotStrafe, -driveTurn)

        robot.telemetry.addData("curX", curX)
        robot.telemetry.addData("curY", curY)
        robot.telemetry.addData("curH", curH)

        robot.telemetry.addData("errX", errX)
        robot.telemetry.addData("errY", errY)
        robot.telemetry.addData("errH", errH)
        robot.telemetry.update()

        return true
    }

    override fun stop(robot: Robot) {
        robot.backRight.power = 0.0
        robot.backLeft.power = 0.0
        robot.frontRight.power = 0.0
        robot.frontLeft.power = 0.0
    }
}

class Intake(val maxTime: Double): State{
    val runtime = ElapsedTime()
    override fun start(robot: Robot) {
        runtime.reset()
        robot.intake.power = INTAKE_POWER
    }
    override fun run(robot: Robot): Boolean {
        return runtime.seconds() < maxTime
    }
    override fun stop(robot: Robot) {
        robot.intake.power = 0.0
    }
}
class IntakeTransfer(val maxTime: Double): State{
    val runtime = ElapsedTime()
    override fun start(robot: Robot) {
        runtime.reset()
        robot.intake.power = INTAKE_POWER
        robot.transfer.power = TRANSFER_POWER
    }
    override fun run(robot: Robot): Boolean {
        return runtime.seconds() < maxTime
    }
    override fun stop(robot: Robot) {
        robot.intake.power = 0.0
        robot.transfer.power = 0.0
    }
}

/**
 * - Moves the servo for the flower. It moves for maxTime at power then stops.
 * @param maxTime how long this state lasts for
 * @param power [-1.0, 1.0] speed & direction the flower servo moves. We believe negative is up but are not sure
 *
 *
 *
 */
class MoveFlower(val power: Double, val maxTime: Double): State{
    val runtime = ElapsedTime()
    override fun start(robot: Robot) {
        runtime.reset()
        robot.flower.power = power;
    }
    override fun run(robot: Robot): Boolean {
        return runtime.seconds() < maxTime
    }
    override fun stop(robot: Robot) {
        robot.flower.power = 0.0
    }
}
class Wait(val maxTime: Double): State{
    val runtime = ElapsedTime()
    override fun start(robot: Robot) {
        runtime.reset()
    }
    override fun run(robot: Robot): Boolean {
        return runtime.seconds() < maxTime
    }
}

class DriveWithEncoders(val direction: CardinalDirection, val targetPosition: Int, val maxTime: Double): State{
    val runtime = ElapsedTime()
    override fun start(robot: Robot) {
        robot.frontLeft.mode = DcMotor.RunMode.STOP_AND_RESET_ENCODER
        robot.frontRight.mode = DcMotor.RunMode.STOP_AND_RESET_ENCODER
        robot.backLeft.mode = DcMotor.RunMode.STOP_AND_RESET_ENCODER
        robot.backRight.mode = DcMotor.RunMode.STOP_AND_RESET_ENCODER

        robot.frontLeft.mode = DcMotor.RunMode.RUN_USING_ENCODER
        robot.frontRight.mode = DcMotor.RunMode.RUN_USING_ENCODER
        robot.backLeft.mode = DcMotor.RunMode.RUN_USING_ENCODER
        robot.backRight.mode = DcMotor.RunMode.RUN_USING_ENCODER

        when(this.direction){
            CardinalDirection.FORWARD -> {
                robot.frontLeft.targetPosition = targetPosition
                robot.frontRight.targetPosition = targetPosition
                robot.backLeft.targetPosition = targetPosition
                robot.backRight.targetPosition = targetPosition
            }
            CardinalDirection.BACKWARD -> {
                robot.frontLeft.targetPosition = -targetPosition
                robot.frontRight.targetPosition = -targetPosition
                robot.backLeft.targetPosition = -targetPosition
                robot.backRight.targetPosition = -targetPosition
            }
            CardinalDirection.LEFT -> {
                robot.frontLeft.targetPosition = -targetPosition
                robot.frontRight.targetPosition = targetPosition
                robot.backLeft.targetPosition = targetPosition
                robot.backRight.targetPosition = -targetPosition
            }
            CardinalDirection.RIGHT -> {
                robot.frontLeft.targetPosition = targetPosition
                robot.frontRight.targetPosition = -targetPosition
                robot.backLeft.targetPosition = -targetPosition
                robot.backRight.targetPosition = targetPosition
            }
        }

        robot.frontLeft.mode = DcMotor.RunMode.RUN_TO_POSITION
        robot.frontRight.mode = DcMotor.RunMode.RUN_TO_POSITION
        robot.backLeft.mode = DcMotor.RunMode.RUN_TO_POSITION
        robot.backRight.mode = DcMotor.RunMode.RUN_TO_POSITION

        robot.frontLeft.power = 0.8
        robot.frontRight.power = 0.8
        robot.backLeft.power = 0.8
        robot.backRight.power = 0.8

        this.runtime.reset()
    }
    fun setPowerMotorError(motor: DcMotor) {
        motor.power = ((motor.targetPosition - motor.currentPosition).toDouble() / 1000).coerceIn(0.1, 1.0)
    }
    override fun run(robot: Robot): Boolean {
        this.setPowerMotorError(robot.frontLeft)
        this.setPowerMotorError(robot.frontRight)
        this.setPowerMotorError(robot.backLeft)
        this.setPowerMotorError(robot.frontRight)

        robot.telemetry.addData("FL Current Position", robot.frontLeft.currentPosition)
        robot.telemetry.addData("FR Current Position", robot.frontRight.currentPosition)
        robot.telemetry.addData("BL Current Position", robot.backLeft.currentPosition)
        robot.telemetry.addData("BR Current Position", robot.backRight.currentPosition)
        robot.telemetry.addData("Time Elapsed", runtime.seconds())
        robot.telemetry.update()

        return runtime.seconds() < this.maxTime && robot.anyMotorIsBusy();
    }

    override fun stop(robot: Robot) {
        robot.backRight.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        robot.backLeft.mode  = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        robot.frontRight.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        robot.frontLeft.mode  = DcMotor.RunMode.RUN_WITHOUT_ENCODER

        robot.frontLeft.power = 0.0
        robot.frontRight.power = 0.0
        robot.backRight.power = 0.0
        robot.backLeft.power = 0.0
    }
}

class TurnWithGyroscope(val targetAngleDeg: Double, val timeSeconds: Int): State{
    val runtime = ElapsedTime()
    override fun start(robot: Robot) {
        robot.backRight.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        robot.backLeft.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        robot.frontRight.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        robot.frontLeft.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER

        runtime.reset()
    }
    override fun run(robot: Robot): Boolean {
        val yaw   = robot.imu.robotYawPitchRollAngles.getYaw(AngleUnit.DEGREES)
        val error = robot.angleErrorDegrees(targetAngleDeg, yaw)

        robot.telemetry.addData("Yaw", "%.1f°", yaw)
        robot.telemetry.addData("Error", "%.1f°", error)
        robot.telemetry.addData("Time Elapsed", runtime.seconds())
        robot.telemetry.update()

        if (abs(error) <= TOLERANCE_DEG) {
            // done!
            return false
        }

        // P-control: power scales with error, so it slows down as it approaches
        var power = KP * error

        // clamp to max, but keep a floor so we don't creep forever / stall
        power = power.coerceIn(-MAX_POWER, MAX_POWER)
        if (abs(power) < MIN_POWER) power = MIN_POWER * sign(error)

        robot.telemetry.addData("Turn Power", power)

        robot.telemetry.addData("backLeft.power", robot.backLeft.power)
        robot.telemetry.addData("frontLeft.power", robot.frontLeft.power)
        robot.telemetry.addData("backRight.power", robot.backRight.power)
        robot.telemetry.addData("frontRight.power", robot.frontRight.power)

        robot.backLeft.power = -power
        robot.frontLeft.power = -power
        robot.backRight.power = power
        robot.frontRight.power = power

        return runtime.seconds() < timeSeconds
    }

    override fun stop(robot: Robot) {
        robot.backRight.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        robot.backLeft.mode  = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        robot.frontRight.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER
        robot.frontLeft.mode  = DcMotor.RunMode.RUN_WITHOUT_ENCODER

        robot.frontLeft.power = 0.0
        robot.frontRight.power = 0.0
        robot.backRight.power = 0.0
        robot.backLeft.power = 0.0
    }
}