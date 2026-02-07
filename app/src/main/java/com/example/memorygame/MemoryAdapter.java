package com.example.memorygame;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MemoryAdapter extends RecyclerView.Adapter<MemoryAdapter.ViewHolder> {
    private final List<MemoryCard> cards;
    private final OnCardClickListener listener;
    public interface OnCardClickListener {
        void onCardClick(int position);
    }
    public MemoryAdapter(List<MemoryCard> cards, OnCardClickListener listener) {
        this.cards = cards;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_card, parent, false);
        return new ViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MemoryCard card = cards.get(position);

        holder.imageViewFront.setImageResource(card.getImageResourceId());

        if (card.isFlipped() || card.isMatched()) {

            holder.itemView.animate().rotationY(180).setDuration(400).start();
            holder.imageViewBack.setVisibility(View.GONE);
            holder.imageViewFront.setVisibility(View.VISIBLE);
            holder.imageViewFront.setRotationY(180);
            if (card.isMatched()) {
                holder.itemView.setAlpha(0.6f);
            } else {
                holder.itemView.setAlpha(1.0f);
            }
        } else {
            holder.itemView.animate().rotationY(0).setDuration(400).start();
            holder.imageViewBack.setVisibility(View.VISIBLE);
            holder.imageViewFront.setVisibility(View.GONE);
            holder.itemView.setAlpha(1.0f);
        }
    }
    @Override
    public int getItemCount() {
        return cards.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageViewFront, imageViewBack;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageViewFront = itemView.findViewById(R.id.imageViewFront);
            imageViewBack = itemView.findViewById(R.id.imageViewBack);

            itemView.setOnClickListener(v -> {
                int pos = getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onCardClick(pos);
                }
            });
        }
    }
}