package com.practice;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

public class Strategies {
    static class SortByTitle  implements SortingStrategy{

        @Override
        public List<Book> sort(HashMap<String, Book> hashMap) {
            return hashMap.values().stream()
                    .sorted(Comparator.comparing(Book::getTitle))
                    .toList();
        }
    }

    static class SortByAuthor implements SortingStrategy{

        @Override
        public List<Book> sort(HashMap<String, Book> hashMap) {
            return hashMap.values().stream()
                            .sorted(Comparator.comparing(Book::getAuthor))
                            .toList();
        }
    }

    static class SortByIsbn implements SortingStrategy{

        @Override
        public List<Book> sort(HashMap<String, Book> hashMap) {
            return hashMap.values().stream()
                            .sorted(Comparator.comparing(Book::getIsbn))
                            .toList();
        }
    }
}
