package org.gentrifiedApps.gentrifiedAppsUtil.config;

import android.os.Environment;

import org.firstinspires.ftc.robotcore.internal.opmode.OpModeMeta;
import org.gentrifiedApps.gentrifiedAppsUtil.classes.Scribe;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * This class is used to create a configuration file for the robot controller
 */
public class ConfigMaker {

    public OpModeMeta metaData() {
        return new OpModeMeta.Builder()
                .setName("Config_" + name)
                .setGroup("config")
                .setFlavor(OpModeMeta.Flavor.TELEOP)
                .build();
    }

    final String name;
    /**
     * Adds a module to the configuration, **DO NOT add a Control Hub**
     *
     * @param type
     * @param name
     */
    private boolean added = false;
    private boolean hasBeenBuilt = false;
    private String XML = "";
    private String CHUB = "     <LynxModule name=\"Control Hub\" port=\"173\">\n";
    private String EHub = "";
    private String WC = "";

    /**
     * Creates a new ConfigMaker
     *
     * @param configName The name of the configuration file
     */
    public ConfigMaker(String configName) {
        name = configName;
    }

    String getXML() {
        return XML;
    }

    /**
     * Adds a device to the configuration
     *
     * @param name       The name of the device
     * @param moduleType The type of module the device is connected to
     * @param type       The type of device
     * @param port       The port the device is connected to
     */
    public ConfigMaker addDevice(String name, ModuleType moduleType, DeviceType type, int port) {
        if (port > 10) {
            throw new IllegalArgumentException("Device port must be less than 10");
        } else if (port < 0) {
            throw new IllegalArgumentException("Device port must be greater than 0");
        }
        String typeName;
        if (type == DeviceType.REV_INTERNAL_BNO055_IMU) {
            typeName = "LynxEmbeddedIMU";
        } else if (type == DeviceType.REV_INTERNAL_BHI260_IMU) {
            typeName = "ControlHubImuBHI260AP";
        } else {
            typeName = type.toString();
        }
        String s = String.format("         <%s name=\"%s\" port=\"%s\"/>\n", typeName, name, port);
        if (type == DeviceType.RevColorSensorV3 || type == DeviceType.RevExternalImu || type == DeviceType.AdafruitBNO055IMU || type == DeviceType.HuskyLens || type == DeviceType.SparkFunOTOS) {
            s += "bus=\"undefined\"";
        }
        if (moduleType == ModuleType.CONTROL_HUB) {
            CHUB += s;
        } else if (moduleType == ModuleType.EXPANSION_HUB) {
            EHub += s;
        }
        return this;
    }

    public ConfigMaker addCustom(String XMLTag, String name, ModuleType moduleType, String port) {
        if (port == null) {
            throw new IllegalArgumentException("Port must not be null");
        }
        String s = String.format("         <%s name=\"%s\" port=\"%s\"/>\n", XMLTag, name, port);
        if (moduleType == ModuleType.CONTROL_HUB) {
            CHUB += s;
        } else if (moduleType == ModuleType.EXPANSION_HUB) {
            EHub += s;
        }
        return this;
    }

    public ConfigMaker addModule(ModuleType type, String name, int port) {

        if (type == ModuleType.EXPANSION_HUB && !added) {
            EHub = String.format("      <LynxModule name=\"%s\" port=\"%s\">\n", name, port);
            added = true;
        }
        return this;
    }

    /**
     * Adds a camera to the configuration
     *
     * @param name         The name of the camera
     * @param serialNumber The serial number of the camera
     */
    public ConfigMaker addCamera(String name, String serialNumber) {
        WC += String.format("<Webcam name=\"%s\" serialNumber=\"%s\" />\n", name, serialNumber);
        return this;
    }

    public ConfigMaker addCamera_detectSN() {
        String filePath = String.format("%s/FIRST/scan.xml", Environment.getExternalStorageDirectory().getAbsolutePath());
        File file = new File(filePath);
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("Webcam")) {
                        Matcher matcher = Pattern.compile("serialNumber=\"([^\"]*)\"").matcher(line);
                        Matcher matcher2 = Pattern.compile("Webcam name=\"([^\"]*)\"").matcher(line);
                        if (matcher.find() && matcher2.find()) {
                            return addCamera(matcher2.group(1), matcher.group(1));
                        }
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        Scribe.getInstance().logError("No scan.xml found");
        return this;
    }

