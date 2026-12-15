package com.yourname.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quick_cash.R;
import com.yourname.quickcash.database.SaleDAO;
import com.yourname.quickcash.models.Sale;
import com.yourname.quickcash.models.SaleItem;
import com.yourname.quickcash.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.List;

public class ReceiptActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView tvReceiptCode;
    private TextView tvReceiptDateTime;
    private LinearLayout llReceiptItems;
    private TextView tvReceiptMethod;
    private TextView tvReceiptAmountReceived;
    private TextView tvReceiptChangeReturned;
    private TextView tvReceiptTotal;

    private View btnReceiptNewSale;
    private View btnReceiptShare;
    private TextView btnReceiptHome;

    private View navHome;
    private View navProducts;
    private View navNewSale;
    private View navHistory;

    private SaleDAO saleDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receipt);

        saleDAO = new SaleDAO(this);

        initViews();
        loadReceiptData();
        setupListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        tvReceiptCode = findViewById(R.id.tvReceiptCode);
        tvReceiptDateTime = findViewById(R.id.tvReceiptDateTime);
        llReceiptItems = findViewById(R.id.llReceiptItems);
        tvReceiptMethod = findViewById(R.id.tvReceiptMethod);
        tvReceiptAmountReceived = findViewById(R.id.tvReceiptAmountReceived);
        tvReceiptChangeReturned = findViewById(R.id.tvReceiptChangeReturned);
        tvReceiptTotal = findViewById(R.id.tvReceiptTotal);

        btnReceiptNewSale = findViewById(R.id.btnReceiptNewSale);
        btnReceiptShare = findViewById(R.id.btnReceiptShare);
        btnReceiptHome = findViewById(R.id.btnReceiptHome);

        navHome = findViewById(R.id.navHome);
        navProducts = findViewById(R.id.navProducts);
        navNewSale = findViewById(R.id.navNewSale);
        navHistory = findViewById(R.id.navHistory);
    }

    private void loadReceiptData() {
        int saleId = getIntent().getIntExtra("sale_id", -1);
        Sale sale = null;
        List<SaleItem> items = null;

        if (saleId != -1) {
            sale = saleDAO.getSaleById(saleId);
            items = saleDAO.getSaleItemsBySaleId(saleId);
        }

        if (sale == null) {
            List<Sale> allSales = saleDAO.getAllSales();
            if (allSales != null && !allSales.isEmpty()) {
                sale = allSales.get(0);
                items = saleDAO.getSaleItemsBySaleId(sale.getId());
            }
        }

        if (sale == null) {
            // Default fallback preview if no sales exist
            sale = new Sale(1, "QC-0001", "2023-11-16 09:41", 8.50, "Cash", 10.00, 1.50);
            items = new ArrayList<>();
            items.add(new SaleItem(1, "Whole milk", 1, 3.50));
            items.add(new SaleItem(2, "Sourdough bread", 2, 2.50));
        }

        String code = sale.getTransactionCode();
        if (code != null && !code.startsWith("#")) {
            code = "#" + code;
        }
        tvReceiptCode.setText(code);
        tvReceiptDateTime.setText(sale.getDateTime() != null ? sale.getDateTime() : "");
        tvReceiptMethod.setText(sale.getPaymentMethod() != null ? sale.getPaymentMethod() : "Cash");
        tvReceiptAmountReceived.setText(CurrencyUtils.formatCurrency(sale.getAmountReceived()));
        tvReceiptChangeReturned.setText(CurrencyUtils.formatCurrency(sale.getChangeReturned()));
        tvReceiptTotal.setText(CurrencyUtils.formatCurrency(sale.getTotal()));

        llReceiptItems.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        if (items != null) {
            for (SaleItem item : items) {
                View itemView = inflater.inflate(R.layout.item_payment_order, llReceiptItems, false);
                TextView tvNameQty = itemView.findViewById(R.id.tvOrderItemNameQty);
                TextView tvSubtotal = itemView.findViewById(R.id.tvOrderItemSubtotal);

                String nameQty = item.getProductName() + " \u00d7 " + item.getQuantity();
                tvNameQty.setText(nameQty);
                double subtotal = item.getUnitPrice() * item.getQuantity();
                tvSubtotal.setText(CurrencyUtils.formatCurrency(subtotal));

                llReceiptItems.addView(itemView);
            }
        }
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnReceiptNewSale.setOnClickListener(v -> {
            Intent intent = new Intent(ReceiptActivity.this, NewSaleActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        btnReceiptHome.setOnClickListener(v -> {
            Intent intent = new Intent(ReceiptActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        btnReceiptShare.setOnClickListener(v -> Toast.makeText(ReceiptActivity.this, "Receipt shared / sent to printer", Toast.LENGTH_SHORT).show());

        if (navHome != null) {
            navHome.setOnClickListener(v -> startActivity(new Intent(ReceiptActivity.this, HomeActivity.class)));
        }
        if (navProducts != null) {
            navProducts.setOnClickListener(v -> startActivity(new Intent(ReceiptActivity.this, ProductsActivity.class)));
        }
        if (navNewSale != null) {
            navNewSale.setOnClickListener(v -> startActivity(new Intent(ReceiptActivity.this, NewSaleActivity.class)));
        }
        if (navHistory != null) {
            navHistory.setOnClickListener(v -> startActivity(new Intent(ReceiptActivity.this, HistoryActivity.class)));
        }
    }
}
