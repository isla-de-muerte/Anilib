package com.example.sonomi.ui.favorites;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sonomi.R;
import com.example.sonomi.ui.home.AnimeAdapter;

public class FavoritesFragment extends Fragment implements AnimeAdapter.OnAnimeClick {
    private FavoritesViewModel vm;
    private AnimeAdapter adapter;

    public FavoritesFragment() { super(R.layout.fragment_favorites); }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        vm = new ViewModelProvider(this).get(FavoritesViewModel.class);

        RecyclerView rv = v.findViewById(R.id.rv);
        ProgressBar progress = v.findViewById(R.id.progress);
        TextView tvEmpty = v.findViewById(R.id.tvEmpty);

        adapter = new AnimeAdapter(this);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        rv.setAdapter(adapter);

        vm.loading.observe(getViewLifecycleOwner(), l -> progress.setVisibility(l ? View.VISIBLE : View.GONE));
        vm.items.observe(getViewLifecycleOwner(), list -> {
            adapter.submit(list);
            tvEmpty.setVisibility(list == null || list.isEmpty() ? View.VISIBLE : View.GONE);
        });

        vm.load();
    }

    @Override public void onClick(int animeId, String title, View itemView) {
        Bundle b = new Bundle();
        b.putInt("animeId", animeId);
        b.putString("title", title);
        Navigation.findNavController(itemView).navigate(R.id.action_global_detailsFragment, b);
    }
}
