package com.vacedo.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

import com.vacedo.datastructures.TriggerBST;

class TriggerBSTTest {

    @Test
    void testRecordNewTrigger() {
        TriggerBST bst = new TriggerBST();
        bst.recordTrigger("Anxiety");
        
        assertEquals(1, bst.getFrequency("Anxiety"), "A new trigger should have a frequency of 1.");
    }

    @Test
    void testIncrementExistingTrigger() {
        TriggerBST bst = new TriggerBST();
        bst.recordTrigger("Boredom");
        bst.recordTrigger("Boredom"); // Logging it a second time
        bst.recordTrigger("Boredom"); // Logging it a third time
        
        assertEquals(3, bst.getFrequency("Boredom"), "The frequency should increment to 3.");
    }

    @Test
    void testCaseInsensitiveRecording() {
        TriggerBST bst = new TriggerBST();
        bst.recordTrigger("Stress");
        bst.recordTrigger("stress"); // Lowercase should map to the same node
        
        assertEquals(2, bst.getFrequency("Stress"), "The BST should handle triggers case-insensitively.");
    }

    @Test
    void mostCommonTriggerPicksHighestFrequency() {
        TriggerBST bst = new TriggerBST();
        bst.recordTrigger("A");
        bst.recordTrigger("A");
        bst.recordTrigger("B");
        assertEquals("A", bst.getMostCommonTrigger());
        assertEquals(2, bst.getMostCommonFrequency());
    }

    @Test
    void getFrequencyNullReturnsZero() {
        assertEquals(0, new TriggerBST().getFrequency(null));
    }
}
