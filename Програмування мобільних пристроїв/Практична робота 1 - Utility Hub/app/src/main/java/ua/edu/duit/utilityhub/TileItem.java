package ua.edu.duit.utilityhub;

public final class TileItem {
    private final String title;
    private final String subtitle;
    private final int icon;
    private final int target;

    public TileItem(String title, String subtitle, int icon, int target) {
        this.title = title;
        this.subtitle = subtitle;
        this.icon = icon;
        this.target = target;
    }

    public String getTitle() {
        return title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public int getIcon() {
        return icon;
    }

    public int getTarget() {
        return target;
    }
}
