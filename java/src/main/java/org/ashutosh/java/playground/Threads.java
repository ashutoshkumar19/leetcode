package org.ashutosh.java.playground;

class A extends Thread {
    public void display() {
        for (int i = 0; i < 10000; i++) {
            System.out.println("Class A: " + i);
            // try {
            // Thread.sleep( 1000);
            // } catch (InterruptedException e) {
            // e.printStackTrace();
            // }
        }
    }

    public void run() {
        display();
    }
}

class B extends Thread {
    public void display() {
        for (int i = 0; i < 10000; i++) {
            System.out.println("Class B: " + i);
        }
    }

    public void run() {
        display();
    }
}

public class Threads {
    public static void main(String[] args) {
        // long startTime = System.currentTimeMillis();

        // A a = new A();
        // B b = new B();

        // b.setPriority(Thread.MAX_PRIORITY);

        // a.start();
        // b.start();

        Thread thread1 = new Thread(() -> {
            for (int i = 0; i < 100; i++) {
                System.out.println("Class A: " + i);

            }
        });

        Thread thread2 = new Thread(() -> {
            for (int i = 0; i < 100; i++) {
                System.out.println("Class B: " + i);
            }
        });

        thread1.start();
        thread2.start();

        // long endTime = System.currentTimeMillis();
        // System.out.println("Execution time: " + (endTime - startTime) + " ms");
    }
}
