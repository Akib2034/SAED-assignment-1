package edu.curtin.saed.assignment1;

/**
 * Class to hold the configuration for the simulation.
 */
public class SimulationConfig {
    public final double mapWidth;
    public final double mapHeight;
    public final int numAirports;
    public final int planesPerAirport;
    public final double planeSpeed;

    public SimulationConfig(double mapWidth, double mapHeight,
                            int numAirports, int planesPerAirport, double planeSpeed) {
        if (mapWidth <= 0 || mapHeight <= 0
                || numAirports < 2 || planesPerAirport < 1
                || planeSpeed <= 0) {
            throw new IllegalArgumentException("Invalid simulation parameters.");
        }
        this.mapWidth = mapWidth;
        this.mapHeight = mapHeight;
        this.numAirports = numAirports;
        this.planesPerAirport = planesPerAirport;
        this.planeSpeed = planeSpeed;
    }

    // Default configuration according to assignment specificaation
    public static SimulationConfig defaultConfig() {
        return new SimulationConfig(12.0, 12.0, 10, 10, 1.2);
    }
}
