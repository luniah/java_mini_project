package com.codes.web;

import com.codes.dao.UserDAO;
import com.codes.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/users")
public class UserServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<title>User Manager</title>");
        out.println("<style>table, th, td { border: 1px solid #ccc; border-collapse: collapse; padding: 8px; }</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h1>User Management</h1>");

        out.println("<form method='post'>");
        out.println("Name: <input type='text' name='name' required style='padding:5px;'><br><br>");
        out.println("Email: <input type='email' name='email' required style='padding:5px;'><br><br>");
        out.println("<input type='submit' value='Add User' style='padding:8px 15px;'>");
        out.println("</form>");

        out.println("<hr>");

        out.println("<h2>Users List</h2>");
        out.println("<table>");
        out.println("<tr><th>ID</th><th>Name</th><th>Email</th><th>Action</th></tr>");

        userDAO.getAllUsers().forEach(user -> {
            out.println("<tr>");
            out.println("<td>" + user.getId() + "</td>");
            out.println("<td>" + escapeHtml(user.getName()) + "</td>");
            out.println("<td>" + escapeHtml(user.getEmail()) + "</td>");
            out.println("<td>");
            out.println("<form method='post' style='display:inline;' onsubmit='return confirm(\"Delete user " + escapeHtml(user.getName()) + "?\");'>");
            out.println("<input type='hidden' name='action' value='delete'>");
            out.println("<input type='hidden' name='id' value='" + user.getId() + "'>");
            out.println("<button type='submit' style='color:red; background:none; border:none; cursor:pointer;'>Delete</button>");
            out.println("</form>");
            out.println("</td>");
            out.println("</tr>");
        });

        out.println("</table>");
        out.println("</body>");
        out.println("</html>");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if ("delete".equals(action)) {
            String idStr = request.getParameter("id");
            if (idStr != null && !idStr.isEmpty()) {
                try {
                    userDAO.deleteUser(Long.parseLong(idStr));
                } catch (NumberFormatException e) {

                }
            }
        } else {
            String name = request.getParameter("name");
            String email = request.getParameter("email");
            if (name != null && email != null && !name.trim().isEmpty() && !email.trim().isEmpty()) {
                User user = new User();
                user.setName(name.trim());
                user.setEmail(email.trim());
                userDAO.addUser(user);
            }
        }
        response.sendRedirect(request.getContextPath() + "/users");
    }

    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}