package org.firstinspires.ftc.teamcode


import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import kotlin.math.PI

//import com.arcrobotics.ftclib.geometry.Pose2d
//import com.arcrobotics.ftclib.geometry.Pose2d

@Autonomous(name = "Wait_To_Shoot", group = "Autonomous")
class Wait_Shoot_FarSide : LinearOpMode() {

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

        StateMachine(robot, 29.0, arrayOf(
            //Reverses
            DriveWithOdometry(30.0, 40.0, 0.0),
            //Move infornt of hive
            Wait(15.0),
            //shoot
            IntakeTransfer(1.0),
            SpinUpShooter(0.8,1.0),
            Shoot(0.8, 2.0),
            //move down flower servo
            MoveFlower(1.0, 2.0),
            DriveWithOdometry(30.0, 40.0, PI),
            //push into flower
            DriveWithOdometry(10.0, 40.0, PI),
            IntakeTransferNoTurnOff(2.0),
            //turn back to hive
            DriveWithOdometry(30.0, 40.0, PI),
            DriveWithOdometry(30.0, 40.0, 0.0),
            //shoot
            IntakeTransfer(1.0),
            SpinUpShooter(0.8,1.0),
            Shoot(0.8, 2.0),
            //park
            DriveWithOdometry(30.0, -40.0, 0.0),
            DriveWithOdometry(40.0, -40.0, 0.0),

        )).runBlocking()


    }
}
