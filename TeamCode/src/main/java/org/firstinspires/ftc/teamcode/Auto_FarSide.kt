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
            DriveWithOdometry(-60.0*5, 0.0, 0.0),
            DriveWithOdometry(-75.0, -25.0, 0.0),
            // Here the bar servo will move down
            //Turn on Intake
            DriveWithOdometry(-30.0, 0.0, 0.0),
            DriveWithOdometry(20.0, -30.0, 0.0),

            SpinUpShooter(1.0),
            Shoot(0.9, 2.0),
            DriveWithOdometry(0.0, 60.0+(60.0*0.5), 0.0),
            DriveWithOdometry(4*60.0, 60.0, 0.0),
            DriveWithOdometry(4*60.0, 2*60.0, 0.0),
        )).runBlocking()


    }
}
