package com.mygdx.game;

import com.badlogic.gdx.*;
import com.mygdx.game.main.Main;

/** Switch only at a frame boundary. Simulation, controls and network stay alive. */
final class GameRenderer extends ApplicationAdapter {
    private final Main game;
    private boolean requested;
    private VulkanDriver vk;

    GameRenderer(Main game, boolean vulkan) {
        this.game = game;
        requested = vulkan;
    }

    @Override public void create() {
        game.create();
        if (requested) activate();
        else title();
    }

    private void title() {
        Gdx.graphics.setTitle("TankSimulator | " + (vk == null ? "OpenGL" : "Vulkan + GL present") + " | F6");
    }

    private void activate() {
        try {
            vk = new VulkanDriver();
            vk.start();
            title();
        } catch (RuntimeException | LinkageError failure) {
            fallback(failure);
        }
    }

    private void fallback(Throwable cause) {
        if (cause != null) Gdx.app.error("Renderer", "Returning to OpenGL", cause);
        if (vk != null) vk.close();
        vk = null;
        title();
    }

    void toggle() {
        if (vk == null) activate();
        else fallback(null);
    }

    @Override public void render() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.F6)) toggle();
        try {
            game.render();
            if (vk != null) vk.finish();
        } catch (VulkanDriver.Failure failure) {
            // Never run the simulation twice to redraw a failed frame.
            fallback(failure);
        }
    }

    @Override public void resize(int w, int h) { game.resize(w,h); }
    @Override public void pause() { game.pause(); }
    @Override public void resume() { game.resume(); }
    @Override public void dispose() {
        if (vk != null) vk.close();
        game.dispose();
    }
}
