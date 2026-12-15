package com.yourname.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quick_cash.R;
import com.yourname.quickcash.adapters.SaleHistoryAdapter;
import com.yourname.quickcash.database.SaleDAO;
import com.yourname.quickcash.models.Sale;
import com.yourname.quickcash.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private TextView tvHistoryTotalRevenue;
    private TextView tvHistoryTotalCount;
    private EditText etSearchHistory;
    private RecyclerView rvSalesHistory;
    private TextView tvEmptyHistory;

    private View navHome;
    private View navProducts;
    private View navNewSale;

    private SaleDAO saleDAO;
    private SaleHistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        saleDAO = new SaleDAO(this);

        initViews();
        setupRecyclerView();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        String currentQuery = etSearchHistory.getText() != null ? etSearchHistory.getText().toString().trim() : "";
        loadSalesHistory(currentQuery);
    }

    private void initViews() {
        tvHistoryTotalRevenue = findViewById(R.id.tvHistoryTotalRevenue);
        tvHistoryTotalCount = findViewById(R.id.tvHistoryTotalCount);
        etSearchHistory = findViewById(R.id.etSearchHistory);
        rvSalesHistory = findViewById(R.id.rvSalesHistory);
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory);

        navHome = findViewById(R.id.navHome);
        navProducts = findViewById(R.id.navProducts);
        navNewSale = findViewById(R.id.navNewSale);
    }

    private void setupRecyclerView() {
        adapter = new SaleHistoryAdapter(
                sale -> {
                    Intent intent = new Intent(HistoryActivity.this, ReceiptActivity.class);
                    intent.putExtra("sale_id", sale.getId());
                    startActivity(intent);
                },
                this::showDeleteConfirmationDialog
        );
        rvSalesHistory.setLayoutManager(new LinearLayoutManager(this));
        rvSalesHistory.setAdapter(adapter);
    }

    private void showDeleteConfirmationDialog(Sale sale) {
        String code = sale.getTransactionCode();
        if (code != null && !code.startsWith("#")) {
            code = "#" + code;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.title_delete_transaction)
                .setMessage("Are you sure you want to delete transaction " + code + "?")
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    boolean success = saleDAO.deleteSale(sale.getId());
                    if (success) {
                        Toast.makeText(HistoryActivity.this, R.string.toast_transaction_deleted, Toast.LENGTH_SHORT).show();
                        String currentQuery = etSearchHistory.getText() != null ? etSearchHistory.getText().toString().trim() : "";
                        loadSalesHistory(currentQuery);
                    }
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void setupListeners() {
        etSearchHistory.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadSalesHistory(s != null ? s.toString().trim() : "");
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        if (navHome != null) {
            navHome.setOnClickListener(v -> startActivity(new Intent(HistoryActivity.this, HomeActivity.class)));
        }
        if (navProducts != null) {
            navProducts.setOnClickListener(v -> startActivity(new Intent(HistoryActivity.this, ProductsActivity.class)));
        }
        if (navNewSale != null) {
            navNewSale.setOnClickListener(v -> startActivity(new Intent(HistoryActivity.this, NewSaleActivity.class)));
        }
    }

    private void loadSalesHistory(String query) {
        List<Sale> allSales = saleDAO.getAllSales();
        List<Sale> filteredSales = new ArrayList<>();

        double revenueTotal = 0.0;
        if (allSales != null) {
            for (Sale sale : allSales) {
                revenueTotal += sale.getTotal();
                if (query.isEmpty() || matchesQuery(sale, query)) {
                    filteredSales.add(sale);
                }
            }
        }

        tvHistoryTotalRevenue.setText(CurrencyUtils.formatCurrency(revenueTotal));
        tvHistoryTotalCount.setText(String.valueOf(allSales != null ? allSales.size() : 0));

        if (filteredSales.isEmpty()) {
            rvSalesHistory.setVisibility(View.GONE);
            tvEmptyHistory.setVisibility(View.VISIBLE);
        } else {
            adapter.setSales(filteredSales);
            rvSalesHistory.setVisibility(View.VISIBLE);
            tvEmptyHistory.setVisibility(View.GONE);
        }
    }

    private boolean matchesQuery(Sale sale, String query) {
        String q = query.toLowerCase();
        return (sale.getTransactionCode() != null && sale.getTransactionCode().toLowerCase().contains(q))
                || (sale.getDateTime() != null && sale.getDateTime().toLowerCase().contains(q))
                || (sale.getPaymentMethod() != null && sale.getPaymentMethod().toLowerCase().contains(q));
    }
}
