package com.mygdx.game;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.mygdx.game.main.Main;

/** Keep the original batch alive for instant rollback, including a failed Vulkan startup. */
final class VulkanDriver implements FrameBenchmark.Driver {
    static final class Failure extends RuntimeException {
        Failure(String message) { super(message); }
        Failure(Throwable cause) { super(cause); }
    }
    private SpriteBatch original;
    private VulkanBatch batch;
    private VulkanDevice gpu;

    @Override public void start() {
        original = Main.Batch;
        try {
            gpu = new VulkanDevice();
            gpu.init(Main.screenWidth, Main.screenHeight);
            batch = new VulkanBatch(gpu);
            Main.Batch = batch;
        } catch (RuntimeException | LinkageError e) {
            close();
            throw e;
        }
    }

    @Override public void finish() {
        try { gpu.submit(); }
        catch (RuntimeException | LinkageError e) { throw new Failure(e); }
    }

    @Override public void close() {
        if (original != null) Main.Batch = original;
        if (batch != null) batch.dispose();
        if (gpu != null) gpu.close();
        batch = null;
        gpu = null;
        original = null;
    }
}
