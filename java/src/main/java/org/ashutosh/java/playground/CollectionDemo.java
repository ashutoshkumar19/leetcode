package org.ashutosh.java.playground;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.LinkedList;
import java.util.Collections;
import java.util.Set;
import java.util.HashSet;
import java.util.Deque;
import java.util.LinkedHashSet;

public class CollectionDemo {
    public static void main(String[] args) {
        // List<Integer> list = new ArrayList<>();
        // list.add(1);

        List<Integer> list = new ArrayList<>(); // interface
        ArrayList<Integer> arrayList = new ArrayList<>(); // implementation
        LinkedList<Integer> linkedList = new LinkedList<>(); // implementation

        Queue<Integer> queue = new LinkedList<>(); // interface
        Deque<Integer> deque = new LinkedList<>(); // interface

        Set<Integer> set = new HashSet<>(); // interface
        HashSet<Integer> hashSet = new HashSet<>(); // implementation
    }
}
