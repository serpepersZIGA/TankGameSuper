package com.mygdx.game;

import com.badlogic.gdx.*;
import com.badlogic.gdx.backends.lwjgl3.*;
import com.mygdx.game.main.Main;
import com.mygdx.game.Weather.WeatherMainSystem;
import static org.lwjgl.opengl.GL11.*;

/** Integration smoke test. Invoke as a separate desktop main class. */
public final class SwitchSmoke extends ApplicationAdapter {
    private final GameRenderer game = new GameRenderer(new Main(1280,720,120),false);
    private int frame;
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration cfg = new Lwjgl3ApplicationConfiguration();
        cfg.setOpenGLEmulation(Lwjgl3ApplicationConfiguration.GLEmulation.GL30,3,0);
        cfg.setWindowedMode(1280,720);
        cfg.setInitialVisible(false);
        cfg.disableAudio(true);
        cfg.useVsync(false);
        new Lwjgl3Application(new SwitchSmoke(),cfg);
    }

    @Override public void create() {
        game.create();
        Gdx.input.setInputProcessor(null);
        WeatherMainSystem.WeatherGlobal=1;
    }

    @Override public void render() {
        if (frame>=100) return;
        if (frame!=0 && frame%20==0) game.toggle();
        game.render();
        glFinish();
        boolean expected = ((frame/20)%2)==1;
        if ((Main.Batch instanceof VulkanBatch)!=expected || glGetError()!=GL_NO_ERROR)
            throw new IllegalStateException("Backend mismatch or GL error at frame "+frame);
        if (++frame==100) {
            System.out.println("PASS: GL / Vulkan / GL / Vulkan / GL, 100 menu frames with rain");
            Gdx.app.exit();
        }
    }

    @Override public void dispose() { game.dispose(); }
}
