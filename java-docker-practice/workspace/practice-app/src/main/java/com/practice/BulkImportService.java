package com.practice;


import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;

public class BulkImportService {
    private final BookFieldDAO bookDAO;


    public BulkImportService(BookFieldDAO bookDAO) {
        this.bookDAO = bookDAO;
    }

    public List<Book> importAll(List<String> filePaths) {
        if (filePaths == null || filePaths.isEmpty()) {
            System.out.println("Warning: no file paths provided to importAll");
            return new ArrayList<>();
        }
        List<Callable<List<Book>>> importTasks = new ArrayList<>(List.of());
        ExecutorService executor = Executors.newFixedThreadPool(filePaths.size());
        Set<Book> allBooks = new HashSet<>();
        for(String filePath: filePaths) {
            importTasks.add(
                    () -> bookDAO.readAll(filePath)
            );
        }

        try {
            List<Future<List<Book>>> futures = executor.invokeAll(importTasks);
            for(Future<List<Book>> future: futures){
                try{
                   List<Book> books = future.get();
                    allBooks.addAll(books);
                } catch (ExecutionException e){
                    System.out.println(e.getMessage());
                }
            }
        }catch (InterruptedException e){
            Thread.currentThread().interrupt();
        }finally {
            executor.shutdown();
        }
        return allBooks.stream().toList();
    }
}
