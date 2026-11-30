package org.ashutosh.java.medium;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

public class _146_LRUCache {
    private final int capacity;
    private LinkedList<HashMap<Integer, Integer>> linkedList = new LinkedList<>();
    private HashMap<Integer, HashMap<Integer, Integer>> addressDataMap = new HashMap<>();

    _146_LRUCache(int capacity) {
        this.capacity = capacity;
        System.out.println("Capacity: " + capacity);
    }

    int get(int key) {
        try {
            int value = this.addressDataMap.get(key).entrySet().iterator().next().getValue();
            this.put(key, value);
            return value;

        } catch (Exception e) {
            System.out.println("Key not found!");
            return -1;
        }
    }

    void put(int key, int value) {
        if (this.addressDataMap.containsKey(key)) {
            HashMap<Integer, Integer> existingEntry = this.addressDataMap.get(key);
            this.linkedList.remove(existingEntry);

            HashMap<Integer, Integer> newEntry = new HashMap<>(Map.of(key, value));
            existingEntry.put(key, value);
            this.linkedList.addFirst(newEntry);
            // this.addressDataMap.put(key, newEntry);
        } else {
            if (this.linkedList.size() >= this.capacity) {
                System.out.println("\nCache is full. Removing the least recently used item.");
                HashMap<Integer, Integer> lastEntry = this.linkedList.removeLast();
                this.addressDataMap.remove(lastEntry.entrySet().iterator().next().getKey());
            }

            HashMap<Integer, Integer> newEntry = new HashMap<>(Map.of(key, value));
            this.linkedList.addFirst(newEntry);
            this.addressDataMap.put(key, newEntry);
        }

        System.out.println("\nAdded: " + key + ", " + value);
        System.out.println("Current cache: " + this.linkedList);

    }

    public static void main(String[] args) {
        int size = 2;
        _146_LRUCache cache = new _146_LRUCache(size);

        // cache.get(4);
        // cache.put(1, 10);
        // cache.put(2, 20);
        // cache.put(3, 30);
        // cache.put(4, 40);
        // cache.put(5, 50);
        // cache.put(6, 60);
        // cache.get(4);

        cache.put(1, 5);
        cache.put(1, 0);
        System.out.println("\nGet value: " + cache.get(1));

    }
}
