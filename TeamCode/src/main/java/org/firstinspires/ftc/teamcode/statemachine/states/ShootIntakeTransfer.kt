package org.firstinspires.ftc.teamcode.statemachine.states

import com.qualcomm.robotcore.util.ElapsedTime
import org.firstinspires.ftc.teamcode.Robot
import org.firstinspires.ftc.teamcode.statemachine.INTAKE_POWER
import org.firstinspires.ftc.teamcode.statemachine.State
import org.firstinspires.ftc.teamcode.statemachine.TRANSFER_POWER

class Shoot(val shootPower: Double, val time: Double):
    org.firstinspires.ftc.teamcode.statemachine.State {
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
class ShooterNoTurnOff(val power: Double, val time: Double): State {
    val runtime = ElapsedTime()
    override fun start(robot: Robot) {
        runtime.reset()
        robot.shooter.power = power
    }
    override fun run(robot: Robot): Boolean {
        return (runtime.seconds() < time)
    }
}


class Intake(val maxTime: Double): State {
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
class IntakeNoTurnOff(val maxTime: Double): State {
    val runtime = ElapsedTime()
    override fun start(robot: Robot) {
        runtime.reset()
        robot.intake.power = INTAKE_POWER
    }
    override fun run(robot: Robot): Boolean {
        return runtime.seconds() < maxTime
    }
    override fun stop(robot: Robot) {}
}
class IntakeTransfer(val maxTime: Double): State {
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