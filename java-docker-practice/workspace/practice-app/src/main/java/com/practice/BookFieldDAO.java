package com.practice;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvValidationException;
import com.opencsv.CSVReaderBuilder;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class BookFieldDAO {
    List<Book> readAll(String filePath){
        List<Book> books = new ArrayList<>();
        try(CSVReader br = new CSVReaderBuilder(new FileReader(filePath))
                .withSkipLines(1)
                .build()){

            String[] nextLine;
            while((nextLine = br.readNext()) != null){
                // print data
                try{
                    if (nextLine.length >= 3){
                        Book book = new Book(nextLine[0], nextLine[1], nextLine[2]);
                        books.add(book);
                    }
                }catch(IllegalArgumentException e){
                    System.out.println("Book creation failed");
                    System.out.println(e.getMessage());
                }
            }

        } catch (CsvValidationException | IOException e) {
            System.out.println("Warning: " + e.getMessage());
        }
        return books;
    }

    void writeFiltered(String filePath, List<Book> books){
        try(CSVWriter writer = new CSVWriter(new FileWriter(filePath))){
            String[] header = {"ISBN", "Title", "Author"};
            writer.writeNext(header);

            for(Book b: books){
                String[] row = {b.getIsbn(), b.getTitle(), b.getAuthor()};
                writer.writeNext(row);
            }

            System.out.println("CSV file created successfully.");
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
    }

}
