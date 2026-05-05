package com.vacedo.model;

import java.time.LocalDateTime;

/**
 * Represents a single behavioral tracking event for the Vacedo application.
 */
public class UsageEvent {
    
    private LocalDateTime timestamp;
    private String trigger;
    private int intensity;

    /**
     * Default constructor for creating an empty UsageEvent.
     */
    public UsageEvent() {
        this.timestamp = LocalDateTime.now();
        this.trigger = "Unknown";
        this.intensity = 0;
    }

    /**
     * Parameterized constructor for creating a specific UsageEvent.
     *
     * @param timestamp The exact date and time the event was logged.
     * @param trigger The environmental or emotional trigger for the event.
     * @param intensity The self-reported craving intensity (clamped to 0–10).
     */
    public UsageEvent(LocalDateTime timestamp, String trigger, int intensity) {
        this.timestamp = timestamp;
        setTrigger(trigger);
        setIntensity(intensity);
    }

    // --- Getters and Setters ---

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getTrigger() {
        return trigger;
    }

    public void setTrigger(String trigger) {
        this.trigger = (trigger == null || trigger.isBlank()) ? "Unknown" : trigger;
    }

    public int getIntensity() {
        return intensity;
    }

    /**
     * Sets intensity; values outside 0–10 are clamped to that range.
     */
    public void setIntensity(int intensity) {
        this.intensity = Math.max(0, Math.min(10, intensity));
    }

    // --- Overrides ---

    /**
     * Provides a readable string representation of the usage event, 
     * which will be useful for logging, debugging, and file I/O operations.
     */
    @Override
    public String toString() {
        return "UsageEvent {" +
                "Timestamp=" + timestamp +
                ", Trigger='" + trigger + '\'' +
                ", Intensity=" + intensity +
                '}';
    }
}