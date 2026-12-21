package org.firstinspires.ftc.teamcode.opmodes.autonomous


import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import org.firstinspires.ftc.teamcode.statemachine.states.DriveWithOdometry
import org.firstinspires.ftc.teamcode.Robot
import org.firstinspires.ftc.teamcode.statemachine.states.Shoot
import org.firstinspires.ftc.teamcode.statemachine.states.ShooterNoTurnOff
import org.firstinspires.ftc.teamcode.statemachine.StateMachine

//import com.arcrobotics.ftclib.geometry.Pose2d
//import com.arcrobotics.ftclib.geometry.Pose2d

@Autonomous(name = "ShootCloseOdometry", group = "Autonomous")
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
         swap x and y (x is y and y is x) quote Sammy: "Blame GoBilda"
         */

        StateMachine(
            robot, 29.0, arrayOf(
                //approach hive
                ShooterNoTurnOff(0.9, 1.0),
                Shoot(0.9, 2.0),
                DriveWithOdometry(60.0, 0.0, 0.0),
                DriveWithOdometry(0.0, 60.0 + (60.0 * 0.5), 0.0),
                DriveWithOdometry(4 * 60.0, 60.0, 0.0),
                DriveWithOdometry(4 * 60.0, 2 * 60.0, 0.0),
            )
        ).runBlocking()


    }
}
