package edu.curtin.saed.assignment1;

import java.awt.Image;
import javax.swing.ImageIcon;

/**
 * Represents a plane in the simulation.
 * Holds its current position, speed, flight state, and icon for GUI.
 */
public class Plane {
    private final int id;
    private final String name;
    private Airport currentAirport;
    private final GridAreaIcon icon;
    private boolean inFlight;
    private final double speed;

    public Plane(int id, Airport airport, GridArea area, double speed) {
        this.id = id;
        this.name = "Plane-" + id;
        this.currentAirport = airport;
        this.speed = speed;

        Image planeImage = new ImageIcon(getClass().getResource("/plane.png")).getImage();
        this.icon = new GridAreaIcon(airport.getX(), airport.getY(), 0, 1.0, planeImage, name);
        this.icon.setShown(false); // planes are not shown before starting the simulation
        area.getIcons().add(this.icon);
    }

    public int getId() {
        return id; 
    }
    public String getName() {
        return name;
    }
    public Airport getCurrentAirport() { 
        return currentAirport; 
    }
    public void setCurrentAirport(Airport airport) {
        this.currentAirport = airport;
    }
    public GridAreaIcon getIcon() {
        return icon;
    }
    public double getSpeed() { 
        return speed; 
    }

    // Checking if the plane is currently flying or not
     
    public boolean isInFlight() {
        synchronized(this) {
            return inFlight;
        }
    }

    // Setter for flight status(if plane is airborne or not)
     
    public void setInFlight(boolean inFlight) {
        synchronized(this) {
            this.inFlight = inFlight;
        }
    }
}
