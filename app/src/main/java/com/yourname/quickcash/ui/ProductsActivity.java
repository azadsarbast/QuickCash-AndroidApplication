package com.yourname.quickcash.ui;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quick_cash.R;
import com.google.android.material.snackbar.Snackbar;
import com.yourname.quickcash.adapters.ProductAdapter;
import com.yourname.quickcash.database.DBHelper;
import com.yourname.quickcash.database.ProductDAO;
import com.yourname.quickcash.models.Product;

import java.util.List;

public class ProductsActivity extends AppCompatActivity {

    private EditText etSearchProducts;
    private TextView tvProductCount;
    private RecyclerView rvProducts;
    private TextView tvEmptyProducts;
    private View btnAddProduct;

    private View navHome;
    private View navProducts;
    private View navNewSale;
    private View navHistory;

    private ProductDAO productDAO;
    private ProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);

        productDAO = new ProductDAO(this);

        initViews();
        setupListeners();
        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        String currentQuery = etSearchProducts.getText() != null ? etSearchProducts.getText().toString().trim() : "";
        loadProducts(currentQuery);
    }

    private void initViews() {
        etSearchProducts = findViewById(R.id.etSearchProducts);
        tvProductCount = findViewById(R.id.tvProductCount);
        rvProducts = findViewById(R.id.rvProducts);
        tvEmptyProducts = findViewById(R.id.tvEmptyProducts);
        btnAddProduct = findViewById(R.id.btnAddProduct);

        navHome = findViewById(R.id.navHome);
        navProducts = findViewById(R.id.navProducts);
        navNewSale = findViewById(R.id.navNewSale);
        navHistory = findViewById(R.id.navHistory);
    }

    private void setupListeners() {
        btnAddProduct.setOnClickListener(v -> startActivity(new Intent(ProductsActivity.this, AddProductActivity.class)));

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

        if (navHome != null) {
            navHome.setOnClickListener(v -> startActivity(new Intent(ProductsActivity.this, HomeActivity.class)));
        }
        if (navNewSale != null) {
            navNewSale.setOnClickListener(v -> startActivity(new Intent(ProductsActivity.this, NewSaleActivity.class)));
        }
        if (navHistory != null) {
            navHistory.setOnClickListener(v -> startActivity(new Intent(ProductsActivity.this, HistoryActivity.class)));
        }
    }

    private void setupRecyclerView() {
        adapter = new ProductAdapter(
                product -> {
                    // Product item click
                },
                (product, position) -> showDeleteConfirmationDialog(product, position)
        );
        rvProducts.setLayoutManager(new LinearLayoutManager(this));
        rvProducts.setAdapter(adapter);

        ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    Product product = adapter.getProduct(position);
                    if (product != null) {
                        showDeleteConfirmationDialog(product, position);
                    }
                }
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView,
                                    @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY,
                                    int actionState, boolean isCurrentlyActive) {
                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE && dX < 0) {
                    View itemView = viewHolder.itemView;
                    Paint paint = new Paint();
                    paint.setColor(Color.parseColor("#D32F2F"));
                    RectF background = new RectF(
                            (float) itemView.getRight() + dX,
                            (float) itemView.getTop(),
                            (float) itemView.getRight(),
                            (float) itemView.getBottom()
                    );
                    c.drawRect(background, paint);

                    Drawable deleteIcon = AppCompatResources.getDrawable(ProductsActivity.this, R.drawable.ic_delete);
                    if (deleteIcon != null) {
                        float density = getResources().getDisplayMetrics().density;
                        int iconSize = Math.round(24 * density);
                        int margin = Math.round(16 * density);

                        int iconTop = itemView.getTop() + (itemView.getHeight() - iconSize) / 2;
                        int iconBottom = iconTop + iconSize;
                        int iconRight = itemView.getRight() - margin;
                        int iconLeft = iconRight - iconSize;

                        deleteIcon.setBounds(iconLeft, iconTop, iconRight, iconBottom);
                        deleteIcon.draw(c);
                    }
                }
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }
        };

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(simpleCallback);
        itemTouchHelper.attachToRecyclerView(rvProducts);
    }

    private boolean hasSalesHistory(int productId) {
        DBHelper dbHelper = new DBHelper(this);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = null;
        try {
            cursor = db.rawQuery("SELECT COUNT(*) FROM sale_items WHERE product_id = ?", new String[]{String.valueOf(productId)});
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0) > 0;
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return false;
    }

    private void showDeleteConfirmationDialog(Product product, int position) {
        final boolean[] isDeleted = {false};
        boolean hasSales = hasSalesHistory(product.getId());

        String title;
        String message;
        String positiveText;

        if (hasSales) {
            title = "Can't fully remove this product";
            message = product.getName() + " appears in past sales records. Removing it from inventory will keep your sales history intact, but it won't be available for new sales.";
            positiveText = "Remove from inventory";
        } else {
            title = "Remove product?";
            message = "This will permanently remove " + product.getName() + " from your inventory. This cannot be undone from here.";
            positiveText = "Remove";
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(positiveText, (dialogInterface, i) -> {
                    isDeleted[0] = true;
                    boolean success;
                    try {
                        success = productDAO.deleteProduct(product.getId());
                    } catch (Exception e) {
                        success = false;
                    }

                    if (success) {
                        adapter.removeProductAt(position);
                        updateProductCount();

                        Snackbar snackbar = Snackbar.make(rvProducts, product.getName() + " removed", Snackbar.LENGTH_LONG);
                        snackbar.setAction("UNDO", v -> {
                            long newId = productDAO.insertProduct(product);
                            if (newId != -1) {
                                product.setId((int) newId);
                                adapter.insertProductAt(position, product);
                                updateProductCount();
                            }
                        });
                        snackbar.setActionTextColor(Color.parseColor("#2563EB"));
                        snackbar.show();
                    } else {
                        adapter.notifyItemChanged(position);
                        Snackbar.make(rvProducts, "Could not remove product. Try again.", Snackbar.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancel", (dialogInterface, i) -> adapter.notifyItemChanged(position))
                .setOnDismissListener(dialogInterface -> {
                    if (!isDeleted[0]) {
                        adapter.notifyItemChanged(position);
                    }
                })
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.parseColor("#D32F2F"));
        });

        dialog.show();
    }

    private void updateProductCount() {
        int count = adapter.getItemCount();
        tvProductCount.setText(count + " products");

        if (count == 0) {
            rvProducts.setVisibility(View.GONE);
            tvEmptyProducts.setVisibility(View.VISIBLE);
        } else {
            rvProducts.setVisibility(View.VISIBLE);
            tvEmptyProducts.setVisibility(View.GONE);
        }
    }

    private void loadProducts(String query) {
        List<Product> products = query.isEmpty() ? productDAO.getAllProducts() : productDAO.searchProducts(query);
        int count = products != null ? products.size() : 0;
        tvProductCount.setText(count + " products");

        if (products == null || products.isEmpty()) {
            rvProducts.setVisibility(View.GONE);
            tvEmptyProducts.setVisibility(View.VISIBLE);
        } else {
            adapter.setProducts(products);
            rvProducts.setVisibility(View.VISIBLE);
            tvEmptyProducts.setVisibility(View.GONE);
        }
    }
}