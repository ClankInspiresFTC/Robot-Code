package org.firstinspires.ftc.teamcode.opmodes.autonomous


import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import org.firstinspires.ftc.teamcode.statemachine.states.DriveWithEncoders
import org.firstinspires.ftc.teamcode.Robot
import org.firstinspires.ftc.teamcode.statemachine.states.Shoot
import org.firstinspires.ftc.teamcode.statemachine.states.ShooterNoTurnOff
import org.firstinspires.ftc.teamcode.statemachine.StateMachine

//import com.arcrobotics.ftclib.geometry.Pose2d
//import com.arcrobotics.ftclib.geometry.Pose2d

@Autonomous(name = "ShootCloseStateMachine", group = "Autonomous")
class ShootCloseStateMachine : LinearOpMode() {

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

        StateMachine(
            robot, 29.0, arrayOf(
                DriveWithEncoders(Robot.CardinalDirection.FORWARD, 750, 5.0),
                ShooterNoTurnOff(0.9, 1.0),
                Shoot(0.9, 2.0),
                DriveWithEncoders(Robot.CardinalDirection.LEFT, 1000, 5.0),
                DriveWithEncoders(Robot.CardinalDirection.FORWARD, 3000, 5.0),
                DriveWithEncoders(Robot.CardinalDirection.LEFT, 1000, 5.0),
            )
        ).runBlocking()
    }
}
