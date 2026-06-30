package com.practice;

import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/*
* Book class, constructor receives three params
* */
public class Book {
    private String isbn;
    private String title;
    private String author;
    private boolean checkedOut;

    public Book(String isbn, String title, String author) {
        setIsbn(isbn);
        setTitle(title);
        setAuthor(author);
        setCheckedOut(false);
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        if (isbn.length() >=10 && isbn.length() <=13){
            if(StringUtils.isNumeric(isbn)) {
                this.isbn = isbn;
            } else {
                throw new IllegalArgumentException("Invalid ISBN format, must be only digits");
            }
        } else{
            throw new IllegalArgumentException("Invalid ISBN length, must be between 10 and 13 digits");
        }

    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if(title.length() >= 3) {
            this.title = title;
        }else {
            throw new IllegalArgumentException("Invalid title, must be at least 3 characters long");
        }
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        if(author.length() >= 3){
            this.author = author;
        }else {
            throw new IllegalArgumentException("Invalid author, must be at least 3 characters long");
        }
    }

    public boolean isCheckedOut() {
        return checkedOut;
    }

    public void setCheckedOut(boolean checkedOut) {
        this.checkedOut = checkedOut;
    }

    @Override
    public String toString() {
        return "Book{" +
                "isbn='" + isbn + '\'' +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", checkedOut=" + checkedOut +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Book book = (Book) o;
        return Objects.equals(getIsbn(), book.getIsbn());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getIsbn());
    }
}