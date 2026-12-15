package com.yourname.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quick_cash.R;
import com.yourname.quickcash.database.ProductDAO;
import com.yourname.quickcash.models.Product;

public class AddProductActivity extends AppCompatActivity {

    private View btnBack;
    private EditText etProductName;
    private EditText etProductPrice;
    private EditText etStockQuantity;
    private Spinner spCategory;
    private View btnSaveProduct;

    private View navHome;
    private View navProducts;
    private View navNewSale;
    private View navHistory;

    private ProductDAO productDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        productDAO = new ProductDAO(this);

        initViews();
        setupSpinner();
        setupListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        etProductName = findViewById(R.id.etProductName);
        etProductPrice = findViewById(R.id.etProductPrice);
        etStockQuantity = findViewById(R.id.etStockQuantity);
        spCategory = findViewById(R.id.spCategory);
        btnSaveProduct = findViewById(R.id.btnSaveProduct);

        navHome = findViewById(R.id.navHome);
        navProducts = findViewById(R.id.navProducts);
        navNewSale = findViewById(R.id.navNewSale);
        navHistory = findViewById(R.id.navHistory);
    }

    private void setupSpinner() {
        String[] categories = new String[]{"Beverages", "Dairy", "Bakery", "Fruit", "Produce", "Meat", "Pantry", "Other"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnSaveProduct.setOnClickListener(v -> saveProduct());

        if (navHome != null) {
            navHome.setOnClickListener(v -> startActivity(new Intent(AddProductActivity.this, HomeActivity.class)));
        }
        if (navProducts != null) {
            navProducts.setOnClickListener(v -> finish());
        }
        if (navNewSale != null) {
            navNewSale.setOnClickListener(v -> startActivity(new Intent(AddProductActivity.this, NewSaleActivity.class)));
        }
        if (navHistory != null) {
            navHistory.setOnClickListener(v -> startActivity(new Intent(AddProductActivity.this, HistoryActivity.class)));
        }
    }

    private void saveProduct() {
        String name = etProductName.getText().toString().trim();
        String priceStr = etProductPrice.getText().toString().trim();
        String stockStr = etStockQuantity.getText().toString().trim();
        String category = spCategory.getSelectedItem() != null ? spCategory.getSelectedItem().toString() : "";

        if (TextUtils.isEmpty(name)) {
            etProductName.setError("Product name is required");
            etProductName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(priceStr)) {
            etProductPrice.setError("Price is required");
            etProductPrice.requestFocus();
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
            if (price < 0) {
                etProductPrice.setError("Price cannot be negative");
                etProductPrice.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etProductPrice.setError("Invalid price format");
            etProductPrice.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(stockStr)) {
            etStockQuantity.setError("Stock quantity is required");
            etStockQuantity.requestFocus();
            return;
        }

        int stock;
        try {
            stock = Integer.parseInt(stockStr);
            if (stock < 0) {
                etStockQuantity.setError("Stock quantity cannot be negative");
                etStockQuantity.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            etStockQuantity.setError("Invalid stock quantity");
            etStockQuantity.requestFocus();
            return;
        }

        Product product = new Product(name, category, "", price, stock);
        long result = productDAO.insertProduct(product);

        if (result != -1) {
            Toast.makeText(this, "Product saved successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to save product", Toast.LENGTH_SHORT).show();
        }
    }
}
