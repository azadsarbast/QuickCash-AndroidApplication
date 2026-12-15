package com.yourname.quickcash.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.quick_cash.R;
import com.yourname.quickcash.models.Product;
import com.yourname.quickcash.utils.CurrencyUtils;

import java.util.ArrayList;
import java.util.List;

public class ProductGridAdapter extends RecyclerView.Adapter<ProductGridAdapter.ViewHolder> {

    public interface OnProductGridClickListener {
        void onAddClick(Product product);
    }

    private List<Product> products = new ArrayList<>();
    private final OnProductGridClickListener listener;

    public ProductGridAdapter(OnProductGridClickListener listener) {
        this.listener = listener;
    }

    public void setProducts(List<Product> products) {
        this.products = products != null ? products : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product_grid, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = products.get(position);
        holder.bind(product, listener);
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvGridProductName;
        TextView tvGridProductStock;
        TextView tvGridProductPrice;
        View btnGridAdd;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvGridProductName = itemView.findViewById(R.id.tvGridProductName);
            tvGridProductStock = itemView.findViewById(R.id.tvGridProductStock);
            tvGridProductPrice = itemView.findViewById(R.id.tvGridProductPrice);
            btnGridAdd = itemView.findViewById(R.id.btnGridAdd);
        }

        void bind(Product product, OnProductGridClickListener listener) {
            tvGridProductName.setText(product.getName());
            tvGridProductStock.setText(product.getStockQuantity() + " in stock");
            tvGridProductPrice.setText(CurrencyUtils.formatCurrency(product.getPrice()));

            if (listener != null) {
                btnGridAdd.setOnClickListener(v -> listener.onAddClick(product));
                itemView.setOnClickListener(v -> listener.onAddClick(product));
            }
        }
    }
}
