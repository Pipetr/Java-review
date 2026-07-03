package com.practice;

import java.util.List;

/**
 * Sorting Strategy interface:
 * Has a sort method that takes a HashMap of books
 */
public interface SortingStrategy {
    /**
     * Sort method
     *
     * @param itemsList is HashMap of:
     *                  - Key: String representing the book's title
     *                  - Value: Book object
     * @return List of sorted books
     */
    List<Book> sort(List<Book> itemsList);
}
