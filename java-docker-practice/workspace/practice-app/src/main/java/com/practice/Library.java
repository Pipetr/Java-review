package com.practice;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class Library {



    public static void main(String[] args) throws BookNotFoundException {
        LibraryCatalog catalogByAuthor = new LibraryCatalog(new Strategies.SortByAuthor());
        LibraryCatalog catalogByTitle = new LibraryCatalog(new Strategies.SortByTitle());
        LibraryCatalog catalogByIsbn = new LibraryCatalog(new Strategies.SortByIsbn());
        BookFieldDAO fieldDAO = new BookFieldDAO();
        BulkImportService bulkImportService = new BulkImportService(fieldDAO);
        Pattern pattern = Pattern.compile("^BOOKS(?:[0-9])?_CSV$");
        List<String> filePaths = System.getenv().entrySet().stream()
                .filter(entry -> pattern.matcher(entry.getKey()).matches())
                .map(Map.Entry::getValue).toList();

        List<Book> books = bulkImportService.importAll(filePaths);
        System.out.println(books);
        for(Book b: books){
            catalogByAuthor.addBook(b);
            catalogByTitle.addBook(b);
            catalogByIsbn.addBook(b);
        }

        String baseFilePath = System.getenv("BOOKS_CSV_SORTED");
        List<Book> booksByIsbn = catalogByIsbn.getAllBooksSorted();
        List<Book> booksByTitle = catalogByTitle.getAllBooksSorted();
        List<Book> booksByAuthor = catalogByAuthor.getAllBooksSorted();


        fieldDAO.writeFiltered(baseFilePath+"sort_by_isbn.csv",  booksByIsbn);
        fieldDAO.writeFiltered(baseFilePath+"sort_by_title.csv", booksByTitle);
        fieldDAO.writeFiltered(baseFilePath+"sort_by_Author.csv", booksByAuthor);

        // find a book by author
//        List<Book> booksByAuthor = catalogByAuthor.findByAuthor(" Hermann Hesse ");
//        for(Book b: booksByAuthor){
//            System.out.println("books found for " + b.getAuthor() + ": " + b.getTitle());
//        }

        // check out a book
//        catalogByAuthor.checkOut("0306506152");

//        System.out.println("sorting books by author: ");
//        List<Book> sortedBooksByAuthor = catalogByAuthor.getAllBooksSorted();
//        for(Book b: sortedBooksByAuthor){
//            System.out.println(b.toString());
//        }

//        System.out.println("sorting books by title: ");
//        List<Book> sortedBooksByTitle = catalogByTitle.getAllBooksSorted();
//        for (Book b: sortedBooksByTitle){
//            System.out.println(b.toString());
//        }

//        System.out.println("sorting books by Isbn:");
//        List<Book> sortedBooksByIsbn = catalogByIsbn.getAllBooksSorted();
//        for (Book b: sortedBooksByIsbn){
//            System.out.println(b.toString());
//        }
    }

}
