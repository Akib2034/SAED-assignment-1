package edu.curtin.saed.assignment1;

import javax.swing.*;
import java.awt.*;

/**
 * Main for the  application.
 * Sets up the GUI, grid, controls, and starting the simulation
 */
public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SimulationConfig config = SimulationConfig.defaultConfig();

            // Main window
            JFrame frame = new JFrame("Airport Simulation");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1000, 600);

            // Simulation grid
            GridArea area = new GridArea((int) config.mapWidth, (int) config.mapHeight);
            area.setBackground(Color.DARK_GRAY);

            
            SimulationManager sim = new SimulationManager(area, config);

            // Logging area/text area 
            JTextArea textArea = new JTextArea(20, 20);
            textArea.setEditable(false);
            JScrollPane scrollPane = new JScrollPane(textArea);

            // Status label
            JLabel statusText = new JLabel("Simulation ready.");

            // Start/Stop buttons
            JButton startBtn = new JButton("Start");
            JButton stopBtn = new JButton("Stop");

            sim.setTextArea(textArea);

            startBtn.addActionListener(e -> sim.startSimulation(statusText));
            stopBtn.addActionListener(e -> sim.stopSimulation(statusText));

            // Layout panels
            JPanel mainPanel = new JPanel(new BorderLayout());
            JPanel controlsPanel = new JPanel();
            controlsPanel.add(startBtn);
            controlsPanel.add(stopBtn);

            mainPanel.add(controlsPanel, BorderLayout.NORTH);
            mainPanel.add(area, BorderLayout.CENTER);
            mainPanel.add(scrollPane, BorderLayout.EAST);
            mainPanel.add(statusText, BorderLayout.SOUTH);

            frame.add(mainPanel);
            frame.setVisible(true);

            
            new Timer(16, e -> area.repaint()).start();

            // Stop simulation on window close
            frame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    sim.stopSimulation(statusText);
                }
            });
        });
    }
}
