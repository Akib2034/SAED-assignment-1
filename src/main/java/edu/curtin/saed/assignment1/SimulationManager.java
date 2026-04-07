package edu.curtin.saed.assignment1;

import javax.swing.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.*;

/**
 * Manages the entire simulation:
 * creates airports and planes
 * generates and handles flight requests
 * tracks statistics
 * coordinates threads for flight tasks
 */
public class SimulationManager {
    private final List<Airport> airports = new ArrayList<>();
    private final List<Plane> planes = new ArrayList<>();
    private final StatsTracker stats = new StatsTracker();

    // Queue of flight requests, used to communicate between request generators and dispatcher
    private final BlockingQueue<FlightRequest> queue = new ArrayBlockingQueue<>(100);

    // Thread pool for executing FlightTask instances concurrently
    private final ExecutorService flightExecutor = Executors.newCachedThreadPool();

    // Holds request generators for each airport
    private final List<StandardFlightRequests> requestGenerators = new ArrayList<>();
    private final Random rand = new Random();

    private JTextArea textArea; 
    private FlightDispatcher dispatcher; // central dispatcher thread
    private volatile boolean shutdown = false; // flag to stop the simulation

    public SimulationManager(GridArea area, SimulationConfig config) {
        createAirports(area, config);
        createPlanes(area, config);
    }

    // Randomly creates airports within the grid with minimum distance and overlapping 
    
    private void createAirports(GridArea area, SimulationConfig config) {
        final double minDistance = 1.0;

        for (int i = 0; i < config.numAirports; i++) {
            double x, y;
            boolean valid;
            int attempts = 0;

            do {
                x = minDistance + rand.nextDouble() * (config.mapWidth - 2 * minDistance);
                y = minDistance + rand.nextDouble() * (config.mapHeight - 2 * minDistance);

                valid = true;

                // Check distance from existing airports
                for (Airport existing : airports) {
                    double dx = x - existing.getX();
                    double dy = y - existing.getY();
                    double distance = Math.hypot(dx, dy);

                    if (distance < minDistance) {
                        valid = false;
                        break;
                    }
                }

                if (++attempts > 100) {
                    valid = true; // fallback incase of infinite loop
                }
            } while (!valid);

            airports.add(new Airport("A" + (i + 1), x, y, area));
        }
    }

    // Creates planes and assigns them to airports.
     
    private void createPlanes(GridArea area, SimulationConfig config) {
        int planeId = 1;
        for (Airport airport : airports) {
            for (int j = 0; j < config.planesPerAirport; j++) {
                planes.add(new Plane(planeId++, airport, area, config.planeSpeed));
            }
        }
    }

    public void setTextArea(JTextArea textArea) {
        this.textArea = textArea;
    }

    /**
     * Starts the simulation:
     * - starts request generators for each airport
     * - starts the dispatcher thread
     */
    public void startSimulation(JLabel statusText) {
        shutdown = false;
        statusText.setText("Simulation running...");

        
        for (int i = 0; i < airports.size(); i++) {
            final int airportIndex = i;
            StandardFlightRequests generator = new StandardFlightRequests(airports.size(), airportIndex);
            requestGenerators.add(generator);

            // Thread to generate flight requests automatically from starter code
            new Thread(() -> {
                try { generator.go(); }
                catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }).start();

            // Thread to listen for requests and put them in the queue
            new Thread(() -> listenForRequests(generator, airportIndex)).start();
        }

        // Consumes requests and submits them to threadpool
        dispatcher = new FlightDispatcher(queue, airports, planes, stats, textArea, statusText, flightExecutor);
        new Thread(dispatcher).start();
    }

    // Listens for flight requests and adds them to the queue.
     
    private void listenForRequests(StandardFlightRequests generator, int srcIndex) {
        try (BufferedReader reader = generator.getBufferedReader()) {
            String line;
            while (!shutdown && (line = reader.readLine()) != null) {
                int destIndex = Integer.parseInt(line.trim());
                queue.put(new FlightRequest(srcIndex, destIndex));
            }
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // Stops the simulation,dispatcher and shuts down executor and clears the queue
     
    public void stopSimulation(JLabel statusText) {
        shutdown = true;
        flightExecutor.shutdownNow();
        queue.clear();
        if (dispatcher != null) {
            dispatcher.stop();
        }
        statusText.setText("Simulation stopped. Flights: " + stats.getFlights() +
                ", Completed: " + stats.getCompleted());
    }

    public List<Airport> getAirports() { 
        return airports;
    }
    public List<Plane> getPlanes() { 
        return planes; 
    }

    
    // Represents a single flight request from source airport to destination airport.
     
    public record FlightRequest(int srcIndex, int destIndex) {}
}
