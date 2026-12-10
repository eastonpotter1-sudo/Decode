package biobuzz;/* Copyright (c) 2021 FIRST. All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted (subject to the limitations in the disclaimer below) provided that
 * the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice, this list
 * of conditions and the following disclaimer.
 *
 * Redistributions in binary form must reproduce the above copyright notice, this
 * list of conditions and the following disclaimer in the documentation and/or
 * other materials provided with the distribution.
 *
 * Neither the name of FIRST nor the names of its contributors may be used to endorse or
 * promote products derived from this software without specific prior written permission.
 *
 * NO EXPRESS OR IMPLIED LICENSES TO ANY PARTY'S PATENT RIGHTS ARE GRANTED BY THIS
 * LICENSE. THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
 * THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;


@TeleOp(name="biobuzz_teleOp``-", group="Linear OpMode")
public class biobuzz_teleOp extends LinearOpMode {

    // Declare OpMode members for each of the 4 motors.
    private ElapsedTime runtime = new ElapsedTime();
    private DcMotor frontLeftDrive = null;
    private DcMotor backLeftDrive = null;
    private DcMotor frontRightDrive = null;
    private DcMotor backRightDrive = null;
    private DcMotorEx shootingmotorbottom = null;
    private DcMotorEx shootingmotortop = null;
    private DcMotorEx intakemotor = null;
   private CRServo outakeservotop = null;
    private CRServo outakeservobottom = null;

    @Override
    public void runOpMode() {

        // Initialize the hardware variables. Note that the strings used here must correspond
        // to the names assigned during the robot configuration step on the DS or RC devices.
        frontLeftDrive = hardwareMap.get(DcMotor.class, "frontleft_drive");
        frontRightDrive = hardwareMap.get(DcMotor.class, "frontright_drive");
        backLeftDrive = hardwareMap.get(DcMotor.class, "backleft_drive");
        backRightDrive= hardwareMap.get(DcMotor.class, "backright_drive");
        shootingmotortop= hardwareMap.get(DcMotorEx.class, "shooting_motor_left");
        shootingmotorbottom= hardwareMap.get(DcMotorEx.class, "shooting_motor_right");
        intakemotor= hardwareMap.get(DcMotorEx.class, "intake_motor");
       outakeservotop = hardwareMap.get(CRServo.class, "outake_servo_top");
        outakeservobottom = hardwareMap.get(CRServo.class, "outake_servo_bottom");

        shootingmotorbottom.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        shootingmotortop.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        intakemotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        shootingmotorbottom.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shootingmotortop.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        intakemotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        frontLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        backLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        frontRightDrive.setDirection(DcMotor.Direction.REVERSE);
        backRightDrive.setDirection(DcMotor.Direction.REVERSE);

        shootingmotorbottom.setDirection(DcMotor.Direction.FORWARD);
        shootingmotortop.setDirection(DcMotor.Direction.REVERSE);
        intakemotor.setDirection(DcMotor.Direction.FORWARD);

        frontLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior. BRAKE);
        backLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior. BRAKE);

        shootingmotorbottom.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        shootingmotortop.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior. BRAKE);
        intakemotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior. BRAKE);

        // Wait for the game to start (driver presses START)
        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();
        runtime.reset();

        // run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {
            double max;
            double speed;

            if(gamepad1.right_trigger>0.1){
                speed=1;
            } else if (gamepad1.left_trigger>0.1) {
                speed=.25;
            } else speed=0.6;



            double axial = -gamepad1.left_stick_y *speed;  // Note: pushing stick forward gives negative value
            double lateral = gamepad1.left_stick_x *speed;
            double yaw = gamepad1.right_stick_x *speed;


            double frontLeftPower = axial + lateral + yaw;
            double frontRightPower = axial - lateral - yaw;
            double backLeftPower = axial - lateral + yaw;
            double backRightPower = axial + lateral - yaw;


            max = Math.max(Math.abs(frontLeftPower), Math.abs(frontRightPower));
            max = Math.max(max, Math.abs(backLeftPower));
            max = Math.max(max, Math.abs(backRightPower));

            if (max > 1.0) {
                frontLeftPower /= max;
                frontRightPower /= max;
                backLeftPower /= max;
                backRightPower /= max;
            }

            // Send calculated power to wheels
            frontLeftDrive.setPower(frontLeftPower);
            frontRightDrive.setPower(frontRightPower);
            backLeftDrive.setPower(backLeftPower);
            backRightDrive.setPower(backRightPower);

            int[] speedleftarray ={0, 50, 100, 150, 200, 250, 300, 350, 400, 450, 500, 550, 600, 650, 700, 750, 800, 850, 900, 950, 1000, 1050, 1100, 1150, 1200, 1250};
            int[] speedrightarray ={0, 50, 100, 150, 200, 250, 300, 350, 400, 450, 500, 550, 600, 650, 700, 750, 800, 850, 900, 950, 1000, 1050, 1100, 1150, 1200, 1250};

           int currentindexleft =0;
          int currentindexright =0;

            if (gamepad2.dpadUpWasPressed()) {
                currentindexleft++;
            } if (gamepad2.dpadDownWasPressed()) {
                currentindexleft--;
            } if (gamepad2.dpadLeftWasPressed()) {
                currentindexright++;
           } if (gamepad2.dpadRightWasPressed()) {
                currentindexright--;
            }else {
                return;
            }
            int speedleft =1000 + speedleftarray[currentindexleft];
            int speedright=1000 + speedrightarray[currentindexright];
//           1450 left, 1900 right

            // Show the elapsed game time and wheel power.
            telemetry.addData("Status", "Run Time: " + runtime.toString());
            telemetry.addData("Front left/Right", "%4.2f, %4.2f", frontLeftPower, frontRightPower);
            telemetry.addData("Back  left/Right", "%4.2f, %4.2f", backLeftPower, backRightPower);
            telemetry.addData("Encoder: FL", frontLeftDrive.getCurrentPosition());
            telemetry.addData("Encoder: FR", frontRightDrive.getCurrentPosition());
            telemetry.addData("Encoder: BL", backLeftDrive.getCurrentPosition());
            telemetry.addData("Encoder: BL", backRightDrive.getCurrentPosition());
            telemetry.addData("Shooting Velocity Left (pollen):",speedleft);
            telemetry.addData("Shooting Velocity Right (nectar):",speedright);
            telemetry.update();


            if (gamepad2.right_trigger > .05) {
                shootingmotorbottom.setVelocity(speedleft);
            } else {shootingmotorbottom.setVelocity(0);}

            if (gamepad2.left_trigger > .05) {
                shootingmotortop.setVelocity(speedright);
            } else {shootingmotortop.setVelocity(0);}


            if (gamepad2.left_stick_y > .3){
                intakemotor.setDirection(DcMotorSimple.Direction.FORWARD);
                intakemotor.setVelocity(-1000);

            } else if (gamepad2.left_stick_y < -.3) {
                intakemotor.setDirection(DcMotorSimple.Direction.REVERSE);
                intakemotor.setVelocity(-1000);
            } else {
                intakemotor.setPower(0);
            }


            if (gamepad2.right_stick_y> 0.3) {
                outakeservotop.setPower(1);
            } else if (gamepad2.right_stick_y< -0.3) {
                outakeservobottom.setPower(1);
            } else {
                outakeservotop.setPower(0);
                outakeservobottom.setPower(0);
            }

    }}}
