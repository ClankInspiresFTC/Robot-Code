package org.firstinspires.ftc.teamcode


import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.util.ElapsedTime
//import com.arcrobotics.ftclib.geometry.Pose2d
//import com.arcrobotics.ftclib.geometry.Pose2d

import kotlin.math.PI

@Autonomous(name = "MyAutonomous", group = "Autonomous")
class MyAutonomous : LinearOpMode() {

    override fun runOpMode() {
        val opModeIsActiveFn = { opModeIsActive() }
        val robot = Robot(hardwareMap, opModeIsActiveFn, telemetry)
        val runtime = ElapsedTime()

        telemetry.addLine("Initialized - waiting for start")
        telemetry.update()

        waitForStart()
        runtime.reset()

        if (isStopRequested) {
            return
        }

        robot.driveForwardWithEncoders(1000, runtime, 5)
        robot.turnWithGyroscope(90.0, runtime, 5)
        robot.driveForwardWithEncoders(1000, runtime, 5)
        robot.turnWithGyroscope(180.0, runtime, 5)
        robot.

        telemetry.addData("Runtime", "%.2f s", runtime.seconds())
        telemetry.update()
    }
}
