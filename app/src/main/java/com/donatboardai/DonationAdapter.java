package com.donatboardai;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class DonationAdapter extends RecyclerView.Adapter<DonationAdapter.ViewHolder> {

    public interface OnDonationDeleteListener {
        void onDelete(DonationRow row);
    }

    private final List<DonationRow> items = new ArrayList<>();
    private final OnDonationDeleteListener deleteListener;
    private final boolean showNickname;

    public DonationAdapter(OnDonationDeleteListener deleteListener, boolean showNickname) {
        this.deleteListener = deleteListener;
        this.showNickname = showNickname;
    }

    public void submit(List<DonationRow> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_donation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DonationRow row = items.get(position);
        holder.nick.setText(showNickname ? row.nickname : holder.itemView.getContext()
                .getString(R.string.donation_label));
        holder.date.setText(FormatUtils.formatDateTime(row.timestamp));
        holder.amount.setText(FormatUtils.formatRubles(row.amountKopecks));
        holder.delete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(row);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView nick;
        final TextView date;
        final TextView amount;
        final MaterialButton delete;

        ViewHolder(View itemView) {
            super(itemView);
            nick = itemView.findViewById(R.id.tvNick);
            date = itemView.findViewById(R.id.tvDate);
            amount = itemView.findViewById(R.id.tvAmount);
            delete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
