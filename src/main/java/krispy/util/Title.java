package krispy.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import krispy.util.UrlHolder;
import krispy.util.IconURL;
import krispy.util.IconURL2;
import krispy.util.NamedFlag;
import krispy.util.UrlHolder2;

public class Title {
    public String title;
    public String description;
    public String url;
    public Color color;
    public IconURL2 footer;
    public UrlHolder2 thumbnail;
    public UrlHolder image;
    public IconURL author;
    public final List<NamedFlag> fields = new ArrayList<NamedFlag>();

    public Title setDescription(String string) {
        this.description = string;
        return this;
    }

    public Title setColor(Color color) {
        this.color = color;
        return this;
    }

    public Title setTitle(String string) {
        this.title = string;
        return this;
    }

    public Title setUrl(String string) {
        this.url = string;
        return this;
    }

    public Title setFooter(String string, String string2) {
        this.footer = new IconURL2(string, string2);
        return this;
    }

    public Title setImage(UrlHolder eY) {
        this.image = eY;
        return this;
    }

    public Title setThumbnail(String string) {
        this.thumbnail = new UrlHolder2(string);
        return this;
    }

    public Title setAuthor(IconURL iconURL) {
        this.author = iconURL;
        return this;
    }

    public Title addField(String string, String string2, boolean bl) {
        this.fields.add(new NamedFlag(string, string2, bl));
        return this;
    }

    public JsonObject toJson() {
        JsonElement jsonElement;
        JsonObject jsonObject = new JsonObject();
        if (this.title != null) {
            jsonObject.addProperty("title", this.title);
        }
        if (this.description != null) {
            jsonObject.addProperty("description", this.description);
        }
        if (this.url != null) {
            jsonObject.addProperty("url", this.url);
        }
        if (this.color != null) {
            jsonObject.addProperty("color", this.color.getRed() << 16 | this.color.getGreen() << 8 | this.color.getBlue());
        }
        if (this.footer != null) {
            jsonElement = new JsonObject();
            ((JsonObject)jsonElement).addProperty("text", this.footer.text());
            if (this.footer.iconUrl() != null) {
                ((JsonObject)jsonElement).addProperty("icon_url", this.footer.iconUrl());
            }
            jsonObject.add("footer", jsonElement);
        }
        if (this.image != null) {
            jsonElement = new JsonObject();
            ((JsonObject)jsonElement).addProperty("url", this.image.url());
            jsonObject.add("image", jsonElement);
        }
        if (this.thumbnail != null) {
            jsonElement = new JsonObject();
            ((JsonObject)jsonElement).addProperty("url", this.thumbnail.url());
            jsonObject.add("thumbnail", jsonElement);
        }
        if (this.author != null) {
            jsonElement = new JsonObject();
            ((JsonObject)jsonElement).addProperty("name", this.author.name());
            if (this.author.url() != null) {
                ((JsonObject)jsonElement).addProperty("url", this.author.url());
            }
            if (this.author.iconUrl() != null) {
                ((JsonObject)jsonElement).addProperty("icon_url", this.author.iconUrl());
            }
            jsonObject.add("author", jsonElement);
        }
        if (this.fields.isEmpty()) return jsonObject;
        jsonElement = new JsonArray();
        for (NamedFlag kM : this.fields) {
            JsonObject jsonObject2 = new JsonObject();
            jsonObject2.addProperty("name", kM.a());
            jsonObject2.addProperty("value", kM.b());
            jsonObject2.addProperty("inline", kM.c());
            ((JsonArray)jsonElement).add(jsonObject2);
        }
        jsonObject.add("fields", jsonElement);
        return jsonObject;
    }
}
