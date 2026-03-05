package com.example.anilib.ui.home;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.anilib.R;
import com.example.anilib.ui.BaseFragment;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class HomeFragment extends BaseFragment implements AnimeAdapter.OnAnimeClick {

    private HomeViewModel vm;

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(v, savedInstanceState);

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

        vm.loading.observe(getViewLifecycleOwner(), loading -> {
            progress.setVisibility(loading ? View.VISIBLE : View.GONE);
            etQuery.setEnabled(!loading);
            btnSearch.setEnabled(!loading);
        });

        vm.section.observe(getViewLifecycleOwner(), tvSection::setText);

        vm.items.observe(getViewLifecycleOwner(), items -> {
            adapter.submit(items);
        });

        View.OnClickListener searchAction = view -> doSearch(etQuery);
        btnSearch.setOnClickListener(searchAction);
        tilSearch.setEndIconOnClickListener(searchAction);

        etQuery.setOnEditorActionListener((tv, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                doSearch(etQuery);
                etQuery.clearFocus();
                return true;
            }
            return false;
        });

        vm.loadPopular();
    }

    private void doSearch(TextInputEditText et) {
        String q = et.getText() != null ? et.getText().toString().trim() : "";
        if (TextUtils.isEmpty(q)) {
            vm.loadPopular();
        } else {
            vm.search(q);
        }
    }

    @Override
    public void onClick(int animeId, String title, View itemView) {
        Bundle b = new Bundle();
        b.putInt("animeId", animeId);
        b.putString("title", title);
        Navigation.findNavController(itemView)
                .navigate(R.id.action_home_to_details, b);
    }
}