    public ConfigMaker addModule_detect() {
        String filePath = String.format("%s/FIRST/scan.xml", Environment.getExternalStorageDirectory().getAbsolutePath());
        File file = new File(filePath);
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("LynxModule") && line.contains("Expansion Hub")) {
                        Matcher portMatcher = Pattern.compile("port=\"([^\"]*)\"").matcher(line);
                        Matcher nameMatcher = Pattern.compile("LynxModule name=\"([^\"]*)\"").matcher(line);
                        if (portMatcher.find() && nameMatcher.find()) {
                            return addModule(ModuleType.EXPANSION_HUB, nameMatcher.group(1), Integer.parseInt(portMatcher.group(1)));
                        }
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            Scribe.getInstance().logError("No scan.xml found");
        }
        return this;
    }

    public ConfigMaker addLL_detect() {
        String filePath = String.format("%s/FIRST/scan.xml", Environment.getExternalStorageDirectory().getAbsolutePath());
        File file = new File(filePath);
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("EthernetDevice")) {
                        Matcher nameMatcher = Pattern.compile("name=\"([^\"]*)\"").matcher(line);
                        Matcher serialMatcher = Pattern.compile("serialNumber=\"([^\"]*)\"").matcher(line);
                        Matcher portMatcher = Pattern.compile("port=\"([^\"]*)\"").matcher(line);
                        Matcher ipMatcher = Pattern.compile("ipAddress=\"([^\"]*)\"").matcher(line);

                        if (nameMatcher.find() && serialMatcher.find() && portMatcher.find() && ipMatcher.find()) {
                            WC += String.format("    <EthernetDevice name=\"%s\" serialNumber=\"%s\" port=\"%s\" ipAddress=\"%s\" />\n",
                                    nameMatcher.group(1), serialMatcher.group(1), portMatcher.group(1), ipMatcher.group(1));
                            return this;
                        }
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            Scribe.getInstance().logError("No scan.xml found");
        }
        return this;
    }

    public ConfigMaker addIMU_detect(ModuleType moduleType) {
        String filePath = String.format("%s/FIRST/scan.xml", Environment.getExternalStorageDirectory().getAbsolutePath());
        File file = new File(filePath);
        if (file.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("LynxEmbeddedIMU") || line.contains("ControlHubImuBHI260AP")) {
                        DeviceType type = line.contains("LynxEmbeddedIMU") ? DeviceType.REV_INTERNAL_BNO055_IMU : DeviceType.REV_INTERNAL_BHI260_IMU;
                        Matcher portMatcher = Pattern.compile("port=\"([^\"]*)\"").matcher(line);
                        Matcher nameMatcher = Pattern.compile("name=\"([^\"]*)\"").matcher(line);
                        if (portMatcher.find() && nameMatcher.find()) {
                            return addDevice(nameMatcher.group(1), moduleType, type, Integer.parseInt(portMatcher.group(1)));
                        }
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            Scribe.getInstance().logError("No scan.xml found");
        }
        return this;
    }

    public ConfigMaker addMotor(String name, ModuleType moduleType, MotorType type, int port) {
        if (port > 3) {
            throw new IllegalArgumentException("Motor port must be less than 3");
        } else if (port < 0) {
            throw new IllegalArgumentException("Motor port must be greater than 0");
        }
        String typeName;
        if (type == MotorType.NeveRest3_7v1Gearmotor) {
            typeName = "NeveRest3.7v1Gearmotor";
        } else {
            typeName = type.toString();
        }
        if (moduleType == ModuleType.CONTROL_HUB) {
            CHUB += String.format("         <%s name=\"%s\" port=\"%s\"/>\n", typeName, name, port);
        } else if (moduleType == ModuleType.EXPANSION_HUB) {
            EHub += String.format("        <%s name=\"%s\" port=\"%s\"/>\n", typeName, name, port);
        }
        return this;
    }

    /**
     * Builds the configuration file
     */
    public ConfigMaker build() {
        hasBeenBuilt = true;
        if (!EHub.equals("")) {
            EHub += "       </LynxModule>\n";
        }

        XML = "<Robot type=\"FirstInspires-FTC\">\n" +
                "    <LynxUsbDevice name=\"Control Hub Portal\" serialNumber=\"(embedded)\" parentModuleAddress=\"173\">\n" +
                CHUB +
                "       </LynxModule>\n" +
                EHub +
                "    </LynxUsbDevice>\n" +
                WC +
                "</Robot>";
//        System.out.println(XML);
        return this;
    }

    /**
     * Writes the configuration file
     */
    public void run() {
        if (!hasBeenBuilt) {
            build();
        }
        String filePath = String.format("%s/FIRST/%s.xml", Environment.getExternalStorageDirectory().getAbsolutePath(), name);
        try {
            File file = new File(filePath);
            file.getParentFile().mkdirs();
            if (file.exists()) {
                file.delete();
            }
            file.createNewFile();
            FileWriter writer = new FileWriter(file);
            writer.write(XML);
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public enum ModuleType {
        CONTROL_HUB,
        EXPANSION_HUB
    }

    public enum DeviceType {
        AnalogInput,
        ContinuousRotationServo,
        Servo,
        RevSPARKMini,
        RevBlinkinLedDriver,
        AdafruitBNO055IMU,
        HuskyLens,
        OctoQuadFTC,
        REV_VL53L0X_RANGE_SENSOR,
        RevExternalImu,
        RevColorSensorV3,
        QWIIC_LED_STICK,
        SparkFunOTOS,
        RevTouchSensor,
        Led,
        DigitalDevice,
        OpticalDistanceSensor,
        ModernRoboticsAnalogTouchSensor,
        REV_INTERNAL_BNO055_IMU,
        REV_INTERNAL_BHI260_IMU,
    }

    public enum MotorType {
        goBILDA5201SeriesMotor,
        goBILDA5202SeriesMotor,
        Matrix12vMotor,
        NeveRest3_7v1Gearmotor,
        NeveRest20Gearmotor,
        NeveRest40Gearmotor,
        NeveRest60Gearmotor,
        RevRobotics20HDHexMotor,
        RevRobotics40HDHexMotor,
        RevRoboticsCoreHexMotor,
        RevRoboticsUltraplanetaryHDHexMotor,
        TetrixMotor,
        Motor
    }
}
