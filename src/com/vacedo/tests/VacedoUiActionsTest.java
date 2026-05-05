package com.vacedo.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.vacedo.app.VacedoUiActions;
import com.vacedo.datastructures.TriggerBST;
import com.vacedo.datastructures.UsageLogList;
import com.vacedo.model.UsageEvent;

class VacedoUiActionsTest {

    @Test
    void countEventsOnDate() {
        LocalDate d = LocalDate.of(2026, 5, 2);
        UsageLogList log = new UsageLogList();
        log.addEvent(new UsageEvent(d.atTime(8, 0), "A", 1));
        log.addEvent(new UsageEvent(d.atTime(9, 0), "B", 2));
        log.addEvent(new UsageEvent(d.plusDays(1).atTime(9, 0), "C", 3));
        assertEquals(2, VacedoUiActions.countEventsOnDate(log, d));
    }

    @Test
    void emitSummaryLines() {
        UsageLogList log = new UsageLogList();
        log.addEvent(new UsageEvent(LocalDateTime.now(), "X", 4));
        TriggerBST bst = new TriggerBST();
        bst.recordTrigger("X");
        List<String> lines = new ArrayList<>();
        VacedoUiActions.emitSummaryLines(log, bst, lines::add);
        assertEquals(3, lines.size());
        assertEquals(1, lines.stream().filter(s -> s.startsWith("Total uses logged:")).count());
    }
}
