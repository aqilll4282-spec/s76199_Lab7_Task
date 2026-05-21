package com.lab.controller;

import com.lab.bean.StudentBean;
import com.lab.dao.StudentDAO;

import java.io.IOException;
import java.io.InputStream;

import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;

@MultipartConfig(maxFileSize = 16177215) // max 16MB
public class UserServlet extends HttpServlet {

    private StudentDAO studentDAO = new StudentDAO();

    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String action = request.getParameter("action");

        // ================= REGISTER =================

        if ("register".equals(action)) {

            StudentBean newStudent = new StudentBean();

            newStudent.setMatricNo(
                    request.getParameter("matricNo"));

            newStudent.setFullname(
                    request.getParameter("fullname"));

            newStudent.setPassword(
                    request.getParameter("password"));

            InputStream inputStream = null;

            Part filePart =
                    request.getPart("profileImage");

            if (filePart != null && filePart.getSize() > 0) {

                inputStream =
                        filePart.getInputStream();

            }

            boolean isSuccess =
                    studentDAO.registerStudent(
                            newStudent,
                            inputStream
                    );

            if (isSuccess) {

                response.getWriter().println(
                        "<h2>Registration Successful!</h2>"
                        + "<a href='login.html'>"
                        + "Login Here"
                        + "</a>"
                );

            } else {

                response.getWriter().println(
                        "<h2>Registration Failed!</h2>"
                );

            }

        }

        // ================= LOGIN =================

        else if ("login".equals(action)) {

            String matric =
                    request.getParameter("matricNo");

            String pass =
                    request.getParameter("password");

            StudentBean student =
                    studentDAO.loginStudent(
                            matric,
                            pass
                    );

            if (student != null) {

                HttpSession session =
                        request.getSession();

                // Store object
                session.setAttribute(
                        "loggedUser",
                        student
                );

                // Store matric for Subject module
                session.setAttribute(
                        "matricNo",
                        student.getMatricNo()
                );

                response.sendRedirect(
                        "dashboard.jsp"
                );

            } else {

                response.getWriter().println(
                        "<h2>Invalid Credentials!</h2>"
                        + "<a href='login.html'>"
                        + "Try Again"
                        + "</a>"
                );

            }

        }

    }

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String action =
                request.getParameter("action");

        HttpSession session =
                request.getSession(false);

        // ================= LOGOUT =================

        if ("logout".equals(action)) {

            if (session != null) {

                session.invalidate();

            }

            response.sendRedirect(
                    "login.html"
            );

        }

        // ================= DELETE ACCOUNT =================

        else if ("delete".equals(action)) {

            if (session != null
                    && session.getAttribute(
                            "loggedUser") != null) {

                StudentBean user =
                        (StudentBean) session.getAttribute(
                                "loggedUser"
                        );

                studentDAO.deleteStudent(
                        user.getMatricNo()
                );

                session.invalidate();

            }

            response.sendRedirect(
                    "register.html"
            );

        }

    }

}