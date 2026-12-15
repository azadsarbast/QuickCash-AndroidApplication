package com.yourname.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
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

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private TextView tvDateHeader;
    private TextView tvTodaysSalesTotal;
    private TextView tvTodaysTransactionCount;
    private TextView btnViewAll;
    private View btnNewSale;
    private RecyclerView rvRecentSales;
    private TextView tvEmptyRecentSales;

    private View navHome;
    private View navProducts;
    private View navNewSale;
    private View navHistory;

    private SaleDAO saleDAO;
    private SaleHistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        saleDAO = new SaleDAO(this);

        initViews();
        setupListeners();
        setupRecyclerView();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardData();
    }

    private void initViews() {
        tvDateHeader = findViewById(R.id.tvDateHeader);
        tvTodaysSalesTotal = findViewById(R.id.tvTodaysSalesTotal);
        tvTodaysTransactionCount = findViewById(R.id.tvTodaysTransactionCount);
        btnViewAll = findViewById(R.id.btnViewAll);
        btnNewSale = findViewById(R.id.btnNewSale);
        rvRecentSales = findViewById(R.id.rvRecentSales);
        tvEmptyRecentSales = findViewById(R.id.tvEmptyRecentSales);

        navHome = findViewById(R.id.navHome);
        navProducts = findViewById(R.id.navProducts);
        navNewSale = findViewById(R.id.navNewSale);
        navHistory = findViewById(R.id.navHistory);
    }

    private void setupListeners() {
        btnNewSale.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, NewSaleActivity.class)));
        btnViewAll.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, HistoryActivity.class)));

        if (navProducts != null) {
            navProducts.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, ProductsActivity.class)));
        }
        if (navNewSale != null) {
            navNewSale.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, NewSaleActivity.class)));
        }
        if (navHistory != null) {
            navHistory.setOnClickListener(v -> startActivity(new Intent(HomeActivity.this, HistoryActivity.class)));
        }
    }

    private void setupRecyclerView() {
        adapter = new SaleHistoryAdapter(
                sale -> {
                    Intent intent = new Intent(HomeActivity.this, ReceiptActivity.class);
                    intent.putExtra("sale_id", sale.getId());
                    startActivity(intent);
                },
                this::showDeleteConfirmationDialog
        );
        rvRecentSales.setLayoutManager(new LinearLayoutManager(this));
        rvRecentSales.setAdapter(adapter);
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
                        Toast.makeText(HomeActivity.this, R.string.toast_transaction_deleted, Toast.LENGTH_SHORT).show();
                        loadDashboardData();
                    }
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    private void loadDashboardData() {
        // Date Header
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault());
        String formattedDate = sdf.format(new Date()).toUpperCase(Locale.getDefault());
        tvDateHeader.setText(formattedDate);

        // Today's Sales Total
        double total = saleDAO.getTodaysSalesTotal();
        tvTodaysSalesTotal.setText(CurrencyUtils.formatCurrency(total));

        // Today's Transaction Count
        int count = saleDAO.getTodaysTransactionCount();
        tvTodaysTransactionCount.setText(String.valueOf(count));

        // Recent Sales
        List<Sale> allSales = saleDAO.getAllSales();
        if (allSales == null || allSales.isEmpty()) {
            rvRecentSales.setVisibility(View.GONE);
            tvEmptyRecentSales.setVisibility(View.VISIBLE);
        } else {
            List<Sale> recent = allSales.size() > 5 ? allSales.subList(0, 5) : allSales;
            adapter.setSales(recent);
            rvRecentSales.setVisibility(View.VISIBLE);
            tvEmptyRecentSales.setVisibility(View.GONE);
        }
    }
}
