package com.practice;

import java.util.List;
import java.util.Optional;

public interface IBookDAO {
    void save(Book book);
    void saveAll(List<Book> books);
    Optional<Book> findByIsbn(String isbn);
    List<Book> findByAuthor(String author);
    void delete(String isbn);
    List<Book> findAll();
    void checkOut(String isbn) throws IllegalStateException;
    void checkIn(String isbn) throws IllegalStateException;
    void checkOutViaProcedure(String isbn, int borrowerId) throws IllegalStateException;
}
