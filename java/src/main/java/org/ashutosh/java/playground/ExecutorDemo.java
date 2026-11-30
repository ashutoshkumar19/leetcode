package org.ashutosh.java.playground;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ExecutorDemo {
    public static void main(String[] args) {
        ExecutorService executorService = Executors.newFixedThreadPool(2);

        for (int i = 0; i < 100; i++) {
            final int taskId = i;

            executorService.execute(() -> {
                System.out.println("Task " + taskId + " is running in thread: " + Thread.currentThread().getName());
            });

            // executorService.submit(() -> {
            //     System.out.println("Task " + taskId + " is running in thread: " + Thread.currentThread().getName());
            //     try {
            //         Thread.sleep(1000); // Simulate some work
            //     } catch (InterruptedException e) {
            //         e.printStackTrace();
            //     }
            //     System.out.println("Task " + taskId + " is completed in thread: " + Thread.currentThread().getName());
            // });
        }

        Future<Integer> f1 = executorService.submit(() -> {
            try {
                Thread.sleep(1000); // Simulate some work
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            return 10;
        });

        System.out.println("Result from Future before get(): " + f1);

        try {
            System.out.println("Result from Future: " + f1.get());
        } catch (InterruptedException | ExecutionException e) {
            e.printStackTrace();
        }

        executorService.shutdown();
    }

}
