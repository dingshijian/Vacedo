package com.vacedo.datastructures;

/**
 * A Binary Search Tree used to organize and track the frequency of specific triggers.
 */
public class TriggerBST {

    // Inner class defining the Tree Node
    private class TriggerNode {
        String triggerName;
        int frequency;
        TriggerNode left;
        TriggerNode right;

        public TriggerNode(String triggerName) {
            this.triggerName = triggerName;
            this.frequency = 1; // Starts at 1 when first created
            this.left = null;
            this.right = null;
        }
    }

    private TriggerNode root;

    public TriggerBST() {
        this.root = null;
    }

    /**
     * Returns the recorded frequency for a trigger (case-insensitive).
     * If the trigger has never been recorded, returns 0.
     */
    public int getFrequency(String triggerName) {
        if (triggerName == null) {
            return 0;
        }
        TriggerNode node = findRec(root, triggerName);
        return node == null ? 0 : node.frequency;
    }

    /**
     * Public method to record a trigger.
     */
    public void recordTrigger(String triggerName) {
        String normalized = (triggerName == null || triggerName.isBlank()) ? "Unknown" : triggerName;
        root = insertRec(root, normalized);
    }

    /**
     * Recursive method to insert a new trigger or increment an existing one.
     */
    private TriggerNode insertRec(TriggerNode current, String triggerName) {
        // Base case: tree/branch is empty, create a new node
        if (current == null) {
            return new TriggerNode(triggerName);
        }

        // Compare strings to navigate the tree alphabetically
        int compareResult = triggerName.compareToIgnoreCase(current.triggerName);

        if (compareResult < 0) {
            current.left = insertRec(current.left, triggerName);
        } else if (compareResult > 0) {
            current.right = insertRec(current.right, triggerName);
        } else {
            // The trigger already exists in the tree; increment its frequency
            current.frequency++;
        }

        return current;
    }

    /**
     * Recursive search for a trigger node (case-insensitive).
     */
    private TriggerNode findRec(TriggerNode current, String triggerName) {
        if (current == null) {
            return null;
        }

        int compareResult = triggerName.compareToIgnoreCase(current.triggerName);
        if (compareResult < 0) {
            return findRec(current.left, triggerName);
        }
        if (compareResult > 0) {
            return findRec(current.right, triggerName);
        }
        return current;
    }

    /**
     * Public method to print the tree in alphabetical order with frequencies.
     */
    public void displayFrequencies() {
        System.out.println("Trigger Frequencies:");
        inorderRec(root);
    }

    /**
     * Returns the trigger with the highest frequency (case preserved as first inserted).
     * If there are no triggers, returns null.
     */
    public String getMostCommonTrigger() {
        TriggerNode best = mostCommonRec(root, null);
        return best == null ? null : best.triggerName;
    }

    /**
     * Returns the highest recorded trigger frequency. If empty, returns 0.
     */
    public int getMostCommonFrequency() {
        TriggerNode best = mostCommonRec(root, null);
        return best == null ? 0 : best.frequency;
    }

    private TriggerNode mostCommonRec(TriggerNode current, TriggerNode best) {
        if (current == null) return best;

        best = mostCommonRec(current.left, best);
        if (best == null
                || current.frequency > best.frequency
                || (current.frequency == best.frequency
                        && current.triggerName.compareToIgnoreCase(best.triggerName) < 0)) {
            best = current;
        }
        best = mostCommonRec(current.right, best);
        return best;
    }

    /**
     * Recursive inorder traversal to print triggers.
     */
    private void inorderRec(TriggerNode root) {
        if (root != null) {
            inorderRec(root.left);
            System.out.println(root.triggerName + ": " + root.frequency);
            inorderRec(root.right);
        }
    }
}