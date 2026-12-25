package krispy.util;

public class IconURL {
    public final String name;
    public final String url;
    public final String iconUrl;

    public IconURL(String name, String url, String iconUrl) {
        this.name = name;
        this.url = url;
        this.iconUrl = iconUrl;
    }

    public String name() {
        return this.name;
    }

    public String url() {
        return this.url;
    }

    public String iconUrl() {
        return this.iconUrl;
    }
}
