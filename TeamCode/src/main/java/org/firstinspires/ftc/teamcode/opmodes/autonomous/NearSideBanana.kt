package org.firstinspires.ftc.teamcode.opmodes.autonomous


import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import org.firstinspires.ftc.teamcode.statemachine.states.DriveWithNoOdometry
import org.firstinspires.ftc.teamcode.statemachine.states.DriveWithOdometry
import org.firstinspires.ftc.teamcode.statemachine.states.Intake
import org.firstinspires.ftc.teamcode.statemachine.states.MoveFlower
import org.firstinspires.ftc.teamcode.Robot
import org.firstinspires.ftc.teamcode.statemachine.states.Shoot
import org.firstinspires.ftc.teamcode.statemachine.StateMachine
import org.firstinspires.ftc.teamcode.statemachine.states.IntakeNoTurnOff
import org.firstinspires.ftc.teamcode.statemachine.states.ShooterNoTurnOff
import kotlin.math.PI

//import com.arcrobotics.ftclib.geometry.Pose2d
//import com.arcrobotics.ftclib.geometry.Pose2d

@Autonomous(name = "NearSideBanana", group = "Autonomous")
class NearSideBanana : LinearOpMode() {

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
                //shoot
                ShooterNoTurnOff(0.77, 0.9),
                Shoot(0.8, 1.5),
                //move down flower servo
                DriveWithOdometry(103.0, 90.0, PI * 0.5),
                MoveFlower(1.0, 2.0),

                //push into flower
                DriveWithNoOdometry(1.0, 0.5),
                IntakeNoTurnOff(2.0),
                //go to the flower on opposite side
                DriveWithOdometry(141.0,-14.0,0.0),
                Intake(0.0),
                DriveWithOdometry(286.248,-46.36,0.0),
                DriveWithNoOdometry(1.0, 0.5),
                IntakeNoTurnOff(2.0),
                DriveWithOdometry(328.27,8.94,PI),
                Intake(0.0),
                ShooterNoTurnOff(0.77, 0.9),
                Shoot(0.8,1.5)

                )
        ).runBlocking()


    }
}
