package com.practice;

/**
 * Run this to confirm the dev environment handles threaded code correctly.
 * This is Problem 1 from Java_Multithreading_Practice.md — two threads
 * alternately printing odd and even numbers 1 to 10, in order.
 *
 * From inside devbox:
 *   mvn -q compile exec:java -Dexec.mainClass="com.practice.PingPong"
 */
public class PingPong {
    private static final Object lock = new Object();
    private static int counter = 1;
    private static final int MAX = 10;

    public static void main(String[] args) {
        Thread odd = new Thread(() -> printNumbers(true), "Odd-Thread");
        Thread even = new Thread(() -> printNumbers(false), "Even-Thread");
        odd.start();
        even.start();
    }

    private static void printNumbers(boolean isOdd) {
        synchronized (lock) {
            while (counter <= MAX) {
                boolean counterIsOdd = (counter % 2 != 0);
                if (counterIsOdd == isOdd) {
                    System.out.println(Thread.currentThread().getName() + ": " + counter);
                    counter++;
                    lock.notifyAll();
                } else {
                    try {
                        lock.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }
    }
}
