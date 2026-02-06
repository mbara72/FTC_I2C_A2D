package org.firstinspires.ftc.teamcode.opmodes;


import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.I2cAddr;
import com.qualcomm.robotcore.hardware.I2cDeviceSynch;
//import com.qualcomm.robotcore.hardware.I2cDeviceSynchImpl;

@TeleOp(name = "ADS1115 Test", group = "Sensor")
public class ADS1115Test extends LinearOpMode {

    private I2cDeviceSynch ads;

    // ADS1115 Registers
    private static final int REG_CONVERSION = 0x00;
    private static final int REG_CONFIG = 0x01;

    @Override
    public void runOpMode() {

        // 1️⃣  Map the I2C device
        ads = hardwareMap.i2cDeviceSynch.get("ads1115");
        ads.setI2cAddress(I2cAddr.create7bit(0x48));  // adjust if needed
        ads.engage();

        // 2️⃣  Example configuration: single-shot read, AIN0, gain ±4.096 V, 128 SPS
        int config = 0;
        config |= 0x8000;  // OS bit = start conversion
        config |= 0x4000;  // MUX = AIN0 vs GND
        config |= 0x0200;  // PGA = ±4.096 V
        config |= 0x0100;  // MODE = single-shot
        config |= 0x0080;  // Data rate = 128 SPS
        config |= 0x0003;  // Comparator disabled

        byte[] configBytes = new byte[] {
                (byte) ((config >> 8) & 0xFF),
                (byte) (config & 0xFF)
        };

        waitForStart();

        while (opModeIsActive()) {
            // Start a new conversion
            ads.write(REG_CONFIG, configBytes);

            // Small wait for conversion (~8 ms at 128 SPS)
            sleep(10);

            // Read two bytes from conversion register
            byte[] data = ads.read(REG_CONVERSION, 2);
            int raw = ((data[0] & 0xFF) << 8) | (data[1] & 0xFF);
            if (raw > 0x7FFF) raw -= 0x10000; // signed 16-bit

            // Convert to volts (based on ±4.096 V range)
            double volts = raw * 4.096 / 32768.0;

            telemetry.addData("Raw", raw);
            telemetry.addData("Voltage", "%.4f V", volts);
            telemetry.update();

            sleep(500);
        }

        ads.close();
    }
}
