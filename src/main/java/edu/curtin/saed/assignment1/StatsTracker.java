package edu.curtin.saed.assignment1;

/**
 * Tracks the state of all planes in the simulation.
 * total flights dispatched, completed flights, planes currently in flight,
 * and planes currently being serviced.
 */
public class StatsTracker {
    private int flights;     // Total flights dispatched
    private int completed;   // Total flights completed
    private int inFlight;    // Number of planes currently flying
    private int inService;   // Number of planes currently  serviced

    private final Object lock = new Object(); 

    

    //n Record that a flight has started.
     
    public void recordFlight() {
        synchronized (lock) {
            flights++;
            inFlight++; 
        }
    }

    // Record that a flight has completed.
    
    public void recordCompletion() {
        synchronized (lock) {
            completed++;
            if (inFlight > 0) {
                inFlight--; 
            }
        }
    }

   

    // Record that a plane has started servicing.
   
    public void serviceStarted() {
        synchronized (lock) {
            inService++;
        }
    }

    // Record that a plane has finished servicing.
     
    public void serviceFinished() {
        synchronized (lock) {
            if (inService > 0) {
                inService--; 
            }
        }
    }

    // ---- Getters ----

    public int getFlights() {
        synchronized (lock) { 
            return flights; 
        }
    }

    public int getCompleted() {
        synchronized (lock) { 
            return completed; 
        }
    }

    public int getInFlight() {
        synchronized (lock) { 
            return inFlight; 
        }
    }

    public int getInService() {
        synchronized (lock) { 
            return inService; 
        }
    }
}
