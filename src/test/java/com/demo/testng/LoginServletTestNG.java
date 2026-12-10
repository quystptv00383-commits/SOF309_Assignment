package com.demo.testng;

import com.demo.model.User;
import com.demo.servlet.LoginServlet;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class LoginServletTestNG extends ServletTestBase {

    @Test(groups = {"smoke", "regression"}, description = "TC_TN_01: Login hop le -> luu session, redirect /products")
    public void loginValidRedirectsToProducts() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Admin@123");

        new LoginServlet().doPost(req, resp);

        verify(session).setAttribute(eq("currentUser"), any(User.class));
        verify(resp).sendRedirect("/products");
    }

    @Test(groups = {"regression"}, description = "TC_TN_02: Sai mat khau -> forward login.jsp kem loi")
    public void loginWrongPasswordShowsError() throws Exception {
        when(req.getParameter("username")).thenReturn("admin");
        when(req.getParameter("password")).thenReturn("Sai@123");

        new LoginServlet().doPost(req, resp);

        verify(req).setAttribute("error", "Mat khau khong chinh xac");
        verify(req).getRequestDispatcher("/WEB-INF/views/login.jsp");
        verify(dispatcher).forward(req, resp);
        verify(resp, never()).sendRedirect(anyString());
    }

    @Test(groups = {"regression"}, description = "TC_TN_03: Tai khoan bi khoa -> bao loi, khong tao session")
    public void loginLockedUserShowsError() throws Exception {
        when(req.getParameter("username")).thenReturn("lockeduser");
        when(req.getParameter("password")).thenReturn("Lock@123");

        new LoginServlet().doPost(req, resp);

        verify(req).setAttribute("error", "Tai khoan da bi khoa");
        verify(session, never()).setAttribute(eq("currentUser"), any());
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_TN_04: GET /login?registered=true -> hien thong bao dang ky thanh cong")
    public void getLoginAfterRegisterShowsSuccess() throws Exception {
        when(req.getParameter("registered")).thenReturn("true");

        new LoginServlet().doGet(req, resp);

        verify(req).setAttribute("success", "Dang ky thanh cong! Vui long dang nhap.");
        verify(dispatcher).forward(req, resp);
    }
}
