package com.practice;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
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
        }catch (SQLException e){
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
        String sqlQuery = "SELECT * FROM books WHERE UPPER(author)= UPPER(?)";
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
                return booksByAuthor;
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
            conn.setAutoCommit(false);
            pstmt.setString(1, isbn);
            int rowsDeleted = pstmt.executeUpdate();
            if(rowsDeleted == 0){
                throw new BookNotFoundException();
            }
            System.out.println("rows deleted: "+ rowsDeleted);
            conn.commit();
        }catch (SQLException | BookNotFoundException e){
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
                return resultBooks;
            }catch (SQLException e ){
                System.out.println(e.getMessage());
            }
        }catch (SQLException e){
            System.out.println(e.getMessage());
        }
        return List.of();
    }

    @Override
    public void checkOut(String isbn) throws IllegalStateException {
        String sqlQuery = "INSERT INTO checked_out (isbn) VALUES(?)";
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sqlQuery)) {
            conn.setAutoCommit(false);
            pstmt.setString(1, isbn);
            int rowInserted = pstmt.executeUpdate();
            if(rowInserted != 0){
                conn.commit();
                System.out.println("Book" + isbn + " checked out!");
            }
        }catch (SQLException e){
            if(e.getErrorCode() == 1){
                throw new IllegalStateException("Book " + isbn + "is already checked out.");
            }
            throw new IllegalStateException("Checkout failed: " + e.getMessage());
        }
    }

    @Override
    public void checkIn(String isbn) throws IllegalStateException {
        String sqlQuery = "DELETE FROM checked_out WHERE isbn=?";
        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sqlQuery)){
            conn.setAutoCommit(false);
            pstmt.setString(1, isbn);
            int rowsDeleted = pstmt.executeUpdate();
            if(rowsDeleted == 0){
                throw new IllegalStateException("Book with ISBN " + isbn + " is not checked out.");
            }
            System.out.println("Book checked in.");
            conn.commit();
        }catch (SQLException e){
            System.out.println(e.getMessage());
            throw new IllegalStateException("Check in failed: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        BookDAOImpl dao = new BookDAOImpl();
        //Book book1 = new Book("0306406152", "Steppenwolf", "Hermann Hesse");
//        Book book1 = new Book("0140449116","Crime and Punishment","Fyodor Dostoevsky");
//        Book book2 = new Book("0306406152","Steppenwolf","Hermann Hesse");
//        List<Book> book3 =  new ArrayList<>();
//        book3.add(new Book("9780060935467","To Kill a Mockingbird","Harper Lee"));
//        book3.add(new Book("9780061122415","The Alchemist","Paulo Coelho"));
//        book3.add(new Book("9780156012195","The Little Prince","Antoine de Saint-Exupéry"));
//        book3.add(new Book("9780399590504","Educated","Tara Westover"));
//        book3.add(new Book("9780452526279","Nineteen Eighty-Four","George Orwell"));
//        book3.add(new Book("9780547928227","The Hobbit","J.R.R. Tolkien"));
//        book3.add(new Book("9780735211292","Atomic Habits","James Clear"));
//        book3.add(new Book("9780743273565","The Great Gatsby","F. Scott Fitzgerald"));
//        book3.add(new Book("9781476746583","All the Light We Cannot See","Anthony Doerr"));
//        book3.add(new Book("9781619634442","A Court of Thorns and Roses","Sarah J. Maas"));
//
//        dao.save(book1);
//        dao.save(book1);
//        dao.saveAll(book3);
//        System.out.println(dao.findByIsbn("0306406152"));
//        System.out.println(dao.findByAuthor("james clear"));
        List<Book> allBooks = dao.findAll();
        allBooks.forEach(System.out::println);
        //dao.delete("9781619634442");
    }
}
