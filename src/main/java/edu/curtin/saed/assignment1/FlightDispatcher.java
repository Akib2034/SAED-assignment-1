package edu.curtin.saed.assignment1;

import javax.swing.*;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;

/**
 * Consumes flight requests from the BlockingQueue.
 * Assigns planes to requests and submits FlightTask to the threadpool.
 */
public class FlightDispatcher implements Runnable {
    private final BlockingQueue<SimulationManager.FlightRequest> queue;
    private final List<Airport> airports;
    private final List<Plane> planes;
    private final StatsTracker stats;
    private final JTextArea textArea;
    private final JLabel statusLabel;
    private final ExecutorService flightExecutor;

    private volatile boolean shutdown = false;

    public FlightDispatcher(BlockingQueue<SimulationManager.FlightRequest> queue,
                            List<Airport> airports,
                            List<Plane> planes,
                            StatsTracker stats,
                            JTextArea textArea,
                            JLabel statusLabel,
                            ExecutorService flightExecutor) {
        this.queue = queue;
        this.airports = airports;
        this.planes = planes;
        this.stats = stats;
        this.textArea = textArea;
        this.statusLabel = statusLabel;
        this.flightExecutor = flightExecutor;
    }

    @Override
    public void run() {
        try {
            while (!shutdown) {
                // Take next flight request 
                var req = queue.take();
                Airport src = airports.get(req.srcIndex());
                Airport dest = airports.get(req.destIndex());

                // Find available plane at source airport
                Plane plane = findAvailablePlane(src);
                if (plane != null) {
                    stats.recordFlight();
                    

                    // Submit flight task to threadpool
                    try {
                        FlightTask task = new FlightTask(plane, src, dest, stats, textArea, req.srcIndex(), plane.getId(), statusLabel);
                        flightExecutor.submit(task);
                    } catch (RejectedExecutionException e) {
                        break;
                    }
                } else {
                    
                    queue.put(req);
                    Thread.sleep(200);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            flightExecutor.shutdownNow();
        }
    }

    //  Finds a plane that is not in-flight and is at the requested airport.
     
    private Plane findAvailablePlane(Airport airport) {
        for (Plane plane : planes) {
            if (!plane.isInFlight() && plane.getCurrentAirport().equals(airport)) {
                return plane;
            }
        }
        return null;
    }

    public void stop() {
        shutdown = true;
    }

    
}
