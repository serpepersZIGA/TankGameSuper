package com.mygdx.game;

import Data.DataImage;
import com.badlogic.gdx.*;
import com.badlogic.gdx.backends.lwjgl3.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.mygdx.game.Shader.LightingMainSystem.Light;
import com.mygdx.game.Weather.WeatherMainSystem;
import com.mygdx.game.Shader.FlameShader;
import com.mygdx.game.main.Main;
import org.lwjgl.opengl.GL;
import java.io.*;
import java.util.Locale;
import static org.lwjgl.opengl.GL11.*;

/** Offscreen throughput test. No socket, bot, game input or presentation timing. */
public final class FrameBenchmark extends ApplicationAdapter {
    public interface Driver {
        void start();
        void finish();
        void close();
    }
    private final Driver driver;
    private final int width = Integer.getInteger("bench.width", 1280);
    private final int height = Integer.getInteger("bench.height", 720);
    private final int warmup = Integer.getInteger("bench.warmup", 120);
    private final int samples = Integer.getInteger("bench.frames", 360);
    private final int repeats = Integer.getInteger("bench.runs", 3);
    private final String output = System.getProperty("bench.out", "bench");
    private final Main game = new Main(width, height, 120);
    private final String[] scenes = {"menu", "grid0", "grid16", "grid64", "fx"};
    private final int[] levels = {0, 0, 16, 64, 16};
    private final Sprite[] sprites = new Sprite[3];
    private final long[] nanos = new long[samples];
    private final int[] calls = new int[samples];
    private int scene, run, frame;
    private PrintWriter csv;

    public FrameBenchmark(Driver driver) { this.driver = driver; }

    public static void launch(Driver driver) {
        FrameBenchmark b = new FrameBenchmark(driver);
        Lwjgl3ApplicationConfiguration cfg = new Lwjgl3ApplicationConfiguration();
        cfg.setOpenGLEmulation(Lwjgl3ApplicationConfiguration.GLEmulation.GL30, 3, 0);
        cfg.setWindowedMode(b.width, b.height);
        cfg.setDecorated(false);
        cfg.setInitialVisible(false);
        cfg.disableAudio(true);
        cfg.useVsync(false);
        cfg.setForegroundFPS(0);
        cfg.setIdleFPS(0);
        new Lwjgl3Application(b, cfg);
    }

    @Override public void create() {
        System.out.println("GPU " + glGetString(GL_RENDERER) + " / " + glGetString(GL_VERSION));
        System.out.println("interop " + GL.getCapabilities().GL_EXT_memory_object_win32
            + " / " + GL.getCapabilities().GL_EXT_semaphore_win32);
        if (Gdx.graphics.getBackBufferWidth()!=width || Gdx.graphics.getBackBufferHeight()!=height)
            throw new IllegalStateException("Framebuffer mismatch " + Gdx.graphics.getBackBufferWidth() + "x" + Gdx.graphics.getBackBufferHeight());
        game.create();
        Gdx.input.setInputProcessor(null);
        WeatherMainSystem.WeatherGlobal = 0;
        sprites[0] = DataImage.TextureAtl.createSprite("grass_256_1");
        sprites[1] = DataImage.TextureAtl.createSprite("corpus_player");
        sprites[2] = DataImage.TextureAtl.createSprite("tower_player");
        if (driver != null) driver.start();
        try { csv = new PrintWriter(output + ".csv", "UTF-8"); }
        catch (IOException e) { throw new RuntimeException(e); }
        csv.println("scene,run,frame,ns,batches");
        System.out.println("BEGIN " + width + "x" + height + " " + output);
    }

    private void prepare() {
        if (scene == 0) return;
        Main.LightSystem.setMinLightness(0.55f);
        Main.LightSystem.lightsRender.clear();
        for (int i = 0; i < levels[scene]; i++) {
            Light l = new Light();
            l.position.set(Main.RC.x2 + ((i*373+80)%width)/Main.Zoom,
                           Main.RC.y2 + ((i*179+60)%height)/Main.Zoom);
            l.color.set(0.9f,0.65f,0.4f,1);
            l.radiusZoom = 100;
            l.radiusZoom2 = 50;
            l.intensity = 0.6f;
            Main.LightSystem.lightsRender.add(l);
        }
    }

