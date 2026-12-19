package org.firstinspires.ftc.teamcode


import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import kotlin.math.PI

//import com.arcrobotics.ftclib.geometry.Pose2d
//import com.arcrobotics.ftclib.geometry.Pose2d

@Autonomous(name = "ShootCloseStateMachine", group = "Autonomous")
class ShootCloseOdometry : LinearOpMode() {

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
         */

        StateMachine(robot, 29.0, arrayOf(
            DriveWithOdometry(60.0, 0.0, 0.0),
            SpinUpShooter(1.0),
            Shoot(0.9, 2.0),
            DriveWithOdometry(60.0, 60.0, 0.0),
            DriveWithOdometry(4*60.0, 60.0, 0.0),
            DriveWithOdometry(4*60.0, 2*60.0, 0.0),
        )).runBlocking()
    }
}
