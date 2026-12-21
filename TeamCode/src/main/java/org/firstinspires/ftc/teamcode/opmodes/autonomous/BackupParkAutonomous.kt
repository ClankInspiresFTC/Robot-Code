package org.firstinspires.ftc.teamcode.opmodes.autonomous


import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import org.firstinspires.ftc.teamcode.Robot

//import com.arcrobotics.ftclib.geometry.Pose2d
//import com.arcrobotics.ftclib.geometry.Pose2d

@Autonomous(name = "BackupParkAutonomous", group = "Autonomous")
class BackupParkAutonomous : LinearOpMode() {

    override fun runOpMode() {
        val opModeIsActiveFn = { opModeIsActive() }
        val robot = Robot(hardwareMap, opModeIsActiveFn, telemetry)


        telemetry.addLine("Initialized - waiting for start")
        telemetry.update()

        waitForStart()

        if (isStopRequested) {
            return
        }

        //robot.driveWithEncoders(Robot.CardinalDirection.FORWARD, 1000, 5)
        //robot.turnWithGyroscope(90.0, 5)
        //robot.driveWithEncoders(Robot.CardinalDirection.FORWARD, 1000, 5)
        //robot.turnWithGyroscope(180.0, 5)
        //robot.shootForTime(1, 2)



        //goes from next to a pollen thing a bit forward then to the left as a backup option for automonomous

        robot.driveWithEncoders(Robot.CardinalDirection.FORWARD, 750, 5)
        robot.driveWithEncoders(Robot.CardinalDirection.RIGHT, 1000, 5)




    }
}
