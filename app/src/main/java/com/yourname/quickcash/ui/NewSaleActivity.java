package com.yourname.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quick_cash.R;
import com.yourname.quickcash.adapters.CartAdapter;
import com.yourname.quickcash.adapters.ProductGridAdapter;
import com.yourname.quickcash.database.ProductDAO;
import com.yourname.quickcash.models.Product;
import com.yourname.quickcash.models.SaleItem;
import com.yourname.quickcash.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.List;

public class NewSaleActivity extends AppCompatActivity {

    private EditText etSearchProducts;
    private RecyclerView rvProductGrid;
    private TextView tvEmptyGrid;
    private TextView tvCartItemCount;
    private RecyclerView rvCart;
    private TextView tvEmptyCart;
    private TextView tvTotalAmount;
    private View btnProceedToPayment;

    private View navHome;
    private View navProducts;
    private View navHistory;

    private ProductDAO productDAO;
    private ProductGridAdapter gridAdapter;
    private CartAdapter cartAdapter;

    private final List<SaleItem> cartItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_sale);

        productDAO = new ProductDAO(this);

        initViews();
        setupListeners();
        setupRecyclerViews();
    }

    @Override
    protected void onResume() {
        super.onResume();
        String currentQuery = etSearchProducts.getText() != null ? etSearchProducts.getText().toString().trim() : "";
        loadProducts(currentQuery);
        updateCartUI();
    }

    private void initViews() {
        etSearchProducts = findViewById(R.id.etSearchProducts);
        rvProductGrid = findViewById(R.id.rvProductGrid);
        tvEmptyGrid = findViewById(R.id.tvEmptyGrid);
        tvCartItemCount = findViewById(R.id.tvCartItemCount);
        rvCart = findViewById(R.id.rvCart);
        tvEmptyCart = findViewById(R.id.tvEmptyCart);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        btnProceedToPayment = findViewById(R.id.btnProceedToPayment);

        navHome = findViewById(R.id.navHome);
        navProducts = findViewById(R.id.navProducts);
        navHistory = findViewById(R.id.navHistory);
    }

    private void setupListeners() {
        etSearchProducts.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadProducts(s != null ? s.toString().trim() : "");
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnProceedToPayment.setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(NewSaleActivity.this, "Cart is empty", Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent(NewSaleActivity.this, PaymentActivity.class);
                intent.putExtra("cart_items", new ArrayList<>(cartItems));
                startActivity(intent);
            }
        });

        if (navHome != null) {
            navHome.setOnClickListener(v -> startActivity(new Intent(NewSaleActivity.this, HomeActivity.class)));
        }
        if (navProducts != null) {
            navProducts.setOnClickListener(v -> startActivity(new Intent(NewSaleActivity.this, ProductsActivity.class)));
        }
        if (navHistory != null) {
            navHistory.setOnClickListener(v -> startActivity(new Intent(NewSaleActivity.this, HistoryActivity.class)));
        }
    }

    private void setupRecyclerViews() {
        gridAdapter = new ProductGridAdapter(this::addToCart);
        rvProductGrid.setLayoutManager(new GridLayoutManager(this, 2));
        rvProductGrid.setAdapter(gridAdapter);

        cartAdapter = new CartAdapter(new CartAdapter.OnCartItemChangeListener() {
            @Override
            public void onQuantityIncreased(SaleItem item) {
                Product product = productDAO.getProductById(item.getProductId());
                if (product != null && item.getQuantity() < product.getStockQuantity()) {
                    item.setQuantity(item.getQuantity() + 1);
                } else {
                    Toast.makeText(NewSaleActivity.this, "Cannot add more than available stock", Toast.LENGTH_SHORT).show();
                }
                updateCartUI();
            }

            @Override
            public void onQuantityDecreased(SaleItem item) {
                if (item.getQuantity() > 1) {
                    item.setQuantity(item.getQuantity() - 1);
                } else {
                    cartItems.remove(item);
                }
                updateCartUI();
            }
        });
        rvCart.setLayoutManager(new LinearLayoutManager(this));
        rvCart.setAdapter(cartAdapter);
    }

    private void loadProducts(String query) {
        List<Product> products = query.isEmpty() ? productDAO.getAllProducts() : productDAO.searchProducts(query);

        if (products == null || products.isEmpty()) {
            rvProductGrid.setVisibility(View.GONE);
            tvEmptyGrid.setVisibility(View.VISIBLE);
        } else {
            gridAdapter.setProducts(products);
            rvProductGrid.setVisibility(View.VISIBLE);
            tvEmptyGrid.setVisibility(View.GONE);
        }
    }

    private void addToCart(Product product) {
        if (product.getStockQuantity() <= 0) {
            Toast.makeText(this, "Product is out of stock", Toast.LENGTH_SHORT).show();
            return;
        }

        SaleItem existingItem = null;
        for (SaleItem item : cartItems) {
            if (item.getProductId() == product.getId()) {
                existingItem = item;
                break;
            }
        }

        if (existingItem != null) {
            if (existingItem.getQuantity() < product.getStockQuantity()) {
                existingItem.setQuantity(existingItem.getQuantity() + 1);
            } else {
                Toast.makeText(this, "Cannot add more than available stock", Toast.LENGTH_SHORT).show();
                return;
            }
        } else {
            SaleItem newItem = new SaleItem(product.getId(), product.getName(), 1, product.getPrice());
            cartItems.add(newItem);
        }

        updateCartUI();
    }

    private void updateCartUI() {
        int totalCount = 0;
        double totalAmount = 0.0;

        for (SaleItem item : cartItems) {
            totalCount += item.getQuantity();
            totalAmount += item.getQuantity() * item.getUnitPrice();
        }

        String itemCountText = totalCount + (totalCount == 1 ? " item" : " items");
        tvCartItemCount.setText(itemCountText);

        tvTotalAmount.setText(CurrencyUtils.formatCurrency(totalAmount));

        cartAdapter.setItems(cartItems);

        if (cartItems.isEmpty()) {
            rvCart.setVisibility(View.GONE);
            tvEmptyCart.setVisibility(View.VISIBLE);
        } else {
            rvCart.setVisibility(View.VISIBLE);
            tvEmptyCart.setVisibility(View.GONE);
        }
    }

}
