# Study Time Tracker - Documentation

## Overview

The Study Time Tracker is a minimal Java desktop application designed to help users track their study sessions with customizable timers. The application provides a simple interface to start timers of various durations (15, 30, 45, or 60 minutes) and maintains a history of completed sessions organized by date. It now includes pause/resume functionality for more accurate time tracking.

## Features

- **Timer Functionality**: Start study timers with preset durations
- **Pause/Resume Support**: Temporarily stop and continue timers
- **Session History**: View completed study sessions organized by date
- **Dual Time Tracking**: Records both planned duration and actual time spent
- **Data Persistence**: All sessions are saved to disk and persist between application restarts
- **Minimal Interface**: Clean and simple user interface with tab navigation
- **Total Time Calculation**: Automatically calculates total study time for each day

## Technology Stack

- **Java 11**: Core programming language
- **Swing**: GUI framework for the desktop interface
- **Maven**: Build automation and dependency management
- **Java Serialization**: For data persistence with custom serialization handling

## Project Structure

```
study-time-tracker/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── studytimetracker/
│       │           ├── Main.java                 # Application entry point
│       │           ├── TimerFrame.java           # Main application window
│       │           ├── HistoryPanel.java         # History display component
│       │           ├── TimerSession.java         # Data model for study sessions
│       │           └── DataStorage.java          # Data persistence handler
│       └── resources/
├── target/                                       # Compiled classes and build output
└── pom.xml                                       # Maven configuration
```

## Class Documentation

### Main.java
The entry point of the application. Initializes and displays the main application window on the Event Dispatch Thread.

**Methods:**
- `main(String[] args)` - Launches the application

### TimerFrame.java
The main application window that contains the tabbed interface with timer and history panels.

**Key Components:**
- Timer display with countdown
- Timer control buttons with pause/resume functionality
- Tabbed interface navigation

**Methods:**
- `initializeUI()` - Sets up the user interface
- `createTimerPanel()` - Creates the timer control panel
- `startTimer(int minutes, String description)` - Starts a new timer
- `togglePause()` - Pauses or resumes the current timer
- `stopTimer()` - Stops the current timer and saves the session
- `formatTime(int totalSeconds)` - Formats seconds into MM:SS display

### TimerSession.java
Data model representing a single study session with pause support.

**Properties:**
- `startTime`: When the timer began
- `endTime`: When the timer ended
- `plannedDuration`: Planned duration in minutes
- `description`: Description of the study session
- `pausePeriods`: List of pause durations
- `isPaused`: Current pause state

**Methods:**
- `pause()` - Marks the start of a pause period
- `resume()` - Marks the end of a pause period
- `endTimer()` - Marks the end of the session
- `getTotalPauseDurationSeconds()` - Calculates total pause time
- `getActualDurationMinutes()` - Calculates actual study time (excluding pauses)
- `getDate()` - Returns the date of the session
- `toString()` - Formats session information for display
- Custom serialization methods to handle non-serializable Duration objects

### DataStorage.java
Handles data persistence using Java object serialization with improved error handling.

**Methods:**
- `addSession(TimerSession session)` - Saves a session to storage
- `getSessionsForDay(LocalDate date)` - Retrieves sessions for a specific date
- `loadData()` - Loads saved data from disk with robust error handling
- `saveData()` - Saves data to disk with error handling
- `countAllSessions()` - Returns the total number of stored sessions

### HistoryPanel.java
Displays the history of study sessions for selected dates.

**Components:**
- Date selector dropdown
- Scrollable text area for session history
- Total study time calculation (both planned and actual)

**Methods:**
- `updateHistory()` - Refreshes the history display
- `refresh()` - Public method to trigger history update

## Installation and Setup

### Prerequisites
- Java JDK 11 or later
- Maven 3.6 or later

### Building the Application

1. Clone or download the project files
2. Navigate to the project directory in terminal/command prompt
3. Run the build command:
   ```
   mvn clean compile
   ```

### Running the Application

Execute the following command from the project directory:
```
mvn exec:java
```

Alternatively, you can package the application into a JAR file:
```
mvn package
```
Then run the JAR:
```
java -jar target/study-time-tracker-1.0-SNAPSHOT.jar
```

## Usage Guide

### Starting a Timer

1. Open the application
2. Ensure you're on the "Timer" tab
3. Click one of the duration buttons (15, 30, 45, or 60 minutes)
4. The timer will begin counting down immediately
5. The timer will alert you when the session is complete

### Pausing and Resuming a Timer

1. Click the "Pause" button during any active session
2. The button will change to "Resume" and the timer will stop
3. Click "Resume" to continue where you left off
4. All pause periods are tracked and accounted for in the actual time calculation

### Stopping a Timer Early

1. Click the "Stop Timer" button during any active session
2. The session will be recorded with the actual time spent (excluding pauses)

### Viewing History

1. Click on the "History" tab
2. View sessions for the selected date (defaults to today)
3. See both planned and actual study times for that day
4. View the difference between planned and actual time at the bottom

### Data Storage

The application automatically saves all sessions to a file called `study_times.dat` in the application's directory. This file will be created automatically when you first use the application.

## Customization

### Adding New Timer Durations

To add new timer durations, modify the `durations` array in the `createTimerPanel()` method in `TimerFrame.java`:

```java
String[] durations = {"30 mins", "45 mins", "15 mins", "60 mins", "90 mins"};
```

### Changing the Data Storage Location

Modify the `DATA_FILE` constant in `DataStorage.java` to change where sessions are saved:

```java
private static final String DATA_FILE = "custom/path/study_times.dat";
```

## Troubleshooting

### Common Issues

1. **Application won't start**: Ensure you have Java 11+ installed
2. **Timer doesn't work**: Check that Maven built the project correctly
3. **History not showing**: Verify the data file exists and is readable
4. **Serialization errors**: Delete the `study_times.dat` file to reset the data storage

### Data File Location

If you need to reset the application or manually inspect the data, the session data is stored in `study_times.dat` in the application's working directory.

## Technical Details

### Serialization Implementation

The application uses custom serialization to handle the non-serializable `Duration` objects in the `TimerSession` class:

1. The `pausePeriods` list is marked as `transient`
2. Custom `writeObject()` and `readObject()` methods handle the serialization
3. Duration values are stored as seconds for serialization
4. The `serialVersionUID` ensures compatibility between versions

### Time Calculation

The application tracks two time measurements:
1. **Planned Duration**: The original timer setting
2. **Actual Duration**: The time actually spent studying (excluding pauses)

This allows for analysis of how closely your actual study time matches your planned sessions.

## License

This project is provided as-is for educational and personal use.

## Future Enhancements

Potential improvements for future versions:
- Editable session descriptions
- Custom timer durations
- Statistics and charts of study patterns
- Export functionality for data backup
- Cloud synchronization across devices
- Notifications and reminders
- Pomodoro technique implementation
- Session tagging and categorization
- Weekly/Monthly reports

## Support

For issues or questions related to this application, please check the troubleshooting section first. If problems persist, you may need to examine the application logs or reset the data file.
