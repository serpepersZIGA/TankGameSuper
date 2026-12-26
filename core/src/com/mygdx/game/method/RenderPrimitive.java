package com.mygdx.game.method;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.utils.Disposable;

import static com.mygdx.game.main.Main.*;

public class RenderPrimitive implements Disposable {
    //public final PolygonSpriteBatch polyBatch;
    private final Texture whiteCircle;
    private final Texture whiteRect;

    public RenderPrimitive() {
        whiteRect = createRect();
        whiteCircle = createWhitePixel();
        //polyBatch = new PolygonSpriteBatch(32767, LightSystem.shader);


    }
    private Texture createRect() {
        Pixmap pixmap = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        pixmap.setColor(1f, 1f, 1f, 1f);
        pixmap.fillRectangle(0, 0, 64,64);

        Texture RectTexture = new Texture(pixmap);
        RectTexture.setFilter(
                Texture.TextureFilter.Linear,
                Texture.TextureFilter.Linear
        );
        pixmap.dispose();
        return RectTexture;
    }
    private Texture createWhitePixel() {
        Pixmap pixmap = new Pixmap(64, 64, Pixmap.Format.RGBA8888);
        pixmap.setColor(1f, 1f, 1f, 1f);
        pixmap.fillCircle(32, 32, 31);

        Texture circleTexture = new Texture(pixmap);
        circleTexture.setFilter(
                Texture.TextureFilter.Linear,
                Texture.TextureFilter.Linear
        );
        pixmap.dispose();
        return circleTexture;
    }

    public void rect(float x, float y, float width, float height, Color color) {
        Batch.setColor(color);
        Batch.draw(
                whiteRect,
                x,
                y,
                width,
                height
        );
    }

    public void circle(float centerX, float centerY, float radius, Color color) {
        Batch.setColor(color);
        Batch.draw(
                whiteCircle,
                centerX,
                centerY,
                radius,
                radius
        );
    }


    @Override final
    public void dispose() {
        //polyBatch.dispose();
        whiteCircle.dispose();
        whiteRect.dispose();
        //shader.dispose();
    }
}
