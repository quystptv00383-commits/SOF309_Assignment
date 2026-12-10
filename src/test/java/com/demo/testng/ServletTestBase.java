package com.demo.testng;

import com.demo.repository.DataStore;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Khung chung: reset du lieu + mock HttpServletRequest/Response/Session/RequestDispatcher.
 */
public abstract class ServletTestBase {
    protected HttpServletRequest req;
    protected HttpServletResponse resp;
    protected HttpSession session;
    protected RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUpMocks() {
        DataStore.getInstance().reset();
        req = mock(HttpServletRequest.class);
        resp = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);
        when(req.getContextPath()).thenReturn("");
        when(req.getSession(true)).thenReturn(session);
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);
    }

    /** Gia lap nguoi dung da dang nhap (session co currentUser). */
    protected void loggedIn() {
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(DataStore.getInstance().getUsers().get(0));
    }
}
