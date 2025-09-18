package com.studytimetracker;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class HistoryPanel extends JPanel {
    private DataStorage dataStorage;
    private JTextArea historyTextArea;
    private JComboBox<String> dateSelector;

    public HistoryPanel(DataStorage dataStorage) {
        this.dataStorage = dataStorage;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Date selector
        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Select Date:"));
        dateSelector = new JComboBox<>();
        // For simplicity, we'll just show today's date
        dateSelector.addItem(LocalDate.now().toString());
        dateSelector.addActionListener(e -> updateHistory());
        topPanel.add(dateSelector);
        add(topPanel, BorderLayout.NORTH);
        
        // History display
        historyTextArea = new JTextArea(15, 30);
        historyTextArea.setEditable(false);
        add(new JScrollPane(historyTextArea), BorderLayout.CENTER);
        
        updateHistory();
    }
    
    private void updateHistory() {
        String selectedDate = (String) dateSelector.getSelectedItem();
        if (selectedDate != null) {
            LocalDate date = LocalDate.parse(selectedDate);
            List<TimerSession> sessions = dataStorage.getSessionsForDay(date);
            
            StringBuilder sb = new StringBuilder();
            if (sessions.isEmpty()) {
                sb.append("No study sessions recorded for ").append(selectedDate);
            } else {
                sb.append("Study sessions for ").append(selectedDate).append(":\n\n");
                int totalPlannedMinutes = 0;
                int totalActualMinutes = 0;
                
                for (TimerSession session : sessions) {
                    sb.append("• ").append(session.toString()).append("\n");
                    totalPlannedMinutes += session.getPlannedDuration();
                    totalActualMinutes += session.getActualDurationMinutes();
                }
                
                sb.append("\nTotal planned time: ").append(totalPlannedMinutes).append(" minutes");
                sb.append("\nTotal actual time: ").append(totalActualMinutes).append(" minutes");
                
                if (totalPlannedMinutes != totalActualMinutes) {
                    int difference = totalActualMinutes - totalPlannedMinutes;
                    sb.append("\nTime difference: ");
                    if (difference > 0) {
                        sb.append("+").append(difference).append(" minutes (overtime)");
                    } else {
                        sb.append(difference).append(" minutes (undertime)");
                    }
                }
            }
            
            historyTextArea.setText(sb.toString());
        }
    }
    
    public void refresh() {
        updateHistory();
    }
}
