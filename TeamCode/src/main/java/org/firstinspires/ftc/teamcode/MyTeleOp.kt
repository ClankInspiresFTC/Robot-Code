package org.firstinspires.ftc.teamcode

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.util.ElapsedTime
import org.firstinspires.ftc.robotcore.external.Telemetry
import kotlin.math.atan2
import kotlin.math.pow
import kotlin.math.sqrt

//import kotlin.math.PI
//import kotlin.math.atan2


@TeleOp(name = "ClankinspiresTeleOp", group = "TeleOp")
class MyTeleOp : LinearOpMode() {

    override fun runOpMode() {
        val opModeIsActiveFn = { opModeIsActive() }
        val robot = Robot(hardwareMap, opModeIsActiveFn, telemetry)

        // send telemetry to both the driver station and FTC Dashboard (192.168.43.1:8080/dash on a Control Hub)
        // monospace so the padded rows below line up into a label column and a value column
        telemetry.setDisplayFormat(Telemetry.DisplayFormat.MONOSPACE)

        telemetry.addLine("Initialized - waiting for start")
        telemetry.update()

        waitForStart()

        while (opModeIsActive()) {


            ///////////// DRIVE CODE!
            val direction = atan2(
                (-gamepad1.left_stick_y - gamepad2.left_stick_y).toDouble().coerceIn(-1.0, 1.0),
                (gamepad1.left_stick_x + gamepad2.left_stick_x).toDouble().coerceIn(-1.0, 1.0)
            );

            val speed = (sqrt(
                gamepad1.left_stick_y.toDouble().pow(2.0) + gamepad1.left_stick_x.toDouble()
                    .pow(2.0)
            ) + sqrt(
                gamepad2.left_stick_y.toDouble().pow(2.0) + gamepad2.left_stick_x.toDouble()
                    .pow(2.0)
            )).coerceIn(0.0, 1.0);

            val turnSpeed =
                (gamepad1.right_stick_x.toDouble() + gamepad2.right_stick_x.toDouble()).coerceIn(
                    -1.0,
                    1.0
                );

            robot.setDrive(direction, speed, turnSpeed);

            /////////// END OF DRIVE CODE!

            var biggerLT = 0.0;
            var biggerRT = 0.0;

            val lTrigger = gamepad1.left_trigger;
            val lTrigger2 = gamepad2.left_trigger;
            val rTrigger = gamepad1.right_trigger;
            val rTrigger2 = gamepad2.right_trigger;

            val yButton = gamepad1.y;
            val yButton2 = gamepad2.y;

            val xButton = gamepad1.x;
            val xButton2 = gamepad2.x;

            val aButton = gamepad1.a;
            val aButton2 = gamepad2.a;

            val bButton = gamepad1.b;
            val bButton2 = gamepad2.b;

            val rBumper = gamepad1.right_bumper;
            val rBumper2 = gamepad2.right_bumper;
            val lBumper = gamepad1.left_bumper;
            val lBumper2 = gamepad2.left_bumper;

            //////////////////// SHOOTER CODE / OUTTAKE CODE
            if (lTrigger.toDouble()>0 || lTrigger2.toDouble() > 0) {
                if (lTrigger.toDouble() > lTrigger2.toDouble()) {
                    biggerLT = lTrigger.toDouble();
                }
                if (lTrigger2.toDouble() > lTrigger.toDouble()) {
                    biggerLT = lTrigger2.toDouble();
                }
                robot.shootBalls(biggerLT);
            }else{
                robot.shootBalls(0.0);
            }

            //////////////////// INTAKE CODE
            if (!yButton || !yButton2) {
                if (rTrigger.toDouble()>0 || rTrigger2.toDouble() > 0) {
                    if (rTrigger.toDouble() > rTrigger2.toDouble()) {
                        biggerRT = rTrigger.toDouble();
                    }
                    if (rTrigger2.toDouble() > rTrigger.toDouble()) {
                        biggerRT = rTrigger2.toDouble();
                    }
                    robot.intakeTrigger(biggerRT);
                }else{
                    robot.intakeTrigger(0.0);
                }
            }else{
                robot.intakeReverseTrigger();
            }

            //////////////////// FLOWER INTAKE CODE
            if (xButton || xButton2) {
                robot.flower.position = 0.46;
            }
            if (aButton || aButton2) {
                robot.flower.position = 0.48;
            }
            if (yButton || yButton2) {
                robot.flower.position = 0.50;
            }
            if (bButton || bButton2) {
                robot.flower.position = 0.52;
            }


            telemetry.addData("position", robot.flower.position)
            telemetry.update()

            //////////////////// TRANSFER CODE
            if(lBumper || lBumper2){
                robot.transfer.power = 1.0;
            }
            else if(rBumper || rBumper2){
                robot.transfer.power=-1.0;
            }
            else{
                robot.transfer.power=0.0;
            }


        }

        robot.setDrive(0.0, 0.0, 0.0)
    }

    fun max(a: Double, b: Double): Double {
        var max = Double.MIN_VALUE
        if (a > b) {
            max = a
        }else if (b >= a) {
            max = b
        }
        return max
    }
}
