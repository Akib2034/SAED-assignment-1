package edu.curtin.saed.assignment1;

import javax.swing.*;

/**
 * Represents a single plane flight task.
 * Handles movement of a plane from source to destination and updates stats & GUI.
 */
public class FlightTask implements Runnable
{
    private final Plane plane;
    private final Airport src;
    private final Airport dest;
    private final StatsTracker stats;
    private final JTextArea textArea;
    private final int srcIndex;
    private final int planeIndex;
    private final JLabel statusLabel;

    public FlightTask(Plane plane, Airport src, Airport dest,
                      StatsTracker stats, JTextArea textArea,
                      int srcIndex, int planeIndex, JLabel statusLabel)
    {
        this.plane = plane;
        this.src = src;
        this.dest = dest;
        this.stats = stats;
        this.textArea = textArea;
        this.srcIndex = srcIndex;
        this.planeIndex = planeIndex;
        this.statusLabel = statusLabel;
    }

    @Override
    public void run()
    {
        plane.setInFlight(true); // mark plane as airborne

        GridAreaIcon icon = plane.getIcon();

        // GUI update for departure
        SwingUtilities.invokeLater(() -> {
            icon.setShown(true);
            if (textArea != null)
            {
                textArea.append(plane.getName() + " departing " + src.getName() + " -> " + dest.getName() + "\n");
            }
        });

        // Calculating the movement of the plane in grid
        double startX = src.getX();
        double startY = src.getY();
        double endX = dest.getX();
        double endY = dest.getY();
        double dx = endX - startX;
        double dy = endY - startY;
        double distance = Math.hypot(dx, dy);
        double duration = distance / plane.getSpeed();
        int steps = (int)(duration * 20); // updating 20 times per second
        int delay = 50; 

        try
        {
            // Moving Plane
            for (int i = 1; i <= steps; i++)
            {
                final double fx = startX + dx * i / steps;
                final double fy = startY + dy * i / steps;
                SwingUtilities.invokeLater(() -> {
                    icon.setPosition(fx, fy);
                    icon.setShown(true);
                });
                Thread.sleep(delay);
            }

            // Plane arrived at destination
            plane.setCurrentAirport(dest);
            plane.setInFlight(false);
            stats.recordCompletion();
            updateStatus();

            //  GUI update after arrival
            SwingUtilities.invokeLater(() -> {
                icon.setPosition(dest.getX(), dest.getY());
                icon.setShown(true);
                if (textArea != null)
                {
                    textArea.append(plane.getName() + " arrived at " + dest.getName() + "\n");
                }
            });

            // Services the plane at the airport
            stats.serviceStarted();
            updateStatus();
            StandardPlaneServicing.service(srcIndex, planeIndex);
            stats.serviceFinished();
            updateStatus();
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
        }
    }

    // Updates the status label with current statistics.
    
    private void updateStatus()
    {
        SwingUtilities.invokeLater(() -> {
            if (statusLabel != null)
            {
                statusLabel.setText(
                        "In-flight: " + stats.getInFlight() +
                        " | In service: " + stats.getInService() +
                        " | Completed: " + stats.getCompleted()
                );
            }
        });
    }
}
