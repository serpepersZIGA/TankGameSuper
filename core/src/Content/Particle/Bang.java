package Content.Particle;

import com.badlogic.gdx.graphics.Color;
import com.mygdx.game.main.Main;
import com.mygdx.game.method.rand;
import com.mygdx.game.particle.Particle;


public class Bang extends Particle {
    public Bang(float x, float y, float size){
        this.x = x;
        this.y = y;
        this.size = size;
        this.size_render = (int)(size*Main.Zoom);
        this.interval_rise_size = 12;
        this.time_delete = 0.25f;
        this.r = (float)0.0039215f*(160+rand.rand(70));
        this.g = (float)0.0039215f*(90+rand.rand(60));
        this.b = (float)0.0039215f*(20+rand.rand(3));
    }
    @Override final
    public void all_action() {
        size_rise();
        float[]xy = Main.RC.render_objZoom(this.x,this.y);
        size_render2 = (int)(size* Main.Zoom*0.5f);
        Main.Render.circle(xy[0]-size_render2,xy[1]-size_render2
                ,(int)(size* Main.Zoom),new Color(r,g,b,(float)0.4));
        timer(Main.BangList);
    }

}