    private void grid() {
        glClear(GL_COLOR_BUFFER_BIT);
        SpriteBatch batch = Main.Batch;
        Main.LightSystem.begin(batch);
        batch.begin();
        for (int y=0; y<height; y+=64)
            for (int x=0; x<width; x+=64) {
                sprites[0].setBounds(x,y,64,64);
                sprites[0].draw(batch);
            }
        for (int j=0; j<96; j++) {
            float x = (j%12 + .5f)*width/12, y = (j/12 + .5f)*height/8;
            Sprite body = sprites[1], turret = sprites[2];
            body.setBounds(x-15,y-38,30,76);
            body.setOriginCenter();
            body.setRotation((j*37)%360);
            body.draw(batch);
            turret.setBounds(x-17,y-11,34,22);
            turret.setOriginCenter();
            turret.setRotation((j*73)%360);
            turret.draw(batch);
        }
        if (scene==4) {
            batch.setShader(FlameShader.shader);
            FlameShader.time = 1.25f;
            FlameShader.shader.setUniformf("u_time",FlameShader.time);
            for (int j=0;j<24;j++)
                batch.draw(sprites[0].getTexture(),(j*97)%width,(j*183)%height,96,96);
            batch.setShader(WeatherMainSystem.shaderRipple);
            WeatherMainSystem.time = 1.25f;
            WeatherMainSystem.shaderRipple.setUniformf("u_resolution",width,height);
            WeatherMainSystem.shaderRipple.setUniformf("u_time",WeatherMainSystem.time);
            for (int j=0;j<36;j++)
                batch.draw(sprites[0].getTexture(),(j*127)%width,(j*473)%height,128,128);
            batch.setShader(WeatherMainSystem.shader);
            WeatherMainSystem.shader.setUniformf("u_resolution",width,height);
            for (int j=0;j<100;j++)
                batch.draw(sprites[0].getTexture(),(j*379)%width,(j*233)%height,3,14);
        }
        batch.end();
    }

    @Override public void render() {
        if (scene >= scenes.length) return;
        if (frame == 0) prepare();
        int before = Main.Batch.totalRenderCalls;
        long start = System.nanoTime();
        if (scene == 0) game.render(); else grid();
        if (driver != null) driver.finish();
        glFinish();
        long elapsed = System.nanoTime() - start;
        if (frame >= warmup) {
            nanos[frame-warmup] = elapsed;
            calls[frame-warmup] = Main.Batch.totalRenderCalls - before;
        }
        if (++frame < warmup + samples) return;
        if (glGetError()!=GL_NO_ERROR) throw new IllegalStateException("OpenGL error");
        if (run==0) {
            Pixmap p = Pixmap.createFromFrameBuffer(0,0,width,height);
            PixmapIO.writePNG(Gdx.files.local(output+"-"+scenes[scene]+".png"),p,-1,true);
            p.dispose();
        }
        long sum = 0;
        for (int i=0; i<samples; i++) {
            sum += nanos[i];
            csv.println(scenes[scene]+","+(run+1)+","+i+","+nanos[i]+","+calls[i]);
        }
        if (csv.checkError()) throw new IllegalStateException("CSV write failed");
        System.out.printf(Locale.ROOT,"%s run %d %.3f ms, %.1f FPS, %d batches%n",
            scenes[scene],run+1,sum/1e6/samples,1e9*samples/sum,calls[0]);
        frame = 0;
        if (++run == repeats) {
            run = 0;
            if (++scene == scenes.length) {
                csv.close();
                Gdx.app.exit();
            }
        }
    }

    @Override public void dispose() {
        if (driver != null) driver.close();
        game.dispose();
    }
}
