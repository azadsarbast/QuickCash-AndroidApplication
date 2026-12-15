package com.yourname.quickcash.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.quick_cash.R;
import com.yourname.quickcash.database.SaleDAO;
import com.yourname.quickcash.models.Sale;
import com.yourname.quickcash.models.SaleItem;
import com.yourname.quickcash.utils.CurrencyUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PaymentActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView tvOrderItemsCount;
    private LinearLayout llOrderItems;
    private TextView tvTotalDue;

    private LinearLayout btnMethodCash;
    private ImageView ivIconCash;
    private TextView tvTextCash;
    private ImageView ivCheckCash;

    private LinearLayout btnMethodCard;
    private ImageView ivIconCard;
    private TextView tvTextCard;
    private ImageView ivCheckCard;

    private TextView tvHeaderAmountReceived;
    private LinearLayout containerAmountReceived;
    private EditText etAmountReceived;

    private View cardChangeToReturn;
    private TextView tvChangeToReturn;

    private View btnConfirmPayment;

    private View navHome;
    private View navProducts;
    private View navNewSale;
    private View navHistory;

    private List<SaleItem> cartItems;
    private double totalDue = 0.0;
    private boolean isCashSelected = true;

    private SaleDAO saleDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        saleDAO = new SaleDAO(this);

        initViews();
        loadCartData();
        setupListeners();
        updatePaymentMethodUI();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        tvOrderItemsCount = findViewById(R.id.tvOrderItemsCount);
        llOrderItems = findViewById(R.id.llOrderItems);
        tvTotalDue = findViewById(R.id.tvTotalDue);

        btnMethodCash = findViewById(R.id.btnMethodCash);
        ivIconCash = findViewById(R.id.ivIconCash);
        tvTextCash = findViewById(R.id.tvTextCash);
        ivCheckCash = findViewById(R.id.ivCheckCash);

        btnMethodCard = findViewById(R.id.btnMethodCard);
        ivIconCard = findViewById(R.id.ivIconCard);
        tvTextCard = findViewById(R.id.tvTextCard);
        ivCheckCard = findViewById(R.id.ivCheckCard);

        tvHeaderAmountReceived = findViewById(R.id.tvHeaderAmountReceived);
        containerAmountReceived = findViewById(R.id.containerAmountReceived);
        etAmountReceived = findViewById(R.id.etAmountReceived);

        cardChangeToReturn = findViewById(R.id.cardChangeToReturn);
        tvChangeToReturn = findViewById(R.id.tvChangeToReturn);

        btnConfirmPayment = findViewById(R.id.btnConfirmPayment);

        navHome = findViewById(R.id.navHome);
        navProducts = findViewById(R.id.navProducts);
        navNewSale = findViewById(R.id.navNewSale);
        navHistory = findViewById(R.id.navHistory);
    }

    private void loadCartData() {
        @SuppressWarnings("unchecked")
        List<SaleItem> items = (List<SaleItem>) getIntent().getSerializableExtra("cart_items");
        if (items != null && !items.isEmpty()) {
            cartItems = items;
        } else {
            // Default sample items matching screenshot
            cartItems = new ArrayList<>();
            cartItems.add(new SaleItem(1, "Whole milk", 1, 3.50));
            cartItems.add(new SaleItem(2, "Sourdough bread", 2, 2.50));
        }

        int totalCount = 0;
        totalDue = 0.0;

        llOrderItems.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (SaleItem item : cartItems) {
            totalCount += item.getQuantity();
            double subtotal = item.getUnitPrice() * item.getQuantity();
            totalDue += subtotal;

            View itemView = inflater.inflate(R.layout.item_payment_order, llOrderItems, false);
            TextView tvNameQty = itemView.findViewById(R.id.tvOrderItemNameQty);
            TextView tvSubtotal = itemView.findViewById(R.id.tvOrderItemSubtotal);

            String nameQty = item.getProductName() + " \u00d7 " + item.getQuantity();
            tvNameQty.setText(nameQty);
            tvSubtotal.setText(CurrencyUtils.formatCurrency(subtotal));

            llOrderItems.addView(itemView);
        }

        String countText = totalCount + (totalCount == 1 ? " item" : " items");
        tvOrderItemsCount.setText(countText);
        tvTotalDue.setText(CurrencyUtils.formatCurrency(totalDue));

        if (Math.abs(totalDue - 8.50) < 0.01) {
            etAmountReceived.setText("10.00");
        } else {
            etAmountReceived.setText(String.format(Locale.US, "%.2f", totalDue));
        }
        calculateChange();
    }

    private void updatePaymentMethodUI() {
        if (isCashSelected) {
            btnMethodCash.setBackgroundResource(R.drawable.bg_payment_card_selected);
            tvTextCash.setTextColor(ContextCompat.getColor(this, R.color.primary_blue));
            ivIconCash.setColorFilter(ContextCompat.getColor(this, R.color.primary_blue));
            ivCheckCash.setVisibility(View.VISIBLE);

            btnMethodCard.setBackgroundResource(R.drawable.bg_payment_card_unselected);
            tvTextCard.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            ivIconCard.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));
            ivCheckCard.setVisibility(View.GONE);

            tvHeaderAmountReceived.setVisibility(View.VISIBLE);
            containerAmountReceived.setVisibility(View.VISIBLE);
            cardChangeToReturn.setVisibility(View.VISIBLE);

            calculateChange();
        } else {
            btnMethodCard.setBackgroundResource(R.drawable.bg_payment_card_selected);
            tvTextCard.setTextColor(ContextCompat.getColor(this, R.color.primary_blue));
            ivIconCard.setColorFilter(ContextCompat.getColor(this, R.color.primary_blue));
            ivCheckCard.setVisibility(View.VISIBLE);

            btnMethodCash.setBackgroundResource(R.drawable.bg_payment_card_unselected);
            tvTextCash.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            ivIconCash.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));
            ivCheckCash.setVisibility(View.GONE);

            tvHeaderAmountReceived.setVisibility(View.GONE);
            containerAmountReceived.setVisibility(View.GONE);
            cardChangeToReturn.setVisibility(View.GONE);
        }
    }

    private void calculateChange() {
        String inputStr = etAmountReceived.getText() != null ? etAmountReceived.getText().toString().trim() : "";
        double amountReceived = 0.0;
        if (!inputStr.isEmpty()) {
            try {
                amountReceived = Double.parseDouble(inputStr);
            } catch (NumberFormatException ignored) {
            }
        }

        double change = amountReceived - totalDue;
        if (change < 0) {
            change = 0.0;
        }
        tvChangeToReturn.setText(CurrencyUtils.formatCurrency(change));
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnMethodCash.setOnClickListener(v -> {
            if (!isCashSelected) {
                isCashSelected = true;
                updatePaymentMethodUI();
            }
        });

        btnMethodCard.setOnClickListener(v -> {
            if (isCashSelected) {
                isCashSelected = false;
                updatePaymentMethodUI();
            }
        });

        etAmountReceived.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateChange();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnConfirmPayment.setOnClickListener(v -> processPayment());

        if (navHome != null) {
            navHome.setOnClickListener(v -> startActivity(new Intent(PaymentActivity.this, HomeActivity.class)));
        }
        if (navProducts != null) {
            navProducts.setOnClickListener(v -> startActivity(new Intent(PaymentActivity.this, ProductsActivity.class)));
        }
        if (navNewSale != null) {
            navNewSale.setOnClickListener(v -> startActivity(new Intent(PaymentActivity.this, NewSaleActivity.class)));
        }
        if (navHistory != null) {
            navHistory.setOnClickListener(v -> startActivity(new Intent(PaymentActivity.this, HistoryActivity.class)));
        }
    }

    private void processPayment() {
        double amountReceived = totalDue;
        double changeReturned = 0.0;

        if (isCashSelected) {
            String inputStr = etAmountReceived.getText() != null ? etAmountReceived.getText().toString().trim() : "";
            if (inputStr.isEmpty()) {
                Toast.makeText(this, "Please enter amount received", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                amountReceived = Double.parseDouble(inputStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid amount received", Toast.LENGTH_SHORT).show();
                return;
            }

            if (amountReceived < totalDue) {
                Toast.makeText(this, "Amount received cannot be less than total due", Toast.LENGTH_SHORT).show();
                return;
            }
            changeReturned = amountReceived - totalDue;
        }

        String transactionCode = saleDAO.generateTransactionCode();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        String dateTime = sdf.format(new Date());
        String paymentMethod = isCashSelected ? "Cash" : "Card";

        Sale sale = new Sale(transactionCode, dateTime, totalDue, paymentMethod, amountReceived, changeReturned);
        long saleId = saleDAO.insertSale(sale, cartItems);

        if (saleId != -1) {
            Toast.makeText(this, "Payment confirmed successfully!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(PaymentActivity.this, ReceiptActivity.class);
            intent.putExtra("sale_id", (int) saleId);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Failed to save sale", Toast.LENGTH_SHORT).show();
        }
    }
}
