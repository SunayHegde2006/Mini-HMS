package com.hms.service;

import com.hms.model.Patient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Emergency triage queue using PriorityQueue.
 * Demonstrates: PriorityQueue with custom Comparator, advanced Collections usage.
 *
 * Patients are ordered by emergency level (1 = Critical first, 5 = Routine last).
 */
public class EmergencyQueueService {

    /**
     * PriorityQueue ordered by emergency level (ascending = most critical first).
     */
    private final PriorityQueue<Patient> queue =
            new PriorityQueue<>(Comparator.comparingInt(Patient::getEmergencyLevel));

    /**
     * Adds a patient to the emergency queue.
     * Level 1 (Critical) will be dequeued before Level 5 (Routine).
     */
    public void enqueue(Patient patient) {
        if (patient == null) throw new IllegalArgumentException("Patient cannot be null");
        queue.offer(patient);
    }

    /**
     * Removes and returns the most critical patient.
     * @return the patient with the lowest emergency level number, or null if empty
     */
    public Patient dequeue() {
        return queue.poll();
    }

    /**
     * Peeks at the next patient without removing.
     */
    public Patient peekNext() {
        return queue.peek();
    }

    /**
     * Returns the current queue size.
     */
    public int size() {
        return queue.size();
    }

    /**
     * Returns whether the queue is empty.
     */
    public boolean isEmpty() {
        return queue.isEmpty();
    }

    /**
     * Returns a snapshot of the current queue in priority order.
     * Note: PriorityQueue iterator does NOT guarantee order, so we drain and rebuild.
     */
    public List<Patient> getOrderedSnapshot() {
        var snapshot = new ArrayList<Patient>();
        var tempQueue = new PriorityQueue<>(queue);
        while (!tempQueue.isEmpty()) {
            snapshot.add(tempQueue.poll());
        }
        return snapshot;
    }

    /**
     * Removes a specific patient from the queue (e.g., if they leave before being seen).
     */
    public boolean remove(Patient patient) {
        return queue.remove(patient);
    }
}
