package com.codecrew;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html");

        response.getWriter().println(
            "<html><body>" +
            "<h1>Login Page</h1>" +
            "<form action='login' method='post'>" +
            "Username: <input type='text' name='username' required><br><br>" +
            "Password: <input type='password' name='password' required><br><br>" +
            "<button type='submit'>Login</button>" +
            "</form>" +
            "</body></html>"
        );
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        response.setContentType("text/html");

        response.getWriter().println(
            "<h2>Login form submitted successfully!</h2>" +
            "<p>Username: " + username + "</p>"
        );
    }
}