package com.vacedo.datastructures;

import com.vacedo.model.UsageEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A custom Singly Linked List to maintain a chronological log of usage events.
 */
public class UsageLogList {

    // Inner class defining the Node
    private class Node {
        UsageEvent data;
        Node next;

        public Node(UsageEvent data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    public UsageLogList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    /**
     * Appends a new UsageEvent to the end of the list to maintain chronological order.
     */
    public void addEvent(UsageEvent event) {
        Objects.requireNonNull(event, "event");
        Node newNode = new Node(event);

        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    /**
     * Returns the event at the given index (0-based).
     * @throws IndexOutOfBoundsException if index is invalid.
     */
    public UsageEvent get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("index=" + index + ", size=" + size);
        }
        Node current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current.data;
    }

    /**
     * Returns a snapshot of the events in chronological order.
     */
    public List<UsageEvent> toList() {
        ArrayList<UsageEvent> out = new ArrayList<>(size);
        Node current = head;
        while (current != null) {
            out.add(current.data);
            current = current.next;
        }
        return out;
    }

    /**
     * Removes all events from the list.
     */
    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }

    /**
     * Prints all events to the console (useful for Sprint 1 testing).
     */
    public void displayLogs() {
        Node current = head;
        if (current == null) {
            System.out.println("No events logged yet.");
            return;
        }
        
        while (current != null) {
            System.out.println(current.data.toString());
            current = current.next;
        }
    }

    public int getSize() {
        return size;
    }
}
