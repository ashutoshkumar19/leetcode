package org.ashutosh.java.playground;

class RA implements Runnable {
    public void display() {
        for (int i = 0; i < 10; i++) {
            System.out.println("Class A: " + i);
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public void run() {
        display();
    }
}

class RB implements Runnable {
    public void display() {
        for (int i = 0; i < 10; i++) {
            System.out.println("Class B: " + i);
        }
    }

    public void run() {
        display();
    }
}

public class Runnables {
     public static void main(String[] args) {
        // long startTime = System.currentTimeMillis();

        // Runnable obj1 = new RA();
        // Runnable obj2 = new RB();

        Runnable obj1 = () -> {
            for (int i = 0; i < 100; i++) {
                System.out.println("Class A: " + i);

            }
        };

        Runnable obj2 = () -> {
            for (int i = 0; i < 100; i++) {
                System.out.println("Class B: " + i);
            }
        };

        Thread thread1 = new Thread(obj1);
        Thread thread2 = new Thread(obj2);

        thread1.start();
        thread2.start();

        // long endTime = System.currentTimeMillis();
        // System.out.println("Execution time: " + (endTime - startTime) + " ms");
    }
}
