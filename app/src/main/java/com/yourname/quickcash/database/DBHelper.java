package com.yourname.quickcash.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "quickcash.db";
    private static final int DATABASE_VERSION = 1;

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createProductsTable = "CREATE TABLE products (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, " +
                "category TEXT, " +
                "unit TEXT, " +
                "price REAL NOT NULL, " +
                "stock_quantity INTEGER NOT NULL" +
                ");";

        String createSalesTable = "CREATE TABLE sales (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "transaction_code TEXT NOT NULL, " +
                "date_time TEXT NOT NULL, " +
                "total REAL NOT NULL, " +
                "payment_method TEXT NOT NULL, " +
                "amount_received REAL, " +
                "change_returned REAL" +
                ");";

        String createSaleItemsTable = "CREATE TABLE sale_items (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "sale_id INTEGER NOT NULL, " +
                "product_id INTEGER NOT NULL, " +
                "product_name TEXT NOT NULL, " +
                "quantity INTEGER NOT NULL, " +
                "unit_price REAL NOT NULL, " +
                "FOREIGN KEY(sale_id) REFERENCES sales(id), " +
                "FOREIGN KEY(product_id) REFERENCES products(id)" +
                ");";

        db.execSQL(createProductsTable);
        db.execSQL(createSalesTable);
        db.execSQL(createSaleItemsTable);

        db.execSQL("INSERT INTO products (name, category, unit, price, stock_quantity) VALUES " +
                "('Whole milk', 'Dairy', 'bottle', 3.50, 20), " +
                "('Sourdough bread', 'Bakery', 'loaf', 2.50, 15), " +
                "('Fresh Eggs', 'Dairy', 'carton', 4.00, 30), " +
                "('Organic Coffee', 'Beverages', 'bag', 12.00, 10);");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS sale_items");
        db.execSQL("DROP TABLE IF EXISTS sales");
        db.execSQL("DROP TABLE IF EXISTS products");
        onCreate(db);
    }
}
