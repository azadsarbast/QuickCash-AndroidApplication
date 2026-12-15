package com.yourname.quickcash.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quick_cash.R;
import com.yourname.quickcash.models.SaleItem;
import com.yourname.quickcash.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    public interface OnCartItemChangeListener {
        void onQuantityIncreased(SaleItem item);
        void onQuantityDecreased(SaleItem item);
    }

    private List<SaleItem> items = new ArrayList<>();
    private final OnCartItemChangeListener listener;

    public CartAdapter(OnCartItemChangeListener listener) {
        this.listener = listener;
    }

    public void setItems(List<SaleItem> items) {
        this.items = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cart_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SaleItem item = items.get(position);
        holder.bind(item, listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCartProductName;
        TextView tvCartProductUnitPrice;
        TextView tvCartQuantity;
        View btnCartMinus;
        View btnCartPlus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCartProductName = itemView.findViewById(R.id.tvCartProductName);
            tvCartProductUnitPrice = itemView.findViewById(R.id.tvCartProductUnitPrice);
            tvCartQuantity = itemView.findViewById(R.id.tvCartQuantity);
            btnCartMinus = itemView.findViewById(R.id.btnCartMinus);
            btnCartPlus = itemView.findViewById(R.id.btnCartPlus);
        }

        void bind(SaleItem item, OnCartItemChangeListener listener) {
            tvCartProductName.setText(item.getProductName());
            tvCartProductUnitPrice.setText(CurrencyUtils.formatCurrency(item.getUnitPrice()));
            tvCartQuantity.setText(String.valueOf(item.getQuantity()));

            if (listener != null) {
                btnCartMinus.setOnClickListener(v -> listener.onQuantityDecreased(item));
                btnCartPlus.setOnClickListener(v -> listener.onQuantityIncreased(item));
            }
        }
    }
}
