package com.example.sonomi.ui.details;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.bumptech.glide.Glide;
import com.example.sonomi.R;
import com.google.android.material.button.MaterialButton;

public class DetailsFragment extends Fragment {
    public DetailsFragment() { super(R.layout.fragment_details); }
    private DetailsViewModel vm;

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        vm = new ViewModelProvider(this).get(DetailsViewModel.class);

        int animeId = getArguments()!=null ? getArguments().getInt("animeId") : 0;
        String titleArg = getArguments()!=null ? getArguments().getString("title") : null;
        requireActivity().setTitle(titleArg != null ? titleArg : getString(R.string.details));

        ImageView img = v.findViewById(R.id.imgPoster);
        TextView tvTitle = v.findViewById(R.id.tvTitle);
        TextView tvSub   = v.findViewById(R.id.tvSub);
        TextView tvScore = v.findViewById(R.id.tvScore);
        TextView tvStatus= v.findViewById(R.id.tvStatus);
        TextView tvDesc  = v.findViewById(R.id.tvDesc);
        MaterialButton btnFav = v.findViewById(R.id.btnFav);
        ProgressBar progress  = v.findViewById(R.id.progress);

        vm.loading.observe(getViewLifecycleOwner(), l -> progress.setVisibility(l ? View.VISIBLE : View.GONE));
        vm.anime.observe(getViewLifecycleOwner(), a -> {
            if (a == null) return;
            String title = !TextUtils.isEmpty(a.russian) ? a.russian : a.name;
            tvTitle.setText(title);
            tvSub.setText((a.kind!=null?a.kind:"") + (a.episodes!=null? " • " + getString(R.string.episodes, a.episodes):""));
            tvScore.setText(a.score!=null? getString(R.string.score, a.score) : "");
            tvStatus.setText(a.status!=null? getString(R.string.status, mapStatus(a.status)) : "");
            tvDesc.setText(a.description!=null? a.description : "");
            String url = a.image!=null ? "https://shikimori.one" + (a.image.original!=null? a.image.original : a.image.preview) : null;
            Glide.with(img).load(url).into(img);
        });
        vm.isFavorite.observe(getViewLifecycleOwner(), isFav ->
                btnFav.setText(isFav ? R.string.remove_fav : R.string.add_fav)
        );
        btnFav.setOnClickListener(view -> vm.toggleFavorite());

        vm.load(animeId);
    }

    private String mapStatus(String s) {
        if ("ongoing".equals(s)) return "онгоинг";
        if ("released".equals(s)) return "вышел";
        if ("anons".equals(s)) return "анонс";
        return s;
    }
}
