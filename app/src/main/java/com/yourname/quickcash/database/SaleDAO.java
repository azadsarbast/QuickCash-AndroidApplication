package com.yourname.quickcash.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.yourname.quickcash.models.Product;
import com.yourname.quickcash.models.Sale;
import com.yourname.quickcash.models.SaleItem;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SaleDAO {
    private final DBHelper dbHelper;
    private final ProductDAO productDAO;

    public SaleDAO(Context context) {
        this.dbHelper = new DBHelper(context);
        this.productDAO = new ProductDAO(context);
    }

    public long insertSale(Sale sale, List<SaleItem> items) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long saleId = -1;
        db.beginTransaction();
        try {
            ContentValues saleValues = new ContentValues();
            saleValues.put("transaction_code", sale.getTransactionCode());
            saleValues.put("date_time", sale.getDateTime());
            saleValues.put("total", sale.getTotal());
            saleValues.put("payment_method", sale.getPaymentMethod());
            saleValues.put("amount_received", sale.getAmountReceived());
            saleValues.put("change_returned", sale.getChangeReturned());

            saleId = db.insert("sales", null, saleValues);
            if (saleId != -1) {
                sale.setId((int) saleId);
                for (SaleItem item : items) {
                    ContentValues itemValues = new ContentValues();
                    itemValues.put("sale_id", saleId);
                    itemValues.put("product_id", item.getProductId());
                    itemValues.put("product_name", item.getProductName());
                    itemValues.put("quantity", item.getQuantity());
                    itemValues.put("unit_price", item.getUnitPrice());

                    long itemId = db.insert("sale_items", null, itemValues);
                    if (itemId != -1) {
                        item.setId((int) itemId);
                    }
                    item.setSaleId((int) saleId);

                    Product product = productDAO.getProductById(db, item.getProductId());
                    if (product != null) {
                        int updatedStock = product.getStockQuantity() - item.getQuantity();
                        productDAO.updateStock(db, item.getProductId(), updatedStock);
                    }
                }
                db.setTransactionSuccessful();
            }
        } finally {
            db.endTransaction();
        }
        return saleId;
    }

    public boolean deleteSale(int saleId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("sale_items", "sale_id = ?", new String[]{String.valueOf(saleId)});
            int rows = db.delete("sales", "id = ?", new String[]{String.valueOf(saleId)});
            if (rows > 0) {
                db.setTransactionSuccessful();
                return true;
            }
        } finally {
            db.endTransaction();
        }
        return false;
    }

    public Sale getSaleById(int id) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query("sales", null, "id = ?", new String[]{String.valueOf(id)}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                return cursorToSale(cursor);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return null;
    }

    public List<SaleItem> getSaleItemsBySaleId(int saleId) {
        List<SaleItem> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query("sale_items", null, "sale_id = ?", new String[]{String.valueOf(saleId)}, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(cursorToSaleItem(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return list;
    }

    public List<Sale> getAllSales() {
        List<Sale> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query("sales", null, null, null, null, null, "date_time DESC");
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(cursorToSale(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return list;
    }

    public List<Sale> getSalesByDate(String date) {
        List<Sale> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.query("sales", null, "date_time LIKE ?", new String[]{date + "%"}, null, null, "date_time DESC");
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(cursorToSale(cursor));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return list;
    }

    public double getTodaysSalesTotal() {
        double total = 0.0;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(new Date());
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT SUM(total) FROM sales WHERE date_time LIKE ?", new String[]{today + "%"});
            if (cursor != null && cursor.moveToFirst()) {
                total = cursor.getDouble(0);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return total;
    }

    public int getTodaysTransactionCount() {
        int count = 0;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(new Date());
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT COUNT(*) FROM sales WHERE date_time LIKE ?", new String[]{today + "%"});
            if (cursor != null && cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return count;
    }

    public String generateTransactionCode() {
        int nextId = 1;
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT MAX(id) FROM sales", null);
            if (cursor != null && cursor.moveToFirst()) {
                int maxId = cursor.getInt(0);
                nextId = maxId + 1;
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return String.format(Locale.US, "QC-%04d", nextId);
    }

    private Sale cursorToSale(Cursor cursor) {
        int idIndex = cursor.getColumnIndexOrThrow("id");
        int codeIndex = cursor.getColumnIndexOrThrow("transaction_code");
        int dateTimeIndex = cursor.getColumnIndexOrThrow("date_time");
        int totalIndex = cursor.getColumnIndexOrThrow("total");
        int paymentMethodIndex = cursor.getColumnIndexOrThrow("payment_method");
        int amountReceivedIndex = cursor.getColumnIndexOrThrow("amount_received");
        int changeReturnedIndex = cursor.getColumnIndexOrThrow("change_returned");

        return new Sale(
                cursor.getInt(idIndex),
                cursor.getString(codeIndex),
                cursor.getString(dateTimeIndex),
                cursor.getDouble(totalIndex),
                cursor.getString(paymentMethodIndex),
                cursor.getDouble(amountReceivedIndex),
                cursor.getDouble(changeReturnedIndex)
        );
    }

    private SaleItem cursorToSaleItem(Cursor cursor) {
        int idIndex = cursor.getColumnIndexOrThrow("id");
        int saleIdIndex = cursor.getColumnIndexOrThrow("sale_id");
        int productIdIndex = cursor.getColumnIndexOrThrow("product_id");
        int productNameIndex = cursor.getColumnIndexOrThrow("product_name");
        int quantityIndex = cursor.getColumnIndexOrThrow("quantity");
        int unitPriceIndex = cursor.getColumnIndexOrThrow("unit_price");

        return new SaleItem(
                cursor.getInt(idIndex),
                cursor.getInt(saleIdIndex),
                cursor.getInt(productIdIndex),
                cursor.getString(productNameIndex),
                cursor.getInt(quantityIndex),
                cursor.getDouble(unitPriceIndex)
        );
    }
}
