package org.ashutosh.java.playground;

class Counter {
    private int count = 0;

    public synchronized void increment() {
        count++;
    }

    // public void increment() {
    // count++;
    // }

    // public void increment() {
    // synchronized (this) {
    // count++;
    // }
    // }

    public int getCount() {
        return count;
    }
}

public class ThreadJoin {
    public static void main(String[] args) {
        long startTime = System.currentTimeMillis();

        final int num = 100000000;

        Counter counter = new Counter();

        Runnable obj1 = () -> {
            for (int i = 0; i < num; i++) {
                counter.increment();
            }
        };

        Runnable obj2 = () -> {
            for (int i = 0; i < num; i++) {
                counter.increment();
            }
        };

        Thread t1 = new Thread(obj1);
        Thread t2 = new Thread(obj2);

        t1.start();
        t2.start();

        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Count: " + counter.getCount());

        long endTime = System.currentTimeMillis();
        System.out.println("Execution time: " + (endTime - startTime) + " ms");
    }
}
