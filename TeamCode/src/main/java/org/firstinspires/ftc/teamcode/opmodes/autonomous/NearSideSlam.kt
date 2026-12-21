package org.firstinspires.ftc.teamcode.opmodes.autonomous


import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import org.firstinspires.ftc.teamcode.statemachine.states.DriveWithNoOdometry
import org.firstinspires.ftc.teamcode.statemachine.states.DriveWithOdometry
import org.firstinspires.ftc.teamcode.statemachine.states.Intake
import org.firstinspires.ftc.teamcode.statemachine.states.MoveFlower
import org.firstinspires.ftc.teamcode.Robot
import org.firstinspires.ftc.teamcode.statemachine.states.Shoot
import org.firstinspires.ftc.teamcode.statemachine.states.SpinUpShooter
import org.firstinspires.ftc.teamcode.statemachine.StateMachine
import kotlin.math.PI

//import com.arcrobotics.ftclib.geometry.Pose2d
//import com.arcrobotics.ftclib.geometry.Pose2d

@Autonomous(name = "NearSideSlam", group = "Autonomous")
class NearSideSlam : LinearOpMode() {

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
                //shoot
                SpinUpShooter(0.77, 0.9),
                Shoot(0.8, 1.5),
                //move down flower servo
                DriveWithOdometry(103.0, 90.0, PI * 0.6),
                MoveFlower(1.0, 2.0),

                //push into flower
                DriveWithNoOdometry(1.0, 0.5),
                Intake(2.0),
                //turn back to hive
                DriveWithOdometry(0.0, 0.0, 0.0),
                MoveFlower(-1.0, 2.0),

                //shoot
                SpinUpShooter(0.77, 0.9),
                Shoot(0.8, 1.5),
                //park
                DriveWithOdometry(100.0, 90.0, 0.0),
                DriveWithOdometry(180.0, 110.0, 0.0),

                )
        ).runBlocking()


    }
}
