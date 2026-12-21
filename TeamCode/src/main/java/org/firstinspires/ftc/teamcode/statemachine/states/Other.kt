package org.firstinspires.ftc.teamcode.statemachine.states

import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.util.ElapsedTime
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
import org.firstinspires.ftc.teamcode.Robot
import org.firstinspires.ftc.teamcode.Robot.Companion.KP
import org.firstinspires.ftc.teamcode.Robot.Companion.MAX_POWER
import org.firstinspires.ftc.teamcode.Robot.Companion.MIN_POWER
import org.firstinspires.ftc.teamcode.Robot.Companion.TOLERANCE_DEG
import org.firstinspires.ftc.teamcode.statemachine.State
import kotlin.math.abs
import kotlin.math.sign

/**
 * - Moves the servo for the flower. It moves for maxTime at power then stops.
 * @param maxTime how long this state lasts for
 * @param power [-1.0, 1.0] speed & direction the flower servo moves. We believe negative is up but are not sure
 *
 *
 *
 */
class MoveFlower(val power: Double, val maxTime: Double):
    org.firstinspires.ftc.teamcode.statemachine.State {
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
class Wait(val maxTime: Double): org.firstinspires.ftc.teamcode.statemachine.State {
    val runtime = ElapsedTime()
    override fun start(robot: Robot) {
        runtime.reset()
    }
    override fun run(robot: Robot): Boolean {
        return runtime.seconds() < maxTime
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


class TurnWithGyroscope(val targetAngleDeg: Double, val timeSeconds: Int): State {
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