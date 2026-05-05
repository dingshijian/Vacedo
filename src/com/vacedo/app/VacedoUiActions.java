package com.vacedo.app;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

import com.vacedo.algorithms.UsageEventInsertionSort;
import com.vacedo.datastructures.TriggerBST;
import com.vacedo.datastructures.UsageLogList;
import com.vacedo.model.UsageEvent;

/**
 * Shared presentation logic for the console and GUI entry points.
 */
public final class VacedoUiActions {

    private VacedoUiActions() {}

    /**
     * Outputs chronological history lines to the given consumer (e.g. {@code System.out::println}).
     */
    public static void emitHistoryLines(UsageLogList log, Consumer<String> out) {
        Objects.requireNonNull(log, "log");
        Objects.requireNonNull(out, "out");
        if (log.getSize() == 0) {
            out.accept("No events logged yet.");
            return;
        }
        for (UsageEvent e : log.toList()) {
            out.accept(e.toString());
        }
    }

    /**
     * Outputs lines sorted by intensity (descending) using {@link com.vacedo.algorithms.UsageEventInsertionSort}.
     */
    public static void emitSortedByIntensityLines(UsageLogList log, Consumer<String> out) {
        Objects.requireNonNull(log, "log");
        Objects.requireNonNull(out, "out");
        List<UsageEvent> sorted = UsageEventInsertionSort.sortByIntensity(log.toList());
        if (sorted.isEmpty()) {
            out.accept("No events logged yet.");
            return;
        }
        for (UsageEvent e : sorted) {
            out.accept(e.toString());
        }
    }

    /**
     * Outputs summary statistics for the log and trigger tree.
     */
    public static void emitSummaryLines(UsageLogList log, TriggerBST triggers, Consumer<String> out) {
        Objects.requireNonNull(log, "log");
        Objects.requireNonNull(triggers, "triggers");
        Objects.requireNonNull(out, "out");
        int total = log.getSize();
        int today = countEventsOnDate(log, LocalDate.now());
        String mostCommon = triggers.getMostCommonTrigger();
        int freq = triggers.getMostCommonFrequency();

        out.accept("Total uses logged: " + total);
        out.accept("Total uses today: " + today);
        if (mostCommon == null) {
            out.accept("Most common trigger: (none yet)");
        } else {
            out.accept("Most common trigger: " + mostCommon + " (" + freq + ")");
        }
    }

    /** Counts events whose timestamp falls on the given calendar date. */
    public static int countEventsOnDate(UsageLogList log, LocalDate date) {
        Objects.requireNonNull(log, "log");
        Objects.requireNonNull(date, "date");
        int count = 0;
        for (UsageEvent e : log.toList()) {
            if (e.getTimestamp() != null && e.getTimestamp().toLocalDate().equals(date)) {
                count++;
            }
        }
        return count;
    }
}
