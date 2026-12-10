package com.demo.testng;

import com.demo.model.Product;
import com.demo.repository.DataStore;
import com.demo.servlet.ProductServlet;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class ProductServletTestNG extends ServletTestBase {

    private void productForm(String code, String name, String price, String qty, String category) {
        when(req.getParameter("code")).thenReturn(code);
        when(req.getParameter("name")).thenReturn(name);
        when(req.getParameter("price")).thenReturn(price);
        when(req.getParameter("quantity")).thenReturn(qty);
        when(req.getParameter("category")).thenReturn(category);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_TN_08: GET /products chua dang nhap -> redirect /login")
    public void getProductsWithoutLoginRedirects() throws Exception {
        when(req.getSession(false)).thenReturn(null);

        new ProductServlet().doGet(req, resp);

        verify(resp).sendRedirect("/login");
        verify(dispatcher, never()).forward(req, resp);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_TN_09: GET /products da dang nhap -> forward products.jsp kem 4 san pham")
    @SuppressWarnings("unchecked")
    public void getProductsLoggedInShowsList() throws Exception {
        loggedIn();

        new ProductServlet().doGet(req, resp);

        verify(req).setAttribute(eq("products"), argThat(list -> ((List<Product>) list).size() == 4));
        verify(req).getRequestDispatcher("/WEB-INF/views/products.jsp");
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_TN_10: GET action=delete id=1 -> xoa thanh cong")
    public void deleteExistingProduct() throws Exception {
        loggedIn();
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("1");

        new ProductServlet().doGet(req, resp);

        verify(req).setAttribute("success", "Xoa san pham thanh cong!");
        Assert.assertFalse(DataStore.getInstance().findProductById(1).isPresent());
    }

    @Test(groups = {"regression"}, description = "TC_TN_11: GET action=delete id=999 -> bao khong tim thay")
    public void deleteMissingProduct() throws Exception {
        loggedIn();
        when(req.getParameter("action")).thenReturn("delete");
        when(req.getParameter("id")).thenReturn("999");

        new ProductServlet().doGet(req, resp);

        verify(req).setAttribute("error", "Khong tim thay san pham de xoa");
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_TN_12: POST them san pham hop le -> thanh cong")
    public void createProductValid() throws Exception {
        loggedIn();
        productForm("sp010", "Webcam Logitech C920", "1500000", "12", "Phu kien");

        new ProductServlet().doPost(req, resp);

        verify(req).setAttribute("success", "Them san pham thanh cong!");
        Assert.assertTrue(DataStore.getInstance().findProductByCode("SP010").isPresent());
        verify(dispatcher).forward(req, resp);
    }

    @Test(groups = {"regression"}, description = "TC_TN_13: POST gia khong phai so -> bao loi dinh dang")
    public void createProductInvalidPrice() throws Exception {
        loggedIn();
        productForm("SP011", "San pham loi", "abc", "1", "Test");

        new ProductServlet().doPost(req, resp);

        verify(req).setAttribute("error", "Gia hoac so luong phai la so hop le");
        verify(req).setAttribute(eq("products"), anyList());
    }

    @Test(groups = {"regression"}, description = "TC_TN_14: POST chua dang nhap -> phai redirect /login (BR-PROD-01)")
    public void postWithoutLoginMustRedirect() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        productForm("SP012", "San pham trai phep", "100000", "1", "Test");

        new ProductServlet().doPost(req, resp);

        verify(resp).sendRedirect("/login");
        Assert.assertFalse(DataStore.getInstance().findProductByCode("SP012").isPresent(),
                "Nguoi chua dang nhap khong duoc phep them san pham");
    }

    @Test(groups = {"regression"}, description = "TC_TN_15: POST cap nhat voi field 'productId' (ten field cua form JSP) -> cap nhat SP001")
    public void updateUsingJspFieldName() throws Exception {
        loggedIn();
        when(req.getParameter("productId")).thenReturn("1");
        productForm("SP001", "Ban phim Keychron K2 Pro", "1950000", "15", "Phu kien");

        new ProductServlet().doPost(req, resp);

        verify(req).setAttribute("success", "Cap nhat san pham thanh cong!");
        Assert.assertEquals(DataStore.getInstance().findProductById(1).orElseThrow().getName(), "Ban phim Keychron K2 Pro");
    }
}
