package com.CS360Project2;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MovementAdapter extends RecyclerView.Adapter<MovementAdapter.ViewHolder> {

    private List<MovementRecord> records;
    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("MMM d, yyyy h:mm a", Locale.getDefault());

    public MovementAdapter(List<MovementRecord> records) {
        this.records = records;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvProduct, tvDelta, tvDetail, tvMeta;

        public ViewHolder(View itemView) {
            super(itemView);
            tvProduct = itemView.findViewById(R.id.tvMoveProduct);
            tvDelta = itemView.findViewById(R.id.tvMoveDelta);
            tvDetail = itemView.findViewById(R.id.tvMoveDetail);
            tvMeta = itemView.findViewById(R.id.tvMoveMeta);
        }
    }

    public void setRecords(List<MovementRecord> records) {
        this.records = records;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_movement, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MovementRecord r = records.get(position);

        holder.tvProduct.setText(r.productName);

        String deltaText = (r.delta > 0 ? "+" : "") + r.delta;
        holder.tvDelta.setText(deltaText);
        holder.tvDelta.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                r.delta >= 0 ? R.color.movement_positive : R.color.movement_negative));

        holder.tvDetail.setText(r.type + ": " + r.oldQty + " \u2192 " + r.newQty);

        String who = r.username != null ? r.username : "Unknown user";
        holder.tvMeta.setText("By " + who + " \u2022 " + dateFormat.format(new Date(r.timestamp)));
    }

    @Override
    public int getItemCount() {
        return records.size();
    }
}