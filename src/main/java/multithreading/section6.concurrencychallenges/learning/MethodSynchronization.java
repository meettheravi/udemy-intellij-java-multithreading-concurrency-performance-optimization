package multithreading.section6.concurrencychallenges.learning;
/*
 * Copyright (c) 2019-2023. Michael Pogrebinsky - Top Developer Academy
 * https://topdeveloperacademy.com
 * All rights reserved
 */

/**
 * Critical Section & Synchronization
 * https://www.udemy.com/java-multithreading-concurrency-performance-optimization
 */
public class MethodSynchronization {
    public static void main(String[] args) throws InterruptedException {
        InventoryCounter inventoryCounter = new InventoryCounter();
        IncrementingThread incrementingThread = new IncrementingThread(inventoryCounter);
        DecrementingThread decrementingThread = new DecrementingThread(inventoryCounter);

        incrementingThread.start();
        decrementingThread.start();

        incrementingThread.join();
        decrementingThread.join();

        System.out.println("We currently have " + inventoryCounter.getItems() + " items");
    }

    public static class DecrementingThread extends Thread {

        private InventoryCounter inventoryCounter;

        public DecrementingThread(InventoryCounter inventoryCounter) {
            this.inventoryCounter = inventoryCounter;
        }

        @Override
        public void run() {
            for (int i = 0; i < 10000; i++) {
                inventoryCounter.decrement();
            }
        }
    }

    public static class IncrementingThread extends Thread {

        private InventoryCounter inventoryCounter;

        public IncrementingThread(InventoryCounter inventoryCounter) {
            this.inventoryCounter = inventoryCounter;
        }

        @Override
        public void run() {
            for (int i = 0; i < 10000; i++) {
                inventoryCounter.increment();
            }
        }
    }

    private static class InventoryCounter {
        private int items = 0;

        // even if one method is synchronized, other threads can not access the other
        // synchronized method of same class i.e. InventoryCounter as they belong to the same object
        // so we should minimize use if synchronized method otherwise we would bear pain of context switching
        public synchronized void increment() {
            items++;
        }

        public synchronized void decrement() {
            items--;
        }

        // this is not required to be synchronized as reference operation is atomic for primitives except long and double
        public synchronized int getItems() {
            return items;
        }
    }
}
