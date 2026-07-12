package com.practice;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

public class LibrarySystem {
    public static void main(String[] args) throws InterruptedException {
        BookFieldDAO bookDao = new BookFieldDAO();
        BookDAOImpl bookDaoImp = new BookDAOImpl();
        LibraryCatalog catalog = new LibraryCatalog(new Strategies.SortByIsbn(), bookDaoImp);
        BulkImportService bulkLoader = new BulkImportService(bookDao);
        Pattern pattern = Pattern.compile("^BOOKS(?:[0-9])?_CSV$");
        List<String> filePaths = System.getenv().entrySet().stream()
                .filter(entry -> pattern.matcher(entry.getKey()).matches())
                .map(Map.Entry::getValue).toList();
        ReturnDesk returnDesk = new ReturnDesk(catalog);
        List<Book> inventory = bulkLoader.importAll(filePaths);
        catalog.addBookBatch(inventory);

        Thread patron1 = new Thread(getRunnable(catalog, returnDesk), "Patron-1");
        Thread patron2 = new Thread(getRunnable(catalog, returnDesk), "Patron-2");
        Thread patron3 = new Thread(getRunnable(catalog, returnDesk), "Patron-3");
        Thread patron4 = new Thread(getRunnable(catalog, returnDesk), "Patron-4");
        Thread patron5 = new Thread(getRunnable(catalog, returnDesk), "Patron-5");

        for (Thread thread: new Thread[]{patron1,patron2,patron3,patron4,patron5}){
            thread.start();
        }
        for (Thread thread: new Thread[]{patron1,patron2,patron3}){
            thread.join();
        }
        returnDesk.shutdown();
        returnDesk.waitForDrain();

        System.out.println("=== Final State ===");
        System.out.println("Books still checked out: " + catalog.getIsbnsCheckedOut().size());
    }

    private static Runnable getRunnable(LibraryCatalog catalog, ReturnDesk returnDesk) {
        return () -> {
            Book randomBook = getRandomBook(catalog);
            boolean checkedOut = false;
            try {
                catalog.checkOut(randomBook.getIsbn());
                checkedOut = true;
            }catch (BookNotFoundException | IllegalStateException e) {
                System.out.println(Thread.currentThread().getName() + " could not check out: " + e.getMessage());
            }
            try{
                if(checkedOut){
                    Thread.sleep(ThreadLocalRandom.current().nextInt(1500)+500);
                    returnDesk.returnBook(randomBook.getIsbn());
                }
            }catch(InterruptedException e){
                System.out.println(e.getMessage());
                Thread.currentThread().interrupt();
            }

        };
    }

    private static Book getRandomBook(LibraryCatalog catalog){
        Random rand = new Random();
        int anyInt = rand.nextInt(catalog.getBooks().size());
        return catalog.getBooks().get(anyInt);
    }
}
