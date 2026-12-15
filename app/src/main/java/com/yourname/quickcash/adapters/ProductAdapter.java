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

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

    public interface OnProductClickListener {
        void onProductClick(Product product);
    }

    public interface OnProductLongClickListener {
        void onProductLongClick(Product product, int position);
    }

    private List<Product> products = new ArrayList<>();
    private OnProductClickListener listener;
    private OnProductLongClickListener longClickListener;

    public ProductAdapter() {
    }

    public ProductAdapter(OnProductClickListener listener) {
        this.listener = listener;
    }

    public ProductAdapter(OnProductClickListener listener, OnProductLongClickListener longClickListener) {
        this.listener = listener;
        this.longClickListener = longClickListener;
    }

    public void setOnProductLongClickListener(OnProductLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
    }

    public void setProducts(List<Product> products) {
        this.products = products != null ? products : new ArrayList<>();
        notifyDataSetChanged();
    }

    public Product getProduct(int position) {
        if (position >= 0 && position < products.size()) {
            return products.get(position);
        }
        return null;
    }

    public void removeProductAt(int position) {
        if (position >= 0 && position < products.size()) {
            products.remove(position);
            notifyItemRemoved(position);
        }
    }

    public void insertProductAt(int position, Product product) {
        if (product == null) return;
        int targetPosition = Math.min(Math.max(position, 0), products.size());
        products.add(targetPosition, product);
        notifyItemInserted(targetPosition);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = products.get(position);
        holder.bind(product, listener, longClickListener);
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName;
        TextView tvProductCategoryUnit;
        TextView tvProductPrice;
        TextView tvProductStock;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductCategoryUnit = itemView.findViewById(R.id.tvProductCategoryUnit);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            tvProductStock = itemView.findViewById(R.id.tvProductStock);
        }

        void bind(Product product, OnProductClickListener listener, OnProductLongClickListener longClickListener) {
            tvProductName.setText(product.getName());

            String category = product.getCategory() != null ? product.getCategory() : "";
            String unit = product.getUnit() != null ? product.getUnit() : "";
            String categoryUnit;
            if (!category.isEmpty() && !unit.isEmpty()) {
                categoryUnit = category + " · " + unit;
            } else if (!category.isEmpty()) {
                categoryUnit = category;
            } else {
                categoryUnit = unit;
            }
            tvProductCategoryUnit.setText(categoryUnit);

            tvProductPrice.setText(CurrencyUtils.formatCurrency(product.getPrice()));
            tvProductStock.setText(product.getStockQuantity() + " in stock");

            if (listener != null) {
                itemView.setOnClickListener(v -> listener.onProductClick(product));
            }
            if (longClickListener != null) {
                itemView.setOnLongClickListener(v -> {
                    int pos = getBindingAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        longClickListener.onProductLongClick(product, pos);
                    }
                    return true;
                });
            }
        }
    }
}
