package com.practice;

public class Library {



    public static void main(String[] args) {
        LibraryCatalog catalog = new LibraryCatalog();
        catalog.addBook(new Book("0306406152", "Stephenwolf", "Hermann Hesse"));
        catalog.addBook(new Book("0306406152", "Different Title", "Different Author"));
    }

}
