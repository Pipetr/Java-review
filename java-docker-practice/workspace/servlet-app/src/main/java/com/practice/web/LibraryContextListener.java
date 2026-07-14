package com.practice.web;

import com.practice.*;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

@WebListener
public class LibraryContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce){
        BookFieldDAO bookFieldDAO = new BookFieldDAO();
        BulkImportService importService = new BulkImportService(bookFieldDAO);
        BookDAOImpl bookDAOImp = new BookDAOImpl();
        LibraryCatalog catalog = new LibraryCatalog(new Strategies.SortByIsbn(), bookDAOImp);
        Pattern pattern = Pattern.compile("^BOOKS(?:[0-9])?_CSV$");
        List<String> filePaths = System.getenv().entrySet().stream()
                .filter(entry -> pattern.matcher(entry.getKey()).matches())
                .map(Map.Entry::getValue).toList();
        List<Book> inventory = importService.importAll(filePaths);
        catalog.addBookBatch(inventory);
        sce.getServletContext().setAttribute("catalog", catalog);

    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        ServletContextListener.super.contextDestroyed(sce);
    }
}
