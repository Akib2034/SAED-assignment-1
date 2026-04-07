package edu.curtin.saed.assignment1;

import javax.swing.*;
import java.awt.Image;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;

/**
 * Represents an airport on the grid.
 * Keeps track of docked planes and allows launching flights.
 */
public class Airport {
    private final String name;
    private final double x;
    private final double y;
    private final List<Plane> dockedPlanes = new ArrayList<>();
    private final GridAreaIcon icon;

    public Airport(String name, double x, double y, GridArea area) {
        this.name = name;
        this.x = x;
        this.y = y;

        Image airportImage = new ImageIcon(
                getClass().getResource("/airport.png")).getImage();
        this.icon = new GridAreaIcon(x, y, 0, 1.0, airportImage, name);
        this.icon.setShown(true);
        area.getIcons().add(this.icon);
    }

    public String getName() { return name; }
    public double getX() { return x; }
    public double getY() { return y; }

    // addition/removal of docked planes
    public void addPlane(Plane plane) {
        synchronized (dockedPlanes) {
            dockedPlanes.add(plane);
        }
    }

    public void removePlane(Plane plane) {
        synchronized (dockedPlanes) {
            dockedPlanes.remove(plane);
        }
    }

    // Launches a flight 
     
    public void launchFlight(Plane plane, Airport dest,
                            StatsTracker stats, JTextArea textArea,
                            ExecutorService executor, JLabel statusLabel) {
        int srcIndex = extractAirportIndex();
        int planeIndex = plane.getId();

        FlightTask task = new FlightTask(
                plane, this, dest, stats, textArea, srcIndex, planeIndex, statusLabel);

        executor.submit(task);
    }

    // Extracts airport index from name 
     
    private int extractAirportIndex() {
        try {
            return Integer.parseInt(name.substring(1));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
