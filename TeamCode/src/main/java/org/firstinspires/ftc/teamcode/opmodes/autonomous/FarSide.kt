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
import kotlin.math.PI

//import com.arcrobotics.ftclib.geometry.Pose2d
//import com.arcrobotics.ftclib.geometry.Pose2d

@Autonomous(name = "FarSide", group = "Autonomous")
class FarSide : LinearOpMode() {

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
                //Reverses
                DriveWithOdometry(-266.0, 0.0, 0.0),
                //Move infornt of hive
                DriveWithOdometry(-300.0, -70.0, 0.0),
                ShooterNoTurnOff(0.77, 0.9),
                Shoot(0.8, 1.5),
                //Move&turn infront of flower
                DriveWithOdometry(-210.0, 10.0, 0.0),
                DriveWithOdometry(-210.0, 10.0, PI * 0.6),
                MoveFlower(1.0, 2.0),
                //push into flower
                DriveWithOdometry(-210.0, 40.0, PI * 0.6),
                Intake(2.0),

                //reverse back to infront of hive
                DriveWithOdometry(-300.0, -70.0, 0.0),
                MoveFlower(-1.0, 1.0),

                ShooterNoTurnOff(0.77, 0.9),
                Shoot(0.8, 1.5),

                //get out of way of hive
                DriveWithOdometry(-142.0, 52.0, 0.0),
                //park
                DriveWithOdometry(-96.0, 52.0, 0.0),
            )
        ).runBlocking()


    }
}
