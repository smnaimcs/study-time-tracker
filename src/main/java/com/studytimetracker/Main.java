package com.studytimetracker;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TimerFrame frame = new TimerFrame();
            frame.setVisible(true);
        });
    }
}
