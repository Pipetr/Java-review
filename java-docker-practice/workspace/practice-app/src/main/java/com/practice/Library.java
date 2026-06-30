package com.practice;

import java.util.List;

public class Library {



    public static void main(String[] args) {
        LibraryCatalog catalog = new LibraryCatalog();
        catalog.addBook(new Book("0306406152", "Stephenwolf", "Hermann Hesse"));
        catalog.addBook(new Book("0306406152", "Different Title", "Different Author"));
        catalog.addBook(new Book("1234567890", "Another book", "Another Author"));

        // find a book by author
        List<Book> booksByAuthor = catalog.findByAuthor(" Hermann Hesse ");
        for(Book b: booksByAuthor){
            System.out.println(b.toString());
        }
        System.out.println("Books checked out: " + catalog.getBooks().stream().filter(Book::isCheckedOut).count());
        // check out a book
        String book = catalog.checkOut("0306406152");
        System.out.println(book + " Checked out");
        //catalog.checkOut("0306406152");
        System.out.println("Books checked out: " + catalog.getBooks().stream().filter(Book::isCheckedOut).count());
        // check in a book
        catalog.checkIn("0306406152");
        System.out.println("Books checked out: " + catalog.getBooks().stream().filter(Book::isCheckedOut).count());
        System.out.println(catalog.getBooks().toString());

        catalog.removeBook("9999999999");
    }

}
