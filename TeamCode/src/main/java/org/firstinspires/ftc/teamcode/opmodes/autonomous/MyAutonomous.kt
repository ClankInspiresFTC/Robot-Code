package org.firstinspires.ftc.teamcode.opmodes.autonomous


import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import org.firstinspires.ftc.teamcode.Robot

//import com.arcrobotics.ftclib.geometry.Pose2d
//import com.arcrobotics.ftclib.geometry.Pose2d

@Autonomous(name = "MyAutonomous", group = "Autonomous")
class MyAutonomous : LinearOpMode() {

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


        robot.driveWithEncoders(Robot.CardinalDirection.FORWARD, 750, 5)
        //transfer intake function

        robot.driveWithEncoders(Robot.CardinalDirection.LEFT, 1000, 5)
        robot.driveWithEncoders(Robot.CardinalDirection.FORWARD, 3000, 5)
        robot.driveWithEncoders(Robot.CardinalDirection.LEFT, 1000, 5)
        robot.turnWithGyroscope(180.0, 5)
        robot.driveWithEncoders(Robot.CardinalDirection.BACKWARD, 1000, 5)
        robot.shootForTime(0.68, 1, 2)






    }
}
