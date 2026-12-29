package com.mygdx.game.method;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.tools.texturepacker.TexturePacker;

public class PackAtlas {
    public static void main(String[] args) {
        TexturePacker.Settings s = new TexturePacker.Settings();
        s.flattenPaths = true;
        s.useIndexes = false;
        s.maxWidth = 2048;
        s.maxHeight = 2048;
        s.pot = true;
        s.paddingX = 2;
        s.paddingY = 2;
        s.filterMin = Texture.TextureFilter.Linear;
        s.filterMag = Texture.TextureFilter.Linear;
        s.duplicatePadding = true;

        TexturePacker.process(s, "assets/image", "assets/atlas", "pack");
    }
}
