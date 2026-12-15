package com.yourname.quickcash.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quick_cash.R;
import com.yourname.quickcash.models.Sale;
import com.yourname.quickcash.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.List;

public class SaleHistoryAdapter extends RecyclerView.Adapter<SaleHistoryAdapter.ViewHolder> {

    public interface OnSaleClickListener {
        void onSaleClick(Sale sale);
    }

    public interface OnSaleDeleteListener {
        void onSaleDelete(Sale sale);
    }

    private List<Sale> sales = new ArrayList<>();
    private OnSaleClickListener listener;
    private OnSaleDeleteListener deleteListener;

    public SaleHistoryAdapter() {
    }

    public SaleHistoryAdapter(OnSaleClickListener listener) {
        this.listener = listener;
    }

    public SaleHistoryAdapter(OnSaleClickListener listener, OnSaleDeleteListener deleteListener) {
        this.listener = listener;
        this.deleteListener = deleteListener;
    }

    public void setOnSaleDeleteListener(OnSaleDeleteListener deleteListener) {
        this.deleteListener = deleteListener;
        notifyDataSetChanged();
    }

    public void setSales(List<Sale> sales) {
        this.sales = sales != null ? sales : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_recent_sale, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Sale sale = sales.get(position);
        holder.bind(sale, listener, deleteListener);
    }

    @Override
    public int getItemCount() {
        return sales.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTransactionCode;
        TextView tvSubtitle;
        TextView tvTotalAmount;
        ImageView btnDeleteSale;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTransactionCode = itemView.findViewById(R.id.tvTransactionCode);
            tvSubtitle = itemView.findViewById(R.id.tvSubtitle);
            tvTotalAmount = itemView.findViewById(R.id.tvTotalAmount);
            btnDeleteSale = itemView.findViewById(R.id.btnDeleteSale);
        }

        void bind(Sale sale, OnSaleClickListener listener, OnSaleDeleteListener deleteListener) {
            String code = sale.getTransactionCode();
            if (code != null && !code.startsWith("#")) {
                code = "#" + code;
            }
            tvTransactionCode.setText(code);

            String timeStr = sale.getDateTime() != null ? sale.getDateTime() : "";
            String paymentMethod = sale.getPaymentMethod() != null ? sale.getPaymentMethod() : "";
            tvSubtitle.setText(timeStr + " · " + paymentMethod);

            tvTotalAmount.setText(CurrencyUtils.formatCurrency(sale.getTotal()));

            if (listener != null) {
                itemView.setOnClickListener(v -> listener.onSaleClick(sale));
            }

            if (btnDeleteSale != null) {
                if (deleteListener != null) {
                    btnDeleteSale.setVisibility(View.VISIBLE);
                    btnDeleteSale.setOnClickListener(v -> deleteListener.onSaleDelete(sale));
                } else {
                    btnDeleteSale.setVisibility(View.GONE);
                }
            }
        }
    }
}
