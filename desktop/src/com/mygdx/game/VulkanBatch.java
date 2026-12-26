package com.mygdx.game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.mygdx.game.Shader.FlameShader;
import com.mygdx.game.Shader.LightingMainSystem.Light;
import com.mygdx.game.Shader.LightingMainSystem.LightSink;
import com.mygdx.game.Weather.WeatherMainSystem;
import com.mygdx.game.main.Main;
import java.util.ArrayList;
import java.nio.ByteBuffer;

/** Adapt the draw overloads used by Sprite, BitmapFont, particles and RenderPrimitive. */
final class VulkanBatch extends SpriteBatch implements LightSink {
    private final VulkanDevice gpu;
    private final ShaderProgram plain;
    private final float[] quad = new float[20];

    VulkanBatch(VulkanDevice gpu) {
        this.gpu = gpu;
        plain = getShader();
    }

    @Override public void snapshotLights(Color ambient, float minimum, ArrayList<Light> lights) {
        ByteBuffer data = gpu.pendingLights;
        int n = Math.min(100, lights.size());
        data.clear();
        data.putFloat(ambient.r).putFloat(ambient.g).putFloat(ambient.b).putFloat(ambient.a);
        data.putFloat(minimum).putInt(n);
        // std140: 32-byte header, 48-byte stride for struct Light.
        for (int i=0; i<n; i++) {
            Light l = lights.get(i);
            int base = 32 + i*48;
            if (l==null) {
                for (int k=0;k<48;k+=4) data.putFloat(base+k,0);
                continue;
            }
            float[] xy = Main.RC.render_objZoom(l.position.x,l.position.y);
            l.XRender=xy[0];
            l.YRender=xy[1];
            data.position(base);
            data.putFloat(xy[0]).putFloat(xy[1]);
            data.position(base+16);
            data.putFloat(l.color.r).putFloat(l.color.g).putFloat(l.color.b).putFloat(l.color.a);
            data.putFloat(l.intensity).putFloat(l.radiusZoom+l.radiusZoom2).putFloat(l.transparency);
        }
        data.clear();
    }

    @Override public void draw(Texture texture, float[] vertices, int offset, int count) {
        if (!isDrawing()) throw new IllegalStateException("Batch.begin required");
        ShaderProgram shader = getShader();
        int effect;
        float time = 0;
        if (shader==plain) effect = 0;
        else if (shader==Main.LightSystem.shader) effect = 1;
        else if (shader==FlameShader.shader) { effect = 2; time = FlameShader.time; }
        else if (shader==WeatherMainSystem.shader) effect = 3;
        else if (shader==WeatherMainSystem.shaderRipple) { effect = 4; time = WeatherMainSystem.time; }
        else throw new VulkanDriver.Failure("Unknown sprite shader");
        try {
            if (gpu.append(texture, vertices, offset, count, effect, time)) {
                renderCalls++;
                totalRenderCalls++;
            }
        } catch (RuntimeException | LinkageError e) { throw new VulkanDriver.Failure(e); }
    }

    private void vertex(int i,float x,float y,float u,float v) {
        quad[i]=x; quad[i+1]=y; quad[i+2]=getPackedColor(); quad[i+3]=u; quad[i+4]=v;
    }

    @Override public void draw(Texture t,float x,float y,float w,float h,float u,float v,float u2,float v2) {
        vertex(0,x,y,u,v); vertex(5,x,y+h,u,v2);
        vertex(10,x+w,y+h,u2,v2); vertex(15,x+w,y,u2,v);
        draw(t,quad,0,20);
    }

    @Override public void draw(Texture t,float x,float y,float w,float h) {
        draw(t,x,y,w,h,0,1,1,0);
    }
    @Override public void draw(Texture t,float x,float y) { draw(t,x,y,t.getWidth(),t.getHeight()); }
    @Override public void draw(TextureRegion r,float x,float y,float w,float h) {
        draw(r.getTexture(),x,y,w,h,r.getU(),r.getV2(),r.getU2(),r.getV());
    }
    @Override public void draw(TextureRegion r,float x,float y) {
        draw(r,x,y,r.getRegionWidth(),r.getRegionHeight());
    }
}
