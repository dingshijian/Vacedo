package com.vacedo.app;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Scanner;

import com.vacedo.app.VacedoUiActions;
import com.vacedo.datastructures.TriggerBST;
import com.vacedo.datastructures.UsageLogList;
import com.vacedo.model.UsageEvent;
import com.vacedo.persistence.UsageLogCsvStore;
import com.vacedo.validation.TriggerCatalog;

/**
 * Text-menu entry point for Vacedo. Use {@link VacedoGuiApp} for the required Swing GUI.
 */
public final class VacedoConsoleApp {

    private static final Path DEFAULT_FILE = Path.of("vacedo_log.csv");

    public static void main(String[] args) {
        UsageLogList log = new UsageLogList();
        TriggerBST triggers = new TriggerBST();

        try {
            UsageLogCsvStore.load(DEFAULT_FILE, log, triggers);
        } catch (IOException ex) {
            System.out.println("Warning: could not load saved data: " + ex.getMessage());
        }

        try (Scanner in = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenu();
                String choice = in.nextLine().trim();
                switch (choice) {
                    case "1" -> addLogEntry(in, log, triggers);
                    case "2" -> VacedoUiActions.emitHistoryLines(log, System.out::println);
                    case "3" -> VacedoUiActions.emitSortedByIntensityLines(log, System.out::println);
                    case "4" -> VacedoUiActions.emitSummaryLines(log, triggers, System.out::println);
                    case "5" -> {
                        saveAndExit(log);
                        running = false;
                    }
                    default -> System.out.println("Please choose 1-5.");
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("=== Vacedo (Console) ===");
        System.out.println("1) Log usage event");
        System.out.println("2) View history (chronological)");
        System.out.println("3) View history (sorted by intensity)");
        System.out.println("4) View summary stats");
        System.out.println("5) Save & exit");
        System.out.print("Select: ");
    }

    private static void addLogEntry(Scanner in, UsageLogList log, TriggerBST triggers) {
        String[] labels = TriggerCatalog.getAllowedLabels();
        System.out.println("Triggers:");
        for (int i = 0; i < labels.length; i++) {
            System.out.println("  " + (i + 1) + ") " + labels[i]);
        }
        int choice = readInt(in, "Select trigger (1-" + labels.length + "): ", 1, labels.length);
        String trigger = labels[choice - 1];

        int intensity = readInt(in, "Craving intensity (0-10): ", 0, 10);
        UsageEvent event = new UsageEvent(LocalDateTime.now(), trigger, intensity);
        log.addEvent(event);
        triggers.recordTrigger(trigger);
        System.out.println("Logged: " + event);
    }

    private static int readInt(Scanner in, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String raw = in.nextLine().trim();
            try {
                int v = Integer.parseInt(raw);
                if (v < min || v > max) {
                    System.out.println("Enter a number from " + min + " to " + max + ".");
                    continue;
                }
                return v;
            } catch (NumberFormatException ex) {
                System.out.println("Enter a valid integer.");
            }
        }
    }

    private static void saveAndExit(UsageLogList log) {
        try {
            UsageLogCsvStore.save(DEFAULT_FILE, log);
            System.out.println("Saved to " + DEFAULT_FILE.toAbsolutePath());
        } catch (IOException ex) {
            System.out.println("Error saving file: " + ex.getMessage());
        }
    }
}

