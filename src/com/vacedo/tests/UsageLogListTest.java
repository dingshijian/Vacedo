package com.vacedo.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import com.vacedo.datastructures.UsageLogList;
import com.vacedo.model.UsageEvent;

class UsageLogListTest {

    @Test
    void testAddEventIncreasesSize() {
        // 1. Arrange: Set up the environment
        UsageLogList logList = new UsageLogList();
        UsageEvent testEvent1 = new UsageEvent(LocalDateTime.now(), "Stress", 7);
        UsageEvent testEvent2 = new UsageEvent(LocalDateTime.now(), "Socializing", 5);

        // 2. Act: Perform the action you are testing
        logList.addEvent(testEvent1);
        logList.addEvent(testEvent2);

        // 3. Assert: Verify the outcome
        assertEquals(2, logList.getSize(), "The list size should be 2 after adding two events.");
    }

    @Test
    void getInvalidIndexThrows() {
        UsageLogList logList = new UsageLogList();
        org.junit.jupiter.api.Assertions.assertThrows(
                IndexOutOfBoundsException.class, () -> logList.get(0));
    }

    @Test
    void addEventRejectsNull() {
        UsageLogList logList = new UsageLogList();
        org.junit.jupiter.api.Assertions.assertThrows(
                NullPointerException.class, () -> logList.addEvent(null));
    }

    @Test
    void chronologicalOrderPreserved() {
        UsageLogList logList = new UsageLogList();
        UsageEvent first = new UsageEvent(LocalDateTime.of(2026, 1, 1, 0, 0), "A", 1);
        UsageEvent second = new UsageEvent(LocalDateTime.of(2026, 1, 2, 0, 0), "B", 2);
        logList.addEvent(first);
        logList.addEvent(second);
        assertEquals(first, logList.get(0));
        assertEquals(second, logList.get(1));
    }
}