package com.example.sonomi.ui.home;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.inputmethod.EditorInfo;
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
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class HomeFragment extends Fragment implements AnimeAdapter.OnAnimeClick {
    private HomeViewModel vm;

    public HomeFragment() { super(R.layout.fragment_home); }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        vm = new ViewModelProvider(this).get(HomeViewModel.class);

        TextInputLayout tilSearch = v.findViewById(R.id.tilSearch);
        TextInputEditText etQuery = v.findViewById(R.id.etQuery);
        RecyclerView rv = v.findViewById(R.id.rv);
        ProgressBar progress = v.findViewById(R.id.progress);
        TextView tvSection = v.findViewById(R.id.tvSection);
        MaterialButton btnSearch = v.findViewById(R.id.btnSearch);

        AnimeAdapter adapter = new AnimeAdapter(this);
        rv.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        rv.setAdapter(adapter);

        vm.loading.observe(getViewLifecycleOwner(), l -> progress.setVisibility(l ? View.VISIBLE : View.GONE));
        vm.section.observe(getViewLifecycleOwner(), tvSection::setText);
        vm.items.observe(getViewLifecycleOwner(), adapter::submit);

        btnSearch.setOnClickListener(view -> doSearch(etQuery));
        tilSearch.setEndIconOnClickListener(icon -> doSearch(etQuery));
        etQuery.setOnEditorActionListener((tv, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) { doSearch(etQuery); return true; }
            return false;
        });

        vm.loadPopular();
    }

    private void doSearch(TextInputEditText et) {
        String q = et.getText()!=null ? et.getText().toString().trim() : "";
        if (TextUtils.isEmpty(q)) vm.loadPopular(); else vm.search(q);
    }

    @Override public void onClick(int animeId, String title, View itemView) {
        Bundle b = new Bundle();
        b.putInt("animeId", animeId);
        b.putString("title", title);
        Navigation.findNavController(itemView).navigate(R.id.action_home_to_details, b);
    }
}
