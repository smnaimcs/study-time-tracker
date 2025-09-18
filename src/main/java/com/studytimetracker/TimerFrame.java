package com.studytimetracker;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class TimerFrame extends JFrame {
    private DataStorage dataStorage;
    private HistoryPanel historyPanel;
    private JLabel timerLabel;
    private Timer activeTimer;
    private TimerSession currentSession;
    private JButton pauseButton;
    private JButton stopButton;
    private int totalSecondsRemaining;
    private boolean isPaused = false;
    
    public TimerFrame() {
        dataStorage = new DataStorage();
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("Study Time Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 600);
        setLocationRelativeTo(null);
        
        // Create tabbed pane
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // Timer tab
        JPanel timerPanel = createTimerPanel();
        tabbedPane.addTab("Timer", timerPanel);
        
        // History tab
        historyPanel = new HistoryPanel(dataStorage);
        tabbedPane.addTab("History", historyPanel);
        
        add(tabbedPane);
    }
    
    private JPanel createTimerPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Timer display
        timerLabel = new JLabel("00:00", SwingConstants.CENTER);
        timerLabel.setFont(new Font("Monospaced", Font.BOLD, 48));
        panel.add(timerLabel, BorderLayout.NORTH);
        
        // Timer buttons
        JPanel presetPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        presetPanel.setBorder(BorderFactory.createTitledBorder("Preset Timers"));
        
        String[] durations = {"30 mins", "45 mins", "15 mins", "60 mins"};
        for (String duration : durations) {
            JButton button = new JButton(duration);
            button.addActionListener(new TimerStartListener(duration));
            presetPanel.add(button);
        }
        
        panel.add(presetPanel, BorderLayout.CENTER);
        
        // Control buttons
        JPanel controlPanel = new JPanel(new FlowLayout());
        
        pauseButton = new JButton("Pause");
        pauseButton.setEnabled(false);
        pauseButton.addActionListener(e -> togglePause());
        
        stopButton = new JButton("Stop Timer");
        stopButton.setEnabled(false);
        stopButton.addActionListener(e -> stopTimer());
        
        controlPanel.add(pauseButton);
        controlPanel.add(stopButton);
        
        panel.add(controlPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private class TimerStartListener implements ActionListener {
        private int minutes;
        
        public TimerStartListener(String durationText) {
            this.minutes = Integer.parseInt(durationText.split(" ")[0]);
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            startTimer(minutes, "Study session");
        }
    }
    
    private void startTimer(int minutes, String description) {
        if (activeTimer != null && activeTimer.isRunning()) {
            activeTimer.stop();
        }
        
        currentSession = new TimerSession(minutes, description);
        totalSecondsRemaining = minutes * 60;
        isPaused = false;
        
        timerLabel.setText(formatTime(totalSecondsRemaining));
        
        activeTimer = new Timer(1000, e -> {
            if (!isPaused) {
                totalSecondsRemaining--;
                if (totalSecondsRemaining <= 0) {
                    stopTimer();
                    JOptionPane.showMessageDialog(this, "Timer completed!", "Study Time Tracker", 
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    timerLabel.setText(formatTime(totalSecondsRemaining));
                }
            }
        });
        
        activeTimer.start();
        pauseButton.setEnabled(true);
        stopButton.setEnabled(true);
        pauseButton.setText("Pause");
    }
    
    private void togglePause() {
        if (currentSession != null) {
            if (isPaused) {
                // Resume the timer
                currentSession.resume();
                activeTimer.start();
                isPaused = false;
                pauseButton.setText("Pause");
            } else {
                // Pause the timer
                currentSession.pause();
                activeTimer.stop();
                isPaused = true;
                pauseButton.setText("Resume");
            }
        }
    }
    
    private void stopTimer() {
        if (activeTimer != null) {
            activeTimer.stop();
        }
        
        if (currentSession != null) {
            currentSession.endTimer();
            dataStorage.addSession(currentSession);
            historyPanel.refresh();
            currentSession = null;
        }
        
        timerLabel.setText("00:00");
        pauseButton.setEnabled(false);
        stopButton.setEnabled(false);
        pauseButton.setText("Pause");
        isPaused = false;
    }
    
    private String formatTime(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}
