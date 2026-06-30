package com.practice;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class LibraryCatalog {
    private final Collection<Book> books;

    public LibraryCatalog() {
        books = new ArrayList<>();
    }

    public Collection<Book> getBooks() {
        return books;
    }

    public void addBook(Book book){
        // Check if the isbn is already in the books
        System.out.println("Adding a new book...");
        if (books.isEmpty()){
            this.books.add(book);
            System.out.println("Book with ISBN " + book.getIsbn() + " has been added." );
            return;
        }
        try{
            for (Book b: this.books){
                if(!book.equals(b)){
                    this.books.add(book);
                    System.out.println("Book with ISBN " + book.getIsbn() + " has been added.");
                    break;
                }else{
                    System.out.println("Book with ISBN " + book.getIsbn() + " already exists.");
                    System.out.println("Book has not been added");
                }
            }
        }catch (Exception e){
            System.out.println(e.getMessage());
        }

    }

    public void removeBook(String isbn) throws BookNotFoundException {
        boolean bookExist = false;
        for (Book b: this.books){
            if(b.getIsbn().equals(isbn)){
                this.books.remove(b);
                System.out.println("Book with ISBN " + isbn + " has been removed.");
                bookExist = true;
                break;
            }
        }
        if (!bookExist) {
            throw new BookNotFoundException("Book with ISBN " + isbn + " was not found");
        }
    }

    public List<Book> findByAuthor(String author){
        return this.books.stream()
                .filter(b -> b.getAuthor().equals(author.trim()))
                .toList();
    }

    public String checkOut(String isbn) throws BookNotFoundException {
        for (Book b : this.books){
            if(b.getIsbn().equals(isbn)){
                if(b.isCheckedOut()){
                    throw new IllegalStateException("Book with ISBN " + isbn + " is already checked out.");
                }
                b.setCheckedOut(true);
                System.out.println("Book with ISBN " + isbn + " has been checked out.");
                return b.getTitle();
            }
        }
        throw new BookNotFoundException("Book with ISBN " + isbn + " was not found");
    }

    public void checkIn(String isbn) throws  BookNotFoundException{
        for (Book b: this.books){
            if(b.getIsbn().equals(isbn)) {
                if (!b.isCheckedOut()) {
                    throw new IllegalStateException("Book with ISBN " + isbn + " is not checked out.");
                }
                b.setCheckedOut(false);
                System.out.println("Book with ISBN " + isbn + " has been checked in.");
                return;
            }
        }
        throw new BookNotFoundException("Book with ISBN " + isbn + " was not found" );
    }

    public List<Book> getAllBooksSortedByTitle(){
        return this.books.stream().sorted(Comparator.comparing(Book::getTitle))
                .collect(Collectors.toList());
    }

}
