package org.firstinspires.ftc.teamcode


import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import kotlin.math.PI

//import com.arcrobotics.ftclib.geometry.Pose2d
//import com.arcrobotics.ftclib.geometry.Pose2d

@Autonomous(name = "Auto_FarSide", group = "Autonomous")
class Auto_FarSide : LinearOpMode() {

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
            //Reverse
            DriveWithOdometry(-266.0, 0.0, 0.0),
            //Move infornt of hive
            DriveWithOdometry(-320.0, -70.0, 0.0),
            SpinUpShooter(0.6,1.0),
            Shoot(0.6, 2.0),
            //Move&turn infront of flower
            DriveWithOdometry(-210.0, 5.0, PI*0.5),
            MoveFlower(-1.0, 0.5),
            //push into flower
            DriveWithOdometry(-210.0, 40.0, PI * 0.5),
            IntakeTransfer(1.0),
            //reverse back to infront of hive
            DriveWithOdometry(-320.0, -70.0, 0.0),
            MoveFlower(1.0, 0.5),
            SpinUpShooter(0.9, 1.0),
            Shoot(0.9, 2.0),

            //get out of way of hive
            DriveWithOdometry(-142.0, 52.0, 0.0),
            //park
            DriveWithOdometry(-96.0, 52.0, 0.0),
        )).runBlocking()


    }
}
