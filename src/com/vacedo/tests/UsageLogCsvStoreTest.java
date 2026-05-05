package com.vacedo.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.vacedo.datastructures.TriggerBST;
import com.vacedo.datastructures.UsageLogList;
import com.vacedo.model.UsageEvent;
import com.vacedo.persistence.UsageLogCsvStore;

class UsageLogCsvStoreTest {

    @Test
    void roundTripPreservesEvents(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("log.csv");
        UsageLogList log = new UsageLogList();
        LocalDateTime ts = LocalDateTime.of(2026, 5, 1, 12, 30);
        log.addEvent(new UsageEvent(ts, "Stress", 7));

        UsageLogCsvStore.save(file, log);

        UsageLogList loaded = new UsageLogList();
        TriggerBST bst = new TriggerBST();
        UsageLogCsvStore.load(file, loaded, bst);

        assertEquals(1, loaded.getSize());
        assertEquals(7, loaded.get(0).getIntensity());
        assertEquals("Stress", loaded.get(0).getTrigger());
        assertEquals(1, bst.getFrequency("Stress"));
    }

    @Test
    void loadClampsIntensityAndSkipsBadRows(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("bad.csv");
        Files.writeString(file, """
                timestamp,trigger,intensity
                2026-05-01T10:00:00,High,15
                not-a-date,Unknown,2
                2026-05-01T11:00:00,Ok,3
                """);

        UsageLogList loaded = new UsageLogList();
        UsageLogCsvStore.load(file, loaded, null);

        assertTrue(loaded.getSize() >= 2);
        assertEquals(10, loaded.get(0).getIntensity());
    }
}
