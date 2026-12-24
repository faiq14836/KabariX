package com.example.kabarix;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ScrapRateAdapter extends RecyclerView.Adapter<ScrapRateAdapter.RateViewHolder> {

    public interface OnRateClickListener {
        void onRateClick(int position);
    }

    private final String[] bgTints = {"#E2E8F0", "#DBEAFE", "#FEF3C7", "#CCFBF1", "#FFEDD5", "#E0E7FF"};
    List<KabariXDataStore.ScrapTypeModel> scrapList;
    OnRateClickListener listener;

    public ScrapRateAdapter(List<KabariXDataStore.ScrapTypeModel> scrapList, OnRateClickListener listener) {
        this.scrapList = scrapList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_scrap_rate, parent, false);
        return new RateViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RateViewHolder holder, int position) {
        KabariXDataStore.ScrapTypeModel scrap = scrapList.get(position);
        holder.txtScrapTrend.setText(scrap.trendText);
        holder.txtScrapEmoji.setText(scrap.emoji);
        holder.txtScrapName.setText(scrap.name);
        holder.txtScrapRate.setText("Rs. " + scrap.ratePerKg + " / kg");

        int tintColor = Color.parseColor(bgTints[position % bgTints.length]);
        holder.txtScrapEmoji.setBackgroundTintList(ColorStateList.valueOf(tintColor));

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (listener != null && pos != RecyclerView.NO_POSITION) {
                v.animate().scaleX(0.94f).scaleY(0.94f).setDuration(80).withEndAction(() -> {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(100).start();
                    listener.onRateClick(pos);
                }).start();
            }
        });
    }

    @Override
    public int getItemCount() {
        return scrapList.size();
    }

    static class RateViewHolder extends RecyclerView.ViewHolder {
        TextView txtScrapTrend, txtScrapEmoji, txtScrapName, txtScrapRate;

        public RateViewHolder(@NonNull View itemView) {
            super(itemView);
            txtScrapTrend = itemView.findViewById(R.id.txtScrapTrend);
            txtScrapEmoji = itemView.findViewById(R.id.txtScrapEmoji);
            txtScrapName = itemView.findViewById(R.id.txtScrapName);
            txtScrapRate = itemView.findViewById(R.id.txtScrapRate);
        }
    }
}