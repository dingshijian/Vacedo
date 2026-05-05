package com.vacedo.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import com.vacedo.model.UsageEvent;

class UsageEventTest {

    @Test
    void intensityClamped() {
        UsageEvent e = new UsageEvent(LocalDateTime.now(), "T", 99);
        assertEquals(10, e.getIntensity());
        e.setIntensity(-5);
        assertEquals(0, e.getIntensity());
    }

    @Test
    void blankTriggerBecomesUnknown() {
        UsageEvent e = new UsageEvent(LocalDateTime.now(), "  ", 5);
        assertEquals("Unknown", e.getTrigger());
    }
}
