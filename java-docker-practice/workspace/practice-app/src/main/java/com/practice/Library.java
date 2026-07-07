package com.practice;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class Library {



    public static void main(String[] args) throws BookNotFoundException, InterruptedException {
        LibraryCatalog catalogByIsbn = new LibraryCatalog(new Strategies.SortByIsbn());
        BookFieldDAO fieldDAO = new BookFieldDAO();
        BulkImportService bulkImportService = new BulkImportService(fieldDAO);
        Pattern pattern = Pattern.compile("^BOOKS(?:[0-9])?_CSV$");
        List<String> filePaths = System.getenv().entrySet().stream()
                .filter(entry -> pattern.matcher(entry.getKey()).matches())
                .map(Map.Entry::getValue).toList();

        List<Book> books = bulkImportService.importAll(filePaths);

        for(Book b: books){
            catalogByIsbn.addBook(b);
        }


        for(int i=0; i <= books.size()-1; i++){
            if(i % 2 != 0){
                catalogByIsbn.checkOut(books.get(i).getIsbn());
            }
        }

        ReturnDesk returnDesk = new ReturnDesk(catalogByIsbn);
        List<Book> booksByIsbn = catalogByIsbn.getAllBooksSorted();
        try{
            for(String bookIsbn: catalogByIsbn.getIsbnsCheckedOut()){
                returnDesk.returnBook(bookIsbn);
            }
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
        }finally {
            returnDesk.shutdown();
            returnDesk.waitForDrain();
            Thread.sleep(2000);
        }
    }

}
