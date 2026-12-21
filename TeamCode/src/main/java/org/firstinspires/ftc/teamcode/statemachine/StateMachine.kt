package org.firstinspires.ftc.teamcode.statemachine

import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.util.ElapsedTime
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit
import org.firstinspires.ftc.teamcode.Robot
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