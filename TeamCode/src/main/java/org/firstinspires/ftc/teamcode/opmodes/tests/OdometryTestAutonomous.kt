package org.firstinspires.ftc.teamcode.opmodes.tests


import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import org.firstinspires.ftc.teamcode.Robot

//import com.arcrobotics.ftclib.geometry.Pose2d
//import com.arcrobotics.ftclib.geometry.Pose2d

@Autonomous(name = "OdometryTest", group = "Autonomous")
class OdometryTestAutonomous : LinearOpMode() {

    override fun runOpMode() {
        val opModeIsActiveFn = { opModeIsActive() }
        val robot = Robot(hardwareMap, opModeIsActiveFn, telemetry)


        telemetry.addLine("Initialized - waiting for start")
        telemetry.update()

        waitForStart()

        if (isStopRequested) {
            return
        }

        robot.odometryTelemetry()
    }
}
