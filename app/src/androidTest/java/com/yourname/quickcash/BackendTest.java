package com.yourname.quickcash;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.yourname.quickcash.database.ProductDAO;
import com.yourname.quickcash.database.SaleDAO;
import com.yourname.quickcash.models.Product;
import com.yourname.quickcash.models.Sale;
import com.yourname.quickcash.models.SaleItem;
import com.yourname.quickcash.utils.CurrencyUtils;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class BackendTest {

    private Context context;
    private ProductDAO productDAO;
    private SaleDAO saleDAO;

    @Before
    public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        context.deleteDatabase("quickcash.db");
        productDAO = new ProductDAO(context);
        saleDAO = new SaleDAO(context);
    }

    @After
    public void tearDown() {
        context.deleteDatabase("quickcash.db");
    }

    @Test
    public void testCurrencyUtils() {
        assertEquals("$8.50", CurrencyUtils.formatCurrency(8.5));
        assertEquals("$10.00", CurrencyUtils.formatCurrency(10.0));
    }

    @Test
    public void testProductDAO() {
        Product p = new Product("Coffee", "Beverage", "Cup", 3.50, 50);
        long id = productDAO.insertProduct(p);
        assertTrue(id > 0);

        Product retrieved = productDAO.getProductById((int) id);
        assertNotNull(retrieved);
        assertEquals("Coffee", retrieved.getName());
        assertEquals(50, retrieved.getStockQuantity());

        retrieved.setPrice(4.00);
        assertTrue(productDAO.updateProduct(retrieved));

        List<Product> searchResults = productDAO.searchProducts("Cof");
        assertEquals(1, searchResults.size());

        assertTrue(productDAO.updateStock((int) id, 45));
        Product updated = productDAO.getProductById((int) id);
        assertEquals(45, updated.getStockQuantity());
    }

    @Test
    public void testSaleDAOAndTransaction() {
        Product p1 = new Product("Apple", "Fruit", "Piece", 1.00, 100);
        Product p2 = new Product("Bread", "Bakery", "Loaf", 2.50, 20);

        long p1Id = productDAO.insertProduct(p1);
        long p2Id = productDAO.insertProduct(p2);

        String code = saleDAO.generateTransactionCode();
        assertEquals("QC-0001", code);

        Sale sale = new Sale(code, "2025-02-17 12:00:00", 6.00, "Cash", 10.00, 4.00);
        List<SaleItem> items = new ArrayList<>();
        items.add(new SaleItem((int) p1Id, "Apple", 1, 1.00));
        items.add(new SaleItem((int) p2Id, "Bread", 2, 2.50));

        long saleId = saleDAO.insertSale(sale, items);
        assertTrue(saleId > 0);

        // Verify stock deducted
        Product p1After = productDAO.getProductById((int) p1Id);
        Product p2After = productDAO.getProductById((int) p2Id);
        assertEquals(99, p1After.getStockQuantity());
        assertEquals(18, p2After.getStockQuantity());

        // Verify sale retrieval
        Sale retrievedSale = saleDAO.getSaleById((int) saleId);
        assertNotNull(retrievedSale);
        assertEquals("QC-0001", retrievedSale.getTransactionCode());

        List<SaleItem> retrievedItems = saleDAO.getSaleItemsBySaleId((int) saleId);
        assertEquals(2, retrievedItems.size());
    }
}
