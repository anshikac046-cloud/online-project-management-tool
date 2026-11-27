package com.codecrew;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import dao.DatabaseConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/db-test")
public class DatabaseTestServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");

        try (Connection connection = DatabaseConnection.getConnection()) {

            response.getWriter().println(
                "<h1>Database Connected Successfully!</h1>"
            );

        } catch (SQLException e) {

    e.printStackTrace();

    response.getWriter().println(
        "<h1>Database Connection Failed!</h1>"
    );

    response.getWriter().println(
        "<pre>" + e.toString() + "</pre>"
    );
}
    }
}