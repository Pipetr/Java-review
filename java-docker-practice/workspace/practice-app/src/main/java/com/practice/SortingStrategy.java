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
     * @param itemsList is List of Book objects
     *
     * @return List of sorted books
     */
    List<Book> sort(List<Book> itemsList);
}
