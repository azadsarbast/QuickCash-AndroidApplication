package com.yourname.quickcash.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.yourname.quickcash.models.Product;

import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    private final DBHelper dbHelper;

    public ProductDAO(Context context) {
        this.dbHelper = new DBHelper(context);
    }

    public long insertProduct(Product product) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", product.getName());
        values.put("category", product.getCategory());
        values.put("unit", product.getUnit());
        values.put("price", product.getPrice());
        values.put("stock_quantity", product.getStockQuantity());

        long id = db.insert("products", null, values);
        if (id != -1) {
            product.setId((int) id);
        }
        return id;
    }

    public boolean updateProduct(Product product) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("name", product.getName());
        values.put("category", product.getCategory());
        values.put("unit", product.getUnit());
        values.put("price", product.getPrice());
        values.put("stock_quantity", product.getStockQuantity());

        int rows = db.update("products", values, "id = ?", new String[]{String.valueOf(product.getId())});
        return rows > 0;
    }

    public boolean deleteProduct(int id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rows = db.delete("products", "id = ?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public Product getProductById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        return getProductById(db, id);
    }

    public Product getProductById(SQLiteDatabase db, int id) {
        Cursor cursor = null;
        try {
            cursor = db.query("products", null, "id = ?", new String[]{String.valueOf(id)}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                return cursorToProduct(cursor);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return null;
    }

    public List<Product> getAllProducts() {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query("products", null, null, null, null, null, "name ASC");
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(cursorToProduct(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        if (list.isEmpty()) {
            seedSampleProducts();
            return getAllProductsInternal();
        }
        return list;
    }

    private List<Product> getAllProductsInternal() {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query("products", null, null, null, null, null, "name ASC");
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(cursorToProduct(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return list;
    }

    private void seedSampleProducts() {
        insertProduct(new Product("Whole milk", "Dairy", "bottle", 3.50, 20));
        insertProduct(new Product("Sourdough bread", "Bakery", "loaf", 2.50, 15));
        insertProduct(new Product("Fresh Eggs", "Dairy", "carton", 4.00, 30));
        insertProduct(new Product("Organic Coffee", "Beverages", "bag", 12.00, 10));
    }

    public List<Product> searchProducts(String query) {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query("products", null, "name LIKE ?", new String[]{"%" + query + "%"}, null, null, "name ASC");
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(cursorToProduct(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return list;
    }

    public boolean updateStock(int productId, int newQuantity) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        return updateStock(db, productId, newQuantity);
    }

    public boolean updateStock(SQLiteDatabase db, int productId, int newQuantity) {
        ContentValues values = new ContentValues();
        values.put("stock_quantity", newQuantity);
        int rows = db.update("products", values, "id = ?", new String[]{String.valueOf(productId)});
        return rows > 0;
    }

    private Product cursorToProduct(Cursor cursor) {
        int idIndex = cursor.getColumnIndexOrThrow("id");
        int nameIndex = cursor.getColumnIndexOrThrow("name");
        int categoryIndex = cursor.getColumnIndexOrThrow("category");
        int unitIndex = cursor.getColumnIndexOrThrow("unit");
        int priceIndex = cursor.getColumnIndexOrThrow("price");
        int stockIndex = cursor.getColumnIndexOrThrow("stock_quantity");

        return new Product(
                cursor.getInt(idIndex),
                cursor.getString(nameIndex),
                cursor.getString(categoryIndex),
                cursor.getString(unitIndex),
                cursor.getDouble(priceIndex),
                cursor.getInt(stockIndex)
        );
    }
}
