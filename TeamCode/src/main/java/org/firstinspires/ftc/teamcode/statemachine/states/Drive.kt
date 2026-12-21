package org.firstinspires.ftc.teamcode.statemachine.states

import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.util.ElapsedTime
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit
import org.firstinspires.ftc.teamcode.OdometryPosition
import org.firstinspires.ftc.teamcode.Robot
import org.firstinspires.ftc.teamcode.Robot.CardinalDirection
import org.firstinspires.ftc.teamcode.statemachine.State
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin



class DriveWithNoOdometry(val power: Double, val maxTime: Double): State {
    val runtime = ElapsedTime()
    override fun start(robot: Robot) {
        runtime.reset()
        robot.frontLeft.power = power
        robot.frontRight.power = power
        robot.backLeft.power = power
        robot.backRight.power = power
    }
    override fun run(robot: Robot): Boolean {
        return runtime.seconds() < maxTime
    }
    override fun stop(robot: Robot) {
        robot.frontLeft.power = 0.0
        robot.frontRight.power = 0.0
        robot.backLeft.power = 0.0
        robot.backRight.power = 0.0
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

    constructor(odometryPosition: OdometryPosition) : this(odometryPosition.x, odometryPosition.y, odometryPosition.h)

    var maxTime: Double? = null
    val runtime = ElapsedTime()
    constructor(targetXPos: Double, targetYPos: Double, targetHeading: Double, maxTime: Double) : this(targetXPos, targetYPos, targetHeading) {
        this.maxTime = maxTime
    }

    val tolerancePos     = 5.0      // cm
    val toleranceHeading = PI / 10     // degrees (~1.1°)

    val kPpos     = 0.03     // (motor power / cm)
    val kPheading = 0.26         // (motor power / radians) — start ~0.5, tune up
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
