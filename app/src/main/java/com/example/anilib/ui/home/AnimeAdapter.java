package com.example.anilib.ui.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.example.anilib.R;
import com.example.anilib.data.model.AnimeShort;

import java.util.ArrayList;
import java.util.List;

public class AnimeAdapter extends RecyclerView.Adapter<AnimeAdapter.VH> {

    public interface OnAnimeClick {
        void onClick(int animeId, String title, View itemView);
    }

    private final OnAnimeClick listener;
    private final List<AnimeShort> data = new ArrayList<>();

    public AnimeAdapter(OnAnimeClick l) {
        this.listener = l;
    }

    public void submit(List<AnimeShort> items) {
        data.clear();
        if (items != null) data.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_anime, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        AnimeShort a = data.get(pos);

        // Заголовок: русский или оригинальный
        String title = (a.russian != null && !a.russian.isEmpty())
                ? a.russian
                : a.name;
        h.tvTitle.setText(title);

        // Метаданные: тип • эпизоды • рейтинг
        StringBuilder meta = new StringBuilder();
        if (a.kind != null && !a.kind.isEmpty()) meta.append(a.kind);
        if (a.episodes != null) {
            if (meta.length() > 0) meta.append(" • ");
            meta.append(h.itemView.getContext()
                    .getString(R.string.episodes, a.episodes));
        }
        if (a.score != null && !a.score.isEmpty()) {
            if (meta.length() > 0) meta.append(" • ");
            meta.append(h.itemView.getContext()
                    .getString(R.string.score, a.score));
        }
        h.tvMeta.setText(meta.toString());

        // ✅ ИСПРАВЛЕННЫЙ URL (убран лишний пробел после .one!)
        if (a.image != null) {
            String imageUrl = "https://shikimori.one" +
                    (a.image.preview != null ? a.image.preview : a.image.original);

            Glide.with(h.imgPoster)
                    .load(imageUrl)
                    .placeholder(R.drawable.placeholder_poster)
                    .error(R.drawable.error_poster)
                    .transition(DrawableTransitionOptions.withCrossFade(200))
                    .centerCrop()
                    .into(h.imgPoster);
        } else {
            h.imgPoster.setImageResource(R.drawable.placeholder_poster);
        }

        h.itemView.setOnClickListener(v ->
                listener.onClick(a.id, title, h.itemView));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView imgPoster;
        TextView tvTitle;
        TextView tvMeta;

        VH(@NonNull View v) {
            super(v);
            imgPoster = v.findViewById(R.id.imgPoster);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvMeta  = v.findViewById(R.id.tvMeta);
        }
    }
}