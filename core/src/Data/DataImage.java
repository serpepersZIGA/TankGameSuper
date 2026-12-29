package Data;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class DataImage {
    public static TextureAtlas TextureAtl;

    public DataImage() {
        TextureAtl = new TextureAtlas(Gdx.files.internal("atlas/pack.atlas"));
    }

    public static Sprite getSprite(String name) {
        Sprite s = TextureAtl.createSprite(name);
        if (s == null) {
            Gdx.app.error("DataImage", "Sprite not found: " + name);
        }
        return s;
    }

    public static TextureRegion getRegion(String name) {
        return TextureAtl.findRegion(name);
    }

    public static void dispose() {
        if (TextureAtl != null) TextureAtl.dispose();
    }
}