package com.iot.aqua.simulator.model;

import java.util.ArrayList;
import java.util.List;

public final class DeviceCatalog {

    private DeviceCatalog() {
    }

    public static List<SimulatedDevice> createDefaultCatalog() {
        List<SimulatedDevice> devices = new ArrayList<>();
        for (int areaIndex = 1; areaIndex <= 3; areaIndex++) {
            String areaCode = "AREA-%02d".formatted(areaIndex);
            for (int pondIndex = 1; pondIndex <= 2; pondIndex++) {
                int globalPondIndex = (areaIndex - 1) * 2 + pondIndex;
                String pondCode = "POND-%02d".formatted(globalPondIndex);
                devices.add(new SimulatedDevice(areaCode, pondCode, "DEV-DO-%02d".formatted(globalPondIndex), areaCode + pondCode + "溶氧传感器", "SENSOR", "DISSOLVED_OXYGEN"));
                devices.add(new SimulatedDevice(areaCode, pondCode, "DEV-PH-%02d".formatted(globalPondIndex), areaCode + pondCode + "PH传感器", "SENSOR", "PH"));
                devices.add(new SimulatedDevice(areaCode, pondCode, "DEV-TEMP-%02d".formatted(globalPondIndex), areaCode + pondCode + "水温传感器", "SENSOR", "WATER_TEMPERATURE"));
                devices.add(new SimulatedDevice(areaCode, pondCode, "DEV-AER-%02d".formatted(globalPondIndex), areaCode + pondCode + "增氧机", "ACTUATOR", "AERATOR"));
                devices.add(new SimulatedDevice(areaCode, pondCode, "DEV-FEED-%02d".formatted(globalPondIndex), areaCode + pondCode + "投饵机", "ACTUATOR", "FEEDER"));
                devices.add(new SimulatedDevice(areaCode, pondCode, "DEV-PUMP-%02d".formatted(globalPondIndex), areaCode + pondCode + "水泵", "ACTUATOR", "WATER_PUMP"));
            }
        }
        return devices;
    }
}
