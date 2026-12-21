package org.firstinspires.ftc.teamcode.opmodes.autonomous
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import org.firstinspires.ftc.teamcode.statemachine.states.DriveWithOdometry
import org.firstinspires.ftc.teamcode.statemachine.states.Intake
import org.firstinspires.ftc.teamcode.statemachine.states.MoveFlower
import org.firstinspires.ftc.teamcode.Robot
import org.firstinspires.ftc.teamcode.statemachine.states.Shoot
import org.firstinspires.ftc.teamcode.statemachine.states.ShooterNoTurnOff
import org.firstinspires.ftc.teamcode.statemachine.StateMachine
import org.firstinspires.ftc.teamcode.statemachine.states.Wait
import kotlin.math.PI
//import com.arcrobotics.ftclib.geometry.Pose2d
//import com.arcrobotics.ftclib.geometry.Pose2d
@Autonomous(name = "WaitForTipFar", group = "Autonomous")
class WaitForTipFar : LinearOpMode() {
    override fun runOpMode() {
        val opModeIsActiveFn = { opModeIsActive() }
        val robot = Robot(hardwareMap, opModeIsActiveFn, telemetry)
        telemetry.addLine("Initialized - waiting for start")
        telemetry.update()
        waitForStart()
        if (isStopRequested) {
            return
        }
        /**
        One tile is 60 CM
        swap x and y (x is y and y is x) quote Sammy: "Blame GoBilda"
         */
        StateMachine(
            robot, 29.0, arrayOf(
                //Drive to hive
                DriveWithOdometry(30.0, 40.0, 0.0),

                Wait(15.0),
                //Move infornt of hive
                //shoot
                ShooterNoTurnOff(0.8, 1.0),
                Shoot(0.8, 2.0),
                //move down flower servo
                MoveFlower(1.0, 2.0),
                DriveWithOdometry(30.0, 40.0, PI),
                //push into flower
                DriveWithOdometry(10.0, 40.0, PI),
                Intake(2.0),
                //turn back to hive
                DriveWithOdometry(30.0, 40.0, PI),
                DriveWithOdometry(30.0, 40.0, 0.0),
                //shoot
                MoveFlower(-1.0, 2.0),
                ShooterNoTurnOff(0.8, 1.0),
                Shoot(0.8, 2.0),
                //park
                DriveWithOdometry(30.0, -40.0, 0.0),
                DriveWithOdometry(40.0, -40.0, 0.0),
            )
        ).runBlocking()
    }
}