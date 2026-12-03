package ua.edu.duit.utilityhub;

import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import ua.edu.duit.utilityhub.currency.CurrencyActivity;

import java.util.ArrayList;
import java.util.List;

public final class GridPageFragment extends Fragment {
    private static final String ARG_PAGE = "page";

    public static GridPageFragment create(int page) {
        GridPageFragment fragment = new GridPageFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_PAGE, page);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public android.view.View onCreateView(
            @NonNull android.view.LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        int page = requireArguments().getInt(ARG_PAGE);
        FrameLayout root = new FrameLayout(requireContext());
        root.setPadding(dp(10), dp(8), dp(10), dp(8));

        RecyclerView grid = new RecyclerView(requireContext());
        grid.setLayoutManager(new GridLayoutManager(requireContext(), 3));
        grid.setClipToPadding(false);
        grid.setPadding(dp(2), dp(2), dp(2), dp(8));
        grid.setAdapter(new TileAdapter(requireContext(), itemsForPage(page), item -> {
            if (item.getTarget() == 1) {
                startActivity(new android.content.Intent(requireContext(), CurrencyActivity.class));
            } else {
                Toast.makeText(requireContext(), item.getTitle() + ": модуль буде додано пізніше",
                        Toast.LENGTH_SHORT).show();
            }
        }));
        root.addView(grid, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        return root;
    }

    private List<TileItem> itemsForPage(int page) {
        List<TileItem> items = new ArrayList<>();
        int start = page * 9 + 1;
        int end = Math.min(start + 8, 18);
        for (int number = start; number <= end; number++) {
            String title;
            String subtitle = "Модуль " + number;
            int icon = android.R.drawable.ic_menu_manage;
            int target = 0;
            if (number == 1) {
                title = "Конвертер валют";
                subtitle = "Перерахунок";
                icon = android.R.drawable.ic_menu_rotate;
                target = 1;
            } else if (number == 2) {
                title = "Інструмент " + number;
                subtitle = "Демонстраційний модуль";
            } else {
                title = "Інструмент " + number;
            }
            items.add(new TileItem(title, subtitle, icon, target));
        }
        return items;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
