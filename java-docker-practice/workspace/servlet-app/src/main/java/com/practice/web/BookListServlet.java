package com.practice.web;

import com.practice.Book;
import com.practice.LibraryCatalog;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/books")
public class BookListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        LibraryCatalog catalog = (LibraryCatalog)
                req.getServletContext().getAttribute("catalog");
        if(catalog == null){
            resp.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                    "Library catalog not available");
            return;
        }
        List<Book> books = catalog.getAllBooksSorted();
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        out.println("<h1>Hello from BookListServlet!</h1>");
        out.println("<ul>");
        for(Book b: books){
            out.println("<li>" + b.getTitle() + " by " + b.getAuthor() + "</li>");
        }
        out.println("</ul>");
        out.flush();

    }
}
