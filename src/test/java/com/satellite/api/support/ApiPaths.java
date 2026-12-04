package com.satellite.api.support;

public final class ApiPaths {

    public static final String CONSTELLATIONS = "/api/constellations";
    public static final String CONSTELLATION_BY_NAME = "/api/constellations/{constellationName}";
    public static final String OVERVIEW = "/api/overview";
    public static final String ADD_SATELLITES = "/api/add-satellites";
    public static final String MISSIONS = "/api/missions";
    public static final String ACTIVATE_SATELLITE =
            "/api/constellations/{constellationName}/satellites/{satelliteName}/activate";
    public static final String DEACTIVATE_SATELLITE =
            "/api/constellations/{constellationName}/satellites/{satelliteName}/deactivate";
    public static final String PHOTO =
            "/api/constellations/{constellationName}/satellites/{satelliteName}/photo";
    public static final String SEND_DATA =
            "/api/constellations/{constellationName}/satellites/{satelliteName}/send-data";

    public static final String CRUD_CONSTELLATIONS = "/api/crud/constellations";
    public static final String CRUD_CONSTELLATION_BY_NAME = "/api/crud/constellations/{name}";
    public static final String CRUD_SATELLITES = "/api/crud/satellites";
    public static final String CRUD_SATELLITE_BY_ID = "/api/crud/satellites/{id}";
    public static final String CRUD_SATELLITES_BY_CONSTELLATION =
            "/api/crud/satellites/by-constellation/{constellationName}";
    public static final String CRUD_ENERGY_BY_ID = "/api/crud/energy-systems/{id}";
    public static final String CRUD_STATE_BY_ID = "/api/crud/satellite-states/{id}";

    public static final String REMOTE_OVERVIEW = "/api/remote/overview";
    public static final String KNOWN_SATELLITES = "/api/telemetry/known-satellites";

    // Seed data created by the server on first start (read-only use in tests).
    public static final String SEED_CONSTELLATION = "RU Basic";
    public static final String SEED_IMAGING_SATELLITE = "Imager-1";
    public static final String SEED_COMMUNICATION_SATELLITE = "Comm-1";

    private ApiPaths() {
    }
}
