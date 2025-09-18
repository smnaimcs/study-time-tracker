package com.studytimetracker;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataStorage {
    private static final String DATA_FILE = "study_times.dat";
    private Map<LocalDate, List<TimerSession>> dailySessions;

    public DataStorage() {
        dailySessions = new HashMap<>();
        loadData();
    }

    public void addSession(TimerSession session) {
        LocalDate date = session.getDate();
        dailySessions.computeIfAbsent(date, k -> new ArrayList<>()).add(session);
        saveData();
    }

    public List<TimerSession> getSessionsForDay(LocalDate date) {
        return dailySessions.getOrDefault(date, new ArrayList<>());
    }

    @SuppressWarnings("unchecked")
    private void loadData() {
        File dataFile = new File(DATA_FILE);
        if (!dataFile.exists()) {
            System.out.println("No existing data file found. Starting fresh.");
            return;
        }
        
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            dailySessions = (Map<LocalDate, List<TimerSession>>) ois.readObject();
            System.out.println("Data loaded successfully. Sessions: " + countAllSessions());
        } catch (FileNotFoundException e) {
            System.out.println("No data file found. Starting fresh.");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading data: " + e.getMessage());
            System.out.println("Creating new data storage.");
            dailySessions = new HashMap<>();
        }
    }

    private void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(dailySessions);
            System.out.println("Data saved successfully. Sessions: " + countAllSessions());
        } catch (IOException e) {
            System.err.println("Error saving data: " + e.getMessage());
        }
    }
    
    private int countAllSessions() {
        return dailySessions.values().stream()
                .mapToInt(List::size)
                .sum();
    }
}
