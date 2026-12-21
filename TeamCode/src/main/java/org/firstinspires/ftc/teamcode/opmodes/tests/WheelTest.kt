package org.firstinspires.ftc.teamcode.opmodes.tests


import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.util.ElapsedTime
import org.firstinspires.ftc.teamcode.Robot

//import com.arcrobotics.ftclib.geometry.Pose2d
//import com.arcrobotics.ftclib.geometry.Pose2d

@Autonomous(name = "WheelTest", group = "Autonomous")
class WheelTest : LinearOpMode() {

    override fun runOpMode() {
        val opModeIsActiveFn = { opModeIsActive() }
        val robot = Robot(hardwareMap, opModeIsActiveFn, telemetry)


        telemetry.addLine("Initialized - waiting for start")
        telemetry.update()

        waitForStart()

        if (isStopRequested) {
            return
        }

        val runtime = ElapsedTime();
        runtime.reset()
        while(runtime.seconds() < 3){
            robot.frontRight.power = 1.0;
            telemetry.addLine("Front Right")
            telemetry.update()
        }
        runtime.reset()

        while(runtime.seconds() < 3){
            robot.frontLeft.power = 1.0;
            telemetry.addLine("Front Left")
            telemetry.update()
        }
        runtime.reset()

        while(runtime.seconds() < 3){
            robot.backRight.power = 1.0;
            telemetry.addLine("Back Right")
            telemetry.update()
        }
        runtime.reset()

        while(runtime.seconds() < 3){
            robot.backLeft.power = 1.0;
            telemetry.addLine("Back Left")
            telemetry.update()
        }
    }
}
