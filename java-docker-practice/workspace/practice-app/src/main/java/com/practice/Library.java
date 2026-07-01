package com.practice;

import java.util.List;

public class Library {



    public static void main(String[] args) throws BookNotFoundException {
        LibraryCatalog catalog = new LibraryCatalog();
        catalog.addBook(new Book("0306406152", "Stephenwolf", "Hermann Hesse"));
        catalog.addBook(new Book("0306406152", "Different Title", "Different Author"));
        catalog.addBook(new Book("1234567890", "Another book", "Another Author"));

        // find a book by author
        List<Book> booksByAuthor = catalog.findByAuthor(" Hermann Hesse ");
        for(Book b: booksByAuthor){
            System.out.println("books found for " + b.getAuthor() + ": " + b.getTitle());
        }

        // check out a book
        catalog.checkOut("0306406152");

        //catalog.checkOut("0306406152");
        for(Book b: catalog.getAllBooksSortedByTitle()){
            System.out.println(b.toString());
        }
        // check in a book
        catalog.checkIn("0306406152");
        for(Book b: catalog.getAllBooksSortedByTitle()){
            System.out.println(b.toString());
        }

        catalog.removeBook("1234567890");
        for(Book b: catalog.getAllBooksSortedByTitle()){
            System.out.println(b.toString());
        }
        catalog.removeBook("9999999999");
    }

}
