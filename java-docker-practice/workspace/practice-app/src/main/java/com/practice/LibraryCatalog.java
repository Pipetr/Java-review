package com.practice;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class LibraryCatalog {
    private final ConcurrentHashMap<String, Book> books;
    private final Set<String> isbnsCheckedOut;
    private SortingStrategy sortingStrategy;
    private IBookDAO bookDao;

    public LibraryCatalog(SortingStrategy sortingStrategy) {
        books = new ConcurrentHashMap<>();
        isbnsCheckedOut = ConcurrentHashMap.newKeySet();
        this.sortingStrategy = sortingStrategy;
    }

    public LibraryCatalog(SortingStrategy sortingStrategy, IBookDAO bookDAO){
        this(sortingStrategy);
        this.bookDao = bookDAO;
    }

    public Set<String> getIsbnsCheckedOut() {
        return isbnsCheckedOut;
    }

    public List<Book> getBooks() {
        return books.values().stream().toList();
    }

    public void setSortingStrategy(SortingStrategy sortingStrategy){
        this.sortingStrategy = sortingStrategy;
    }

    public void addBook(Book newBook){
        // Check if the isbn is already in the books
        System.out.println("Adding a new book...");
        if(books.putIfAbsent(newBook.getIsbn(), newBook)==null){
            System.out.println("Book with ISBN " + newBook.getIsbn() + " has been added." );
            if(bookDao != null){ bookDao.save(newBook); }
        } else {
            System.out.println("Book with ISBN " + newBook.getIsbn() + " already exists.");
            System.out.println("Book has not been added");
        }
    }

    public void addBookBatch(List<Book> newBooks){
        List<Book> toInsert = new ArrayList<>();
        for (Book b: newBooks){
            if(books.putIfAbsent(b.getIsbn(), b) == null){
                toInsert.add(b);
            }
        }

        if(bookDao != null && !toInsert.isEmpty()){
            bookDao.saveAll(toInsert);
        }
        System.out.println("Books successfully added!");
    }

    public void removeBook(String isbn) throws BookNotFoundException {
        System.out.println("Removing book...");

        if(books.containsKey(isbn)) {
            this.books.remove(isbn);
            isbnsCheckedOut.remove(isbn);
            System.out.println("Book with ISBN " + isbn + " has been removed.");
            if(bookDao != null){
                bookDao.delete(isbn);
            }
            return;
        }
        throw new BookNotFoundException("The ISBN passed was not found");
    }

    public List<Book> findByAuthor(String author){
        return this.books.values().stream()
                .filter(book -> book.getAuthor().equalsIgnoreCase(author.trim()))
                .toList();
    }

    public void checkOut(String isbn) throws BookNotFoundException {
        // containsKey() is a good validation but, another thread could call 'remove' between this
        // and isbnChekedOut adding step, the checkout would success but the book would no longer exists
        if(this.books.containsKey(isbn)){
            if (!this.isbnsCheckedOut.add(isbn)) {
                throw new IllegalStateException("Book " + isbn + "is already checked Out");
            }else{
                if(bookDao != null){
                    try{
                        bookDao.checkOut(isbn);
                    }catch (IllegalStateException e){
                        this.isbnsCheckedOut.remove(isbn);
                        throw e;
                    }
                }
                System.out.println(Thread.currentThread().getName() + " checked out book with ISBN " +
                        isbn + " successfully.");
            }
        }else{
            throw new BookNotFoundException("Book with ISBN " + isbn + " not found.");
        }
    }

    public void checkIn(String isbn) throws  BookNotFoundException{
        if(this.books.containsKey(isbn)){
            if(this.isbnsCheckedOut.remove(isbn)){
                if(bookDao != null){
                    try{
                        bookDao.checkIn(isbn);
                    }catch (IllegalStateException e){
                        this.isbnsCheckedOut.add(isbn);
                        throw e;
                    }
                }
                System.out.println("Book checked in: " + isbn);
            }else{
                System.out.println("Book with ISBN " + isbn + " was not checked out.");
                throw new IllegalStateException("Book with ISBN " + isbn + " was not checked out.");
            }
        }else{
            throw new BookNotFoundException("Book with ISBN " + isbn + " was not found.");
        }
    }

    public List<Book> getAllBooksSorted(){
        List<Book> sortedBooks = new ArrayList<>();
        if(sortingStrategy != null){
           sortedBooks = sortingStrategy.sort(this.books.values().stream().toList());
        }
        return sortedBooks;
    }

}
