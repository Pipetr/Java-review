package com.practice;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class ReturnDesk {
    private final BlockingQueue<String> isbnsReturned;
    private final LibraryCatalog catalog;
    private volatile boolean running = true;
    private final Thread processingThread;

    public ReturnDesk(LibraryCatalog catalog) {
        this.isbnsReturned = new ArrayBlockingQueue<>(5);
        this.catalog = catalog;
        Runnable processReturns = () -> {
            try{
                while(running || !isbnsReturned.isEmpty()){
                    String isbn = isbnsReturned.poll(2, TimeUnit.SECONDS);
                    if(isbn == null){
                        continue;
                    }try{
                        catalog.checkIn(isbn);
                    }catch(BookNotFoundException | IllegalStateException e){
                        System.out.println("Warning - check in failed with ISBN: " + isbn + " " + e.getMessage());
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        };
        processingThread = new Thread(processReturns);
        processingThread.setDaemon(true);
        processingThread.start();
    }

    public void returnBook(String isbn) throws InterruptedException{
        isbnsReturned.put(isbn);
    }

    public void shutdown(){
        running = false;
    }

    public void waitForDrain(){
        try {
            processingThread.join();
        }catch (InterruptedException e){
            Thread.currentThread().interrupt();
        }


    }

}
