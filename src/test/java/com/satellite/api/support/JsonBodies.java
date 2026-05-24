package com.satellite.api.support;

public final class JsonBodies {

    private JsonBodies() {
    }

    public static String createConstellation(String constellationName) {
        return """
                {
                  "constellationName": "%s"
                }
                """.formatted(constellationName);
    }

    public static String renameConstellation(String newName) {
        return """
                {
                  "newName": "%s"
                }
                """.formatted(newName);
    }

    public static String addSatelliteImaging(String constellationName, String satelliteName) {
        return """
                {
                  "constellationName": "%s",
                  "satelliteParam": {
                    "type": "IMAGE",
                    "name": "%s",
                    "batteryLevel": 0.9,
                    "resolution": 2.0
                  }
                }
                """.formatted(constellationName, satelliteName);
    }

    public static String addSatelliteCommunication(String constellationName, String satelliteName) {
        return """
                {
                  "constellationName": "%s",
                  "satelliteParam": {
                    "type": "COMMUNICATION",
                    "name": "%s",
                    "batteryLevel": 0.85,
                    "bandwidth": 500.0
                  }
                }
                """.formatted(constellationName, satelliteName);
    }

    public static String constellationMission(String constellationName) {
        return """
                {
                  "targetType": "CONSTELLATION",
                  "constellationName": "%s",
                  "satelliteName": null
                }
                """.formatted(constellationName);
    }

    public static String updateBattery(double batteryLevel) {
        return """
                {
                  "batteryLevel": %s
                }
                """.formatted(batteryLevel);
    }

    public static String updateSatelliteState(boolean active) {
        return """
                {
                  "active": %s
                }
                """.formatted(active);
    }
}
