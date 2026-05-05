package com.vacedo.persistence;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Objects;

import com.vacedo.datastructures.TriggerBST;
import com.vacedo.datastructures.UsageLogList;
import com.vacedo.model.UsageEvent;

/**
 * Minimal CSV persistence for {@link UsageLogList}.
 *
 * Format:
 * timestamp,trigger,intensity
 * 2026-04-26T22:00:00,Stress,7
 */
public final class UsageLogCsvStore {

    private UsageLogCsvStore() {}

    public static void save(Path file, UsageLogList logList) throws IOException {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(logList, "logList");

        try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            w.write("timestamp,trigger,intensity");
            w.newLine();
            for (UsageEvent e : logList.toList()) {
                w.write(escape(e.getTimestamp() == null ? "" : e.getTimestamp().toString()));
                w.write(",");
                w.write(escape(e.getTrigger() == null ? "" : e.getTrigger()));
                w.write(",");
                w.write(Integer.toString(e.getIntensity()));
                w.newLine();
            }
        }
    }

    /**
     * Loads events from CSV into the provided list (clears it first).
     * Optionally rebuilds a provided {@link TriggerBST} from the loaded triggers.
     */
    public static void load(Path file, UsageLogList targetList, TriggerBST targetBst) throws IOException {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(targetList, "targetList");

        targetList.clear();

        if (!Files.exists(file)) {
            return;
        }

        try (BufferedReader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line = r.readLine(); // header
            if (line == null) {
                return;
            }

            while ((line = r.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] parts = splitCsvLine(line);
                if (parts.length < 3) continue;

                LocalDateTime ts = parseTimestamp(unescape(parts[0]));
                String trigger = unescape(parts[1]);
                int intensity = clampIntensity(parseIntSafe(unescape(parts[2])));

                UsageEvent e = new UsageEvent(ts == null ? LocalDateTime.now() : ts,
                        trigger == null || trigger.isBlank() ? "Unknown" : trigger,
                        intensity);
                targetList.addEvent(e);
                if (targetBst != null) {
                    targetBst.recordTrigger(e.getTrigger());
                }
            }
        }
    }

    private static LocalDateTime parseTimestamp(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return LocalDateTime.parse(raw);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private static int parseIntSafe(String raw) {
        if (raw == null || raw.isBlank()) return 0;
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    /** Keeps stored intensities in the same 0–10 range as the GUI and API. */
    private static int clampIntensity(int v) {
        return Math.max(0, Math.min(10, v));
    }

    // CSV helpers: handle comma/quote/newline using RFC4180-ish quoting.
    private static String escape(String s) {
        if (s == null) return "";
        boolean needsQuotes = s.contains(",") || s.contains("\"") || s.contains("\n") || s.contains("\r");
        if (!needsQuotes) return s;
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    private static String unescape(String s) {
        if (s == null) return null;
        String t = s.trim();
        if (t.length() >= 2 && t.startsWith("\"") && t.endsWith("\"")) {
            t = t.substring(1, t.length() - 1).replace("\"\"", "\"");
        }
        return t;
    }

    private static String[] splitCsvLine(String line) {
        // Small CSV splitter supporting quoted fields with escaped quotes.
        StringBuilder cur = new StringBuilder();
        java.util.ArrayList<String> out = new java.util.ArrayList<>();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        cur.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    cur.append(c);
                }
            } else {
                if (c == ',') {
                    out.add(cur.toString());
                    cur.setLength(0);
                } else if (c == '"') {
                    inQuotes = true;
                } else {
                    cur.append(c);
                }
            }
        }
        out.add(cur.toString());
        return out.toArray(new String[0]);
    }
}

