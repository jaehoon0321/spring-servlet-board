package com.ssg.springservletboard.controller;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet(name = "postsNewServlet", urlPatterns = "/posts/new")
public class PostsNewServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        System.out.println("제목/작성자/내용");

        req.setAttribute("formActionType", "writeForm");
        req.getRequestDispatcher("/WEB-INF/views/form.jsp").forward(req, resp);
    }
}