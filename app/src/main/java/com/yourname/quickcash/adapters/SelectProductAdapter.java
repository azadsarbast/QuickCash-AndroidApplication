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

public class SelectProductAdapter extends RecyclerView.Adapter<SelectProductAdapter.ViewHolder> {

    public interface OnAddProductToCartListener {
        void onAddProductToCart(Product product);
    }

    private List<Product> products = new ArrayList<>();
    private OnAddProductToCartListener listener;

    public SelectProductAdapter(OnAddProductToCartListener listener) {
        this.listener = listener;
    }

    public void setProducts(List<Product> products) {
        this.products = products != null ? products : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_select_product, parent, false);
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

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSelectProductName;
        TextView tvSelectProductPrice;
        TextView tvSelectProductStock;
        View btnAddCart;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSelectProductName = itemView.findViewById(R.id.tvSelectProductName);
            tvSelectProductPrice = itemView.findViewById(R.id.tvSelectProductPrice);
            tvSelectProductStock = itemView.findViewById(R.id.tvSelectProductStock);
            btnAddCart = itemView.findViewById(R.id.btnAddCart);
        }

        void bind(Product product, OnAddProductToCartListener listener) {
            tvSelectProductName.setText(product.getName());
            tvSelectProductPrice.setText(CurrencyUtils.formatCurrency(product.getPrice()));
            tvSelectProductStock.setText(product.getStockQuantity() + " in stock");

            if (listener != null) {
                btnAddCart.setOnClickListener(v -> listener.onAddProductToCart(product));
            }
        }
    }
}
