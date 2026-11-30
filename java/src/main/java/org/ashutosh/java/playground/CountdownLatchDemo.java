package org.ashutosh.java.playground;

import java.util.concurrent.CountDownLatch;

public class CountdownLatchDemo {
    public static void main(String[] args) throws InterruptedException {
        int workerCount = 3;
        CountDownLatch latch = new CountDownLatch(workerCount);

        for (int i = 1; i <= workerCount; i++) {
            int taskId = i;
            new Thread(() -> {
                try {
                    System.out.println("Worker " + taskId + " started");
                    Thread.sleep(1000L * taskId);
                    System.out.println("Worker " + taskId + " finished");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    latch.countDown();
                }
            }).start();
        }

        System.out.println("Main thread waiting for workers...");
        latch.await();
        System.out.println("All workers done. Main thread continuing.");
    }
}