package com.CS360Project2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import androidx.core.content.ContextCompat;

public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.ViewHolder> {

    private List<Product> productList;

    public InventoryAdapter(List<Product> productList) {
        this.productList = productList;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvId, tvVendor, tvQuantity;
        final int defaultQtyColor;

        public ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvId = itemView.findViewById(R.id.tvId);
            tvVendor = itemView.findViewById(R.id.tvVendor);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            defaultQtyColor = tvQuantity.getCurrentTextColor();
        }
    }

    public void setProductList(List<Product> products) {
        this.productList = products;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_inventory, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = productList.get(position);

        holder.tvName.setText(product.getName());
        holder.tvId.setText(product.getId());
        holder.tvVendor.setText(product.getVendor());
        holder.tvQuantity.setText("Qty: " + product.getQuantity());
        holder.tvQuantity.setTextColor(StockPolicy.isLow(product.getQuantity())
                ? ContextCompat.getColor(holder.itemView.getContext(), R.color.movement_negative)
                : holder.defaultQtyColor);
    }



    @Override
    public int getItemCount() {
        return productList.size();
    }
}
