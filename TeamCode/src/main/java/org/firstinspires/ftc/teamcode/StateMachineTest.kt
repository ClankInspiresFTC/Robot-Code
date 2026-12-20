package org.firstinspires.ftc.teamcode


import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import kotlin.math.PI

//import com.arcrobotics.ftclib.geometry.Pose2d
//import com.arcrobotics.ftclib.geometry.Pose2d

@Autonomous(name = "StateMachineTest", group = "Autonomous")
class StateMachineTest : LinearOpMode() {

    override fun runOpMode() {
        val opModeIsActiveFn = { opModeIsActive() }
        val robot = Robot(hardwareMap, opModeIsActiveFn, telemetry)


        telemetry.addLine("Initialized - waiting for start")
        telemetry.update()

        waitForStart()

        if (isStopRequested) {
            return
        }

        StateMachine(robot, 29.0, arrayOf(
            DriveWithOdometry(100.0, 100.0, PI/2),
            SpinUpShooter(0.9, 1.0),
            Shoot(0.7, 1.0),
            DriveWithOdometry(0.0, 0.0, 0.0),
            TurnWithGyroscope(90.0, 5)
        )).runBlocking()
    }
}
