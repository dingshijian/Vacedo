package com.vacedo.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.vacedo.algorithms.UsageEventInsertionSort;
import com.vacedo.model.UsageEvent;

class UsageEventInsertionSortTest {

    @Test
    void sortByIntensityDescThenNewerTime() {
        LocalDateTime tEarly = LocalDateTime.of(2026, 4, 1, 10, 0);
        LocalDateTime tLate = LocalDateTime.of(2026, 4, 1, 11, 0);
        List<UsageEvent> input = new ArrayList<>();
        input.add(new UsageEvent(tEarly, "Low", 5));
        input.add(new UsageEvent(tLate, "HighNewer", 8));
        input.add(new UsageEvent(tEarly, "HighOlder", 8));

        List<UsageEvent> sorted = UsageEventInsertionSort.sortByIntensity(input);

        assertEquals("HighNewer", sorted.get(0).getTrigger());
        assertEquals("HighOlder", sorted.get(1).getTrigger());
        assertEquals("Low", sorted.get(2).getTrigger());
    }

    @Test
    void sortByIntensityRejectsNullInput() {
        assertThrows(NullPointerException.class, () -> UsageEventInsertionSort.sortByIntensity(null));
    }

    @Test
    void doesNotMutateInputList() {
        List<UsageEvent> input = new ArrayList<>();
        input.add(new UsageEvent(LocalDateTime.now(), "X", 3));
        List<UsageEvent> copy = new ArrayList<>(input);
        UsageEventInsertionSort.sortByIntensity(input);
        assertEquals(copy.size(), input.size());
        assertEquals(copy.get(0).getIntensity(), input.get(0).getIntensity());
    }
}
