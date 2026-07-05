package com.practice;

import java.util.List;
import java.util.concurrent.CountDownLatch;

public class RaceConditionDemo implements Runnable {

    private final LibraryCatalog catalog;
    private final List<Book> books;
    private final CountDownLatch startLach;

    public RaceConditionDemo(LibraryCatalog catalog, List<Book> books, CountDownLatch startLach) {
        this.catalog = catalog;
        this.books = books;
        this.startLach = startLach;
    }

    @Override
    public void run() {
        try {
            startLach.await();
            System.out.println("Thread reached: " + Thread.currentThread().getName());
            this.catalog.checkOut(books.getFirst().getIsbn());
        } catch (BookNotFoundException | InterruptedException | IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void main(String[] args) throws InterruptedException {
        LibraryCatalog catalog1 = new LibraryCatalog(new Strategies.SortByIsbn());
        BookFieldDAO fieldDAO = new BookFieldDAO();
        List<Book> books = fieldDAO.readAll(System.getenv("BOOKS_CSV"));
        for(Book b: books){
            catalog1.addBook(b);
        }
        CountDownLatch startLach = new CountDownLatch(1);
        RaceConditionDemo demo = new RaceConditionDemo(catalog1, books, startLach);


        Thread thread1 = new Thread(demo);
        Thread thread2 = new Thread(demo);
        Thread thread3 = new Thread(demo);
        Thread thread4 = new Thread(demo);
        Thread thread5 = new Thread(demo);

        for (Thread thread: new Thread[]{thread1, thread2, thread3, thread4, thread5}) {
            thread.start();
        }

        Thread.sleep(1000);
        System.out.println("--- Ready... Set... GO! ---");
        try{
            startLach.countDown();
        }catch (IllegalStateException e){
            System.out.println(e.getMessage());
        }

    }

}
