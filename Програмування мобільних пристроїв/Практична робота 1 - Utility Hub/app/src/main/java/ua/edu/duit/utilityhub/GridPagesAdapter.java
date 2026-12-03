package ua.edu.duit.utilityhub;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public final class GridPagesAdapter extends FragmentStateAdapter {
    public GridPagesAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return GridPageFragment.create(position);
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}
