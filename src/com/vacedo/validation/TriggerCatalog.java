package com.vacedo.validation;

import java.util.Objects;

/**
 * Allowed trigger labels for new log entries (GUI dropdown and console menu).
 * Historical CSV rows may still contain other text; this catalog applies to user input only.
 */
public final class TriggerCatalog {

    private static final String[] LABELS = {
            "Stress",
            "Boredom",
            "Social situation",
            "After meal",
            "Habit / routine",
            "Unknown",
    };

    private TriggerCatalog() {}

    /** Copy of allowed labels for UI components (e.g. {@link javax.swing.JComboBox}). */
    public static String[] getAllowedLabels() {
        return LABELS.clone();
    }

    /** Case-insensitive match to an allowed label. */
    public static boolean isAllowed(String trigger) {
        if (trigger == null || trigger.isBlank()) {
            return false;
        }
        String t = trigger.trim();
        for (String label : LABELS) {
            if (label.equalsIgnoreCase(t)) {
                return true;
            }
        }
        return false;
    }

    /** Canonical casing as stored in {@link #LABELS}. */
    public static String canonicalLabel(String trigger) {
        Objects.requireNonNull(trigger, "trigger");
        String t = trigger.trim();
        for (String label : LABELS) {
            if (label.equalsIgnoreCase(t)) {
                return label;
            }
        }
        throw new IllegalArgumentException("Not an allowed trigger: " + trigger);
    }

    /**
     * Rejects strings that contain only digits (e.g. {@code "12345"}), including leading zeros.
     * Empty or mixed alphanumeric strings return false for "digits-only".
     */
    public static boolean isDigitsOnly(String s) {
        if (s == null || s.isBlank()) {
            return false;
        }
        String t = s.trim();
        if (t.isEmpty()) {
            return false;
        }
        for (int i = 0; i < t.length(); i++) {
            if (!Character.isDigit(t.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * Validates free-form input: must match the catalog and must not be digits-only.
     *
     * @throws IllegalArgumentException if invalid
     */
    public static String validateFreeFormTrigger(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Trigger cannot be empty.");
        }
        String t = raw.trim();
        if (isDigitsOnly(t)) {
            throw new IllegalArgumentException("Triggers cannot be numbers-only; pick a label or enter letters.");
        }
        if (!isAllowed(t)) {
            throw new IllegalArgumentException("Pick a trigger from the allowed list.");
        }
        return canonicalLabel(t);
    }
}
