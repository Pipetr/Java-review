package com.practice;

import javax.xml.crypto.Data;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class BookDAOImpl implements IBookDAO{

    @Override
    public void save(Book book) {
        String sqlQuery = "INSERT INTO books (isbn, title, author) " +
                    "VALUES (?, ?, ?)";
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sqlQuery)){
            System.out.println("save method");
            pstmt.setString(1, book.getIsbn());
            pstmt.setString(2, book.getTitle());
            pstmt.setString(3, book.getAuthor());

            int rowsInserted = pstmt.executeUpdate();
            System.out.println("rowsInserted: " + rowsInserted);
        }catch (SQLException | NullPointerException e){
            System.out.println(e.getMessage());
        }
    }

    @Override
    public void saveAll(List<Book> books) {
        String sqlQuery = "INSERT INTO books (isbn, title, author) " +
                "VALUES (?, ?, ?)";
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sqlQuery)) {
            conn.setAutoCommit(false);

            int batchSize = 100;
            int count = 0;
            for (Book book: books){
                pstmt.setString(1, book.getIsbn());
                pstmt.setString(2, book.getTitle());
                pstmt.setString(3,book.getAuthor());

                pstmt.addBatch();

                if(++count % batchSize == 0){
                    pstmt.executeBatch();
                }
            }

            if(count % batchSize != 0){
                pstmt.executeBatch();
            }

            conn.commit();
            conn.setAutoCommit(true);
        } catch (SQLException e) {
            System.out.println("Batch insert failed, transaction rolled back automatically.");
            System.out.println(e.getMessage());
        }
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        String sqlQuery = "SELECT * FROM books WHERE isbn=?";
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sqlQuery)){
            System.out.println("findByIsbn method");
            pstmt.setString(1, isbn);
            try(ResultSet rs = pstmt.executeQuery()){
                while(rs.next()){
                    return Optional.of(new Book(
                                rs.getString("isbn"),
                                rs.getString("title"),
                                rs.getString("author")
                    ));
                }
                System.out.println("Book not found!");
                return Optional.empty();
            }catch (SQLException e){
                System.out.println(e.getMessage());
                return Optional.empty();
            }
        }catch(SQLException e){
            System.out.println(e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public List<Book> findByAuthor(String author) {
        String sqlQuery = "SELECT * FROM books WHERE author=?";
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sqlQuery)){
            pstmt.setString(1, author);
            List<Book> booksByAuthor = new ArrayList<>();
            try(ResultSet rs = pstmt.executeQuery()){
                while(rs.next()){
                    booksByAuthor.add(new Book(
                            rs.getString("isbn"),
                            rs.getString("title"),
                            rs.getString("author")
                    ));
                }
                if(!booksByAuthor.isEmpty()){
                    return booksByAuthor;
                }
                return  List.of();
            }catch (SQLException e){
                System.out.println(e.getMessage());
            }
        }catch (SQLException e){
            System.out.println(e.getMessage());
        }
        return List.of();
    }

    @Override
    public void delete(String isbn) {
        String sqlQuery = "DELETE FROM books WHERE isbn=?";
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sqlQuery)){
            pstmt.setString(1, isbn);
            int rowsDeleted = pstmt.executeUpdate();
            System.out.println("rows deleted: "+ rowsDeleted);
        }catch (SQLException e){
            System.out.println(e.getMessage());
        }
    }

    @Override
    public List<Book> findAll() {
        String sqlQuery = "SELECT * FROM books";
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sqlQuery)) {
            List<Book> resultBooks = new ArrayList<>();
            try(ResultSet rs = pstmt.executeQuery()){
                while(rs.next()){
                    resultBooks.add(new Book(
                            rs.getString("isbn"),
                            rs.getString("title"),
                            rs.getString("author")
                    ));
                }
                if(!resultBooks.isEmpty()){
                    return resultBooks;
                }
                return List.of();
            }catch (SQLException e ){
                System.out.println(e.getMessage());
            }
        }catch (SQLException e){
            System.out.println(e.getMessage());
        }
        return List.of();
    }

    public static void main(String[] args) {
        BookDAOImpl dao = new BookDAOImpl();
        Book book1 = new Book("0306406152", "Steppenwolf", "Hermann Hesse");
        //dao.save(book1);
        System.out.println(dao.findByIsbn("0306406152"));
    }
}
