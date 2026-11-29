package com.donatboardai;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BoardAdapter extends RecyclerView.Adapter<BoardAdapter.ViewHolder> {

    private final List<DonorSummary> items = new ArrayList<>();

    public void submit(List<DonorSummary> newItems) {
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
                .inflate(R.layout.item_board_donor, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DonorSummary donor = items.get(position);
        holder.rank.setText(String.format(Locale.getDefault(), "%d", position + 1));
        holder.nick.setText(donor.nickname);
        holder.total.setText(FormatUtils.formatRubles(donor.totalKopecks));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView rank;
        final TextView nick;
        final TextView total;

        ViewHolder(View itemView) {
            super(itemView);
            rank = itemView.findViewById(R.id.tvRank);
            nick = itemView.findViewById(R.id.tvNick);
            total = itemView.findViewById(R.id.tvTotal);
        }
    }
}
