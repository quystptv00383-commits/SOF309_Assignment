package com.demo.testng;

import com.demo.repository.DataStore;
import com.demo.servlet.RegisterServlet;
import org.testng.Assert;
import org.testng.annotations.Test;

import static org.mockito.Mockito.*;

public class RegisterServletTestNG extends ServletTestBase {

    private void form(String username, String email, String password, String confirm) {
        when(req.getParameter("username")).thenReturn(username);
        when(req.getParameter("email")).thenReturn(email);
        when(req.getParameter("password")).thenReturn(password);
        when(req.getParameter("confirmPassword")).thenReturn(confirm);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_TN_05: Dang ky hop le -> redirect /login?registered=true")
    public void registerValidRedirects() throws Exception {
        form("tester01", "tester01@fpt.edu.vn", "Test@123", "Test@123");

        new RegisterServlet().doPost(req, resp);

        verify(resp).sendRedirect("/login?registered=true");
        Assert.assertTrue(DataStore.getInstance().findUserByUsername("tester01").isPresent());
    }

    @Test(groups = {"regression"}, description = "TC_TN_06: Confirm password khong khop -> forward register.jsp kem loi")
    public void registerConfirmMismatch() throws Exception {
        form("tester02", "tester02@fpt.edu.vn", "Test@123", "Test@999");

        new RegisterServlet().doPost(req, resp);

        verify(req).setAttribute("error", "Xac nhan mat khau khong khop");
        verify(req).getRequestDispatcher("/WEB-INF/views/register.jsp");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_TN_07: Username da ton tai -> bao loi, giu lai username/email")
    public void registerDuplicateUsername() throws Exception {
        form("sinhvien", "khac@fpt.edu.vn", "Test@123", "Test@123");

        new RegisterServlet().doPost(req, resp);

        verify(req).setAttribute("error", "Username da ton tai");
        verify(req).setAttribute("username", "sinhvien");
        verify(req).setAttribute("email", "khac@fpt.edu.vn");
        verify(resp, never()).sendRedirect(anyString());
    }
}
