package ua.edu.duit.utilityhub;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public final class TileAdapter extends RecyclerView.Adapter<TileAdapter.TileHolder> {
    public interface OnTileClickListener {
        void onTileClick(TileItem item);
    }

    private final Context context;
    private final List<TileItem> items;
    private final OnTileClickListener listener;

    public TileAdapter(Context context, List<TileItem> items, OnTileClickListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TileHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER);
        card.setPadding(dp(10), dp(12), dp(10), dp(12));
        GradientDrawable background = new GradientDrawable();
        background.setColor(resolveColor(com.google.android.material.R.attr.colorSurface, Color.WHITE));
        background.setCornerRadius(dp(18));
        background.setStroke(dp(1), 0x22000000);
        card.setBackground(background);
        card.setElevation(dp(2));
        card.setClickable(true);
        card.setFocusable(true);

        ImageView icon = new ImageView(context);
        icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(42), dp(42));
        card.addView(icon, iconParams);

        TextView title = new TextView(context);
        title.setGravity(Gravity.CENTER);
        title.setTextSize(14);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(resolveColor(android.R.attr.textColorPrimary, Color.DKGRAY));
        title.setMaxLines(2);
        LinearLayout.LayoutParams titleParams =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.topMargin = dp(7);
        card.addView(title, titleParams);

        TextView subtitle = new TextView(context);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setTextSize(11);
        subtitle.setTextColor(resolveColor(android.R.attr.textColorSecondary, Color.GRAY));
        LinearLayout.LayoutParams subtitleParams =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        subtitleParams.topMargin = dp(3);
        card.addView(subtitle, subtitleParams);
        return new TileHolder(card, icon, title, subtitle);
    }

    @Override
    public void onBindViewHolder(@NonNull TileHolder holder, int position) {
        TileItem item = items.get(position);
        holder.title.setText(item.getTitle());
        holder.subtitle.setText(item.getSubtitle());
        holder.icon.setImageResource(item.getIcon());
        holder.icon.setColorFilter(resolveColor(android.R.attr.colorControlNormal, 0xFF455A64));
        holder.itemView.setContentDescription(item.getTitle() + ". " + item.getSubtitle());
        holder.itemView.setOnClickListener(view -> listener.onTileClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private int dp(int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private int resolveColor(int attribute, int fallback) {
        android.util.TypedValue value = new android.util.TypedValue();
        if (!context.getTheme().resolveAttribute(attribute, value, true)) {
            return fallback;
        }
        if (value.resourceId != 0) {
            return context.getResources().getColorStateList(value.resourceId, context.getTheme())
                    .getDefaultColor();
        }
        return value.data;
    }

    static final class TileHolder extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView title;
        final TextView subtitle;

        TileHolder(@NonNull View itemView, ImageView icon, TextView title, TextView subtitle) {
            super(itemView);
            this.icon = icon;
            this.title = title;
            this.subtitle = subtitle;
        }
    }
}
