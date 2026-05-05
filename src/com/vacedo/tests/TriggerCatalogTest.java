package com.vacedo.tests;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.vacedo.validation.TriggerCatalog;

class TriggerCatalogTest {

    @Test
    void allowedLabelsNotEmpty() {
        assertTrue(TriggerCatalog.getAllowedLabels().length > 0);
    }

    @Test
    void isAllowedCaseInsensitive() {
        assertTrue(TriggerCatalog.isAllowed("Stress"));
        assertTrue(TriggerCatalog.isAllowed("stress"));
        assertTrue(TriggerCatalog.isAllowed("STRESS"));
    }

    @Test
    void isAllowedRejectsUnknownLabel() {
        assertFalse(TriggerCatalog.isAllowed("Fridge"));
        assertFalse(TriggerCatalog.isAllowed("12345"));
    }

    @Test
    void isAllowedRejectsNullOrBlank() {
        assertFalse(TriggerCatalog.isAllowed(null));
        assertFalse(TriggerCatalog.isAllowed(""));
        assertFalse(TriggerCatalog.isAllowed("   "));
    }

    @Test
    void isDigitsOnly() {
        assertTrue(TriggerCatalog.isDigitsOnly("0"));
        assertTrue(TriggerCatalog.isDigitsOnly("12345"));
        assertFalse(TriggerCatalog.isDigitsOnly("12a"));
        assertFalse(TriggerCatalog.isDigitsOnly(""));
        assertFalse(TriggerCatalog.isDigitsOnly("  "));
        assertFalse(TriggerCatalog.isDigitsOnly(null));
    }

    @Test
    void canonicalLabel() {
        assertEquals("Stress", TriggerCatalog.canonicalLabel("stress"));
    }

    @Test
    void canonicalLabelInvalidThrows() {
        assertThrows(IllegalArgumentException.class, () -> TriggerCatalog.canonicalLabel("nope"));
    }

    @Test
    void validateFreeFormRejectsDigitsOnly() {
        assertThrows(IllegalArgumentException.class, () -> TriggerCatalog.validateFreeFormTrigger("999"));
    }

    @Test
    void validateFreeFormRejectsNotInList() {
        assertThrows(IllegalArgumentException.class, () -> TriggerCatalog.validateFreeFormTrigger("Fridge"));
    }

    @Test
    void validateFreeFormAcceptsAllowed() {
        assertEquals("Boredom", TriggerCatalog.validateFreeFormTrigger("boredom"));
    }
}
