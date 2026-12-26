package com.mygdx.game.bull;
import com.mygdx.game.Network.BullPacket;
import com.mygdx.game.Shader.LightingMainSystem;
import com.mygdx.game.bull.Updater.UpdateRegister;
import com.mygdx.game.bull.Updater.UpdaterBullet;
import com.mygdx.game.main.Main;

import com.mygdx.game.method.Method;
import com.mygdx.game.method.move;
import com.mygdx.game.method.rand;
import Content.Particle.Acid;
import Content.Particle.FlameSpawn;
import Content.Particle.Bang;
import com.mygdx.game.FunctionalComponent.FunctionalList;
import com.mygdx.game.unit.Unit;

import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.io.Serializable;
import java.util.ArrayList;

import static com.mygdx.game.Shader.LightingMainSystem.LightingRender;
import static com.mygdx.game.bull.BulletRegister.*;
import static com.mygdx.game.main.Main.*;
import static com.mygdx.game.method.pow2.pow2;
import static java.lang.StrictMath.*;

public abstract class Bullet implements Serializable,Cloneable {
    public float x,y,speed,damage,penetration,rotation,speed_x,speed_y,damage_fragment,penetration_fragment,t_damage,time;
    public int size,AmountFragment,x_rend,y_rend,size_render,x2,y2,sizeRandom,ind,size2,size_render2;
    public static float r_wane = 3.5f/255f,g_wane= 1.5f/255f,b_wane= 1f/255f;
    public UpdaterBullet updaterBullet;
    public float  r,g,b;
    public boolean AcidSpawn,TypeShape;
    public int ID;
    public int xMap,yMap;
    public boolean BangSpawn;
    public boolean FlameSpawn,clear_sost;
    public byte type_team,height;
    public Unit unitB;
    public Ellipse2D eclipse;
    public static ArrayList<Bullet>BulletListClear = new ArrayList<>();
    public static ArrayList<Integer> BulletListInd = new ArrayList<>();
    public ArrayList<Unit>UnitListCollision;

    //public static ArrayList<Bullet> BulletListDown=new ArrayList<Bullet>(),BulletListUp=new ArrayList<Bullet>();
    public FunctionalList functionalList;
    public Bullet(float r,float g,float b,boolean TypeShape,int width,int height,int SizeRandom,int ID,FunctionalList func
            ,boolean BangSpawn,boolean AcidSpawn,boolean FlameSpawn){
        this.r = r;
        this.g = g;
        this.b = b;
        this.ID = ID;
        this.functionalList = func.clone();
        this.TypeShape = TypeShape;
        this.sizeRandom = SizeRandom;
        this.BangSpawn = BangSpawn;
        this.AcidSpawn = AcidSpawn;
        this.FlameSpawn = FlameSpawn;
        IDBullet.add(new Object[]{this,ID});
        if(TypeShape){
            updaterBullet = UpdateRegister.CircleBullet;
            size = width;
        }
        else{
            updaterBullet = UpdateRegister.RectBullet;
            this.x2 = width;
            this.y2 = height;
        }
    }
    public void BulletAdd(float x, float y, float rotation, float damage, float penetration, float damage_fragment,
                        float penetration_fragment, byte type_team, byte height,float tDamage,
                        float speed,int AmountFragment,float time,Unit unit){
        Bullet bullet;
        try {
            bullet = (Bullet) this.clone();
            bullet.x = x;
            bullet.y = y;
            bullet.rotation = rotation;
            bullet.damage = damage;
            bullet.penetration = penetration;
            bullet.damage_fragment = damage_fragment;
            bullet.penetration_fragment = penetration_fragment;
            bullet.type_team = type_team;
            bullet.height = height;
            bullet.speed = speed;
            bullet.AmountFragment = AmountFragment;
            bullet.t_damage = tDamage;
            bullet.time = time;
            bullet.UnitListCollision = new ArrayList<>();
            if(bullet.TypeShape){
                bullet.size = (bullet.size + rand.rand(bullet.sizeRandom))*2;
            }
            else {
                bullet.x2 +=rand.rand(bullet.sizeRandom);
                bullet.y2 +=rand.rand(bullet.sizeRandom);
                bullet.size = bullet.x2;
            }
            bullet.size_render = (int)(bullet.size*Main.Zoom);
            bullet.size_render2 = (int)(bullet.size2*Main.Zoom);
            bullet.speed_save();
//            switch (bullet.height){
//                case 1:
//                    BulletListDown.add(bullet);
//                    break;
//                case 2:
//                    BulletListUp.add(bullet);
//                    break;
//            }

            BullPacket bullPacket1 = new BullPacket();
            unit.bull_packets(bullPacket1,bullet);
            PacketBull.add(bullPacket1);
            BulletAddList.add(bullet);
//            for(int i = 0;i<BulletList.size();i++) {
//                //Bullet bull = BulletList.get(i);
//                if(BulletList.get(i) == null) {
//                    bullet.ind = i;
//                    BulletListInd.add(bullet.ind);
//                    BulletList.set(i,bullet);
//                    return;
//                }
//            }
//            bullet.ind = BulletList.size();
//            BulletListInd.add(bullet.ind);
//            BulletList.add(bullet);
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }
    public void BulletAdd(float x, float y, float rotation, float damage, float penetration, float damage_fragment,
                          float penetration_fragment, byte type_team, byte height,float tDamage,
                          float speed,int AmountFragment,float time){
        Bullet bullet;
        try {
            bullet = (Bullet) this.clone();
            bullet.x = x;
            bullet.y = y;
            bullet.rotation = rotation;
            bullet.damage = damage;
            bullet.penetration = penetration;
            bullet.damage_fragment = damage_fragment;
            bullet.penetration_fragment = penetration_fragment;
            bullet.type_team = type_team;
            bullet.height = height;
            bullet.speed = speed;
            bullet.AmountFragment = AmountFragment;
            bullet.t_damage = tDamage;
            bullet.time = time;
            bullet.UnitListCollision = new ArrayList<>();
            if(bullet.TypeShape){
                bullet.size = (bullet.size + rand.rand(bullet.sizeRandom))*2;
            }
            else {
                bullet.x2 +=rand.rand(bullet.sizeRandom);
                bullet.y2 +=rand.rand(bullet.sizeRandom);
                bullet.size = bullet.x2;
            }
            bullet.size_render = (int)(bullet.size*Main.Zoom);
            bullet.size_render2 = (int)(bullet.size2*Main.Zoom);
            bullet.speed_save();
//            switch (bullet.height){
//                case 1:
//                    BulletListDown.add(bullet);
//                    break;
//                case 2:
//                    BulletListUp.add(bullet);
//                    break;
//            }

            for(int i = 0;i<BulletList.size();i++) {
                //Bullet bull = BulletList.get(i);
                if(BulletList.get(i) == null) {
                    bullet.ind = i;
                    BulletListInd.add(bullet.ind);
                    BulletList.set(i,bullet);
                    return;
                }
            }
            bullet.eclipse = new Ellipse2D.Double(bullet.x, bullet.y, bullet.size,bullet.size);
            bullet.ind = BulletList.size();

            BulletAddList.add(bullet);
            BulletListInd.add(bullet.ind);
            BulletList.add(bullet);
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }
    public void BulletAddClient(float x, float y, float rotation, byte type_team, byte height,
                          float speed,float time){
        Bullet bullet;
        try {
            bullet = (Bullet) this.clone();
            bullet.x = x;
            bullet.y = y;
            bullet.rotation = rotation;
            bullet.type_team = type_team;
            bullet.height = height;
            bullet.speed = speed;
            bullet.time = time;
            bullet.UnitListCollision = new ArrayList<>();
            if(bullet.TypeShape){
                bullet.size = (bullet.size + rand.rand(bullet.sizeRandom))*2;
            }
            else {
                bullet.x2 +=rand.rand(bullet.sizeRandom);
                bullet.y2 +=rand.rand(bullet.sizeRandom);
                bullet.size = bullet.x2;
            }
            bullet.size_render = (int)(bullet.size*Main.Zoom);
            bullet.size_render2 = (int)(bullet.size2*Main.Zoom);
            bullet.speed_save();
            bullet.eclipse = new Ellipse2D.Double(bullet.x, bullet.y, bullet.size,bullet.size);
//            switch (bullet.height){
//                case 1:
//                    BulletListDown.add(bullet);
//                    break;
//                case 2:
//                    BulletListUp.add(bullet);
//                    break;
//            }

            BulletAddList.add(bullet);
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }
    public Bullet BulletAdd2(float x, float y, float rotation, float damage, float penetration, float damage_fragment,
                          float penetration_fragment, byte type_team, byte height,float tDamage,
                          float speed,int AmountFragment,int time){
        Bullet bullet;
        try {
            bullet = (Bullet) this.clone();
            bullet.x = x;
            bullet.y = y;
            bullet.rotation = rotation;
            bullet.damage = damage;
            bullet.penetration = penetration;
            bullet.damage_fragment = damage_fragment;
            bullet.penetration_fragment = penetration_fragment;
            bullet.type_team = type_team;
            bullet.height = height;
            bullet.speed = speed;
            bullet.AmountFragment = AmountFragment;
            bullet.t_damage = tDamage;
            bullet.time = time;
            bullet.UnitListCollision = new ArrayList<>();
            if(bullet.TypeShape){
                bullet.size = (bullet.size + rand.rand(bullet.sizeRandom))*2;
            }
            else {
                bullet.x2 +=rand.rand(bullet.sizeRandom);
                bullet.y2 +=rand.rand(bullet.sizeRandom);
                bullet.size = bullet.x2;
            }
            bullet.eclipse = new Ellipse2D.Double(bullet.x, bullet.y, bullet.size,bullet.size);
            bullet.size_render = (int)(bullet.size*Main.Zoom);
            bullet.size_render2 = (int)(bullet.size2*Main.Zoom);
            bullet.speed_save();
            return bullet;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }

    }
//    public Bullet(float x, float y, float rotation, float damage, float penetration, byte type_time, byte height){
//
//    }
    protected final void speed_save(){
        this.speed_x = move.move_sin(this.speed,this.rotation);
        this.speed_y = move.move_cos(this.speed,this.rotation);
    }
    protected final void bull_move_xy(){
        this.x += this.speed_x * TimeGlobalBullet;
        this.y += this.speed_y * TimeGlobalBullet;
    }
    protected final void color_fire(){
        if(this.b >0){this.b-= b_wane;}
        if(this.g> 0){this.g -=g_wane;}
        if(this.r > 0){this.r-= r_wane;}
    }
    protected final void spawn_flame(){
        if(1 == rand.rand(16)){
            R_LOCK.lock();
            try {
                Main.FlameSpawnList.add(new FlameSpawn(this.x, this.y));
            }
            finally {
                R_LOCK.unlock();
            }

        }
    }
    public final void center_render(){
        float[] xy = RC.render_objZoom(this.x,this.y);
        this.x_rend = (int) xy[0];
        this.y_rend = (int) xy[1];
    }
    protected final void spawn_acid(){
        if(1 == rand.rand(3)){
            R_LOCK.lock();
            try {
                Main.LiquidList.add(new Acid(this.x, this.y));
            }
            finally {R_LOCK.unlock();}
        }
    }
    protected void Clear(){
        if(this.clear_sost){
            BulletListClear.add(this);
        }
    }

    public final void clear(){
        //if(this.clear_sost){
        if(BangSpawn) {
            Main.BangList.add(new Bang(this.x, this.y, 4));
        }
        if(FlameSpawn) {spawn_flame();}
        if(AcidSpawn){spawn_acid();}
        for (int l = 0; l<AmountFragment; l++) {
            Bullet bullet = BulletFragment.BulletAdd2(this.x,this.y,rand.rand(360),damage_fragment,penetration_fragment,
                    0,0,type_team,height,0,12+rand.rand(6),0,
                    65+rand.rand(35));
            PackBulletFragment(bullet);
            BulletAddList.add(bullet);
//               R_LOCK.lock();
//               try {
//            boolean conf = false;
//            for(int i = 0;i<BulletList.size();i++) {
//                //Bullet bull = BulletList.get(i);
//                if(BulletList.get(i) == null) {
//                    bullet.ind = i;
//                    BulletListInd.add((Integer)bullet.ind);
//                    BulletList.set(i,bullet);
//                    conf = true;
//                    break;
//                }
//            }
//            if(!conf) {
//                bullet.ind = BulletList.size();
//                BulletListInd.add((Integer)bullet.ind);
//                BulletList.add(bullet);
//            }
                //}
//                finally {
//                    R_LOCK.unlock();
//                }
//                switch (bullet.height){
//                    case 1:
//                        BulletListDown.add(bullet);
//                        break;
//                    case 2:
//                        BulletListUp.add(bullet);
//                        break;
//                }
            }
//            switch (this.height){
//                case 1:
//                    BulletListDown.remove(this);
//                    break;
//                case 2:
//                    BulletListUp.remove(this);
//                    break;
//            }
        BulletListInd.remove((Integer) this.ind);
        BulletList.set(this.ind,null);
                //Main.BulletList.remove(this);

        //}
    }

    public final void clearClient(){
        if(BangSpawn) {
            Main.BangList.add(new Bang(this.x, this.y, 4));
        }
        if(FlameSpawn) {spawn_flame();}
        if(AcidSpawn){spawn_acid();}
//           switch (this.height){
//               case 1:
//                   BulletListDown.remove(this);
//                   break;
//               case 2:
//                   BulletListUp.remove(this);
//                   break;
//           }
//           R_LOCK.lock();
//           try {
        //BulletListInd.remove((Integer)ind);
        BulletListInd.remove((Integer) this.ind);
        BulletList.set(ind,null);
        //BulletListInd.add(this.);
        // }
//           finally {
//               R_LOCK.unlock();
//           }

    }
    public void all_action(){
//        this.update();
        this.eclipse = new Ellipse2D.Double(this.x, this.y, this.size,this.size);
        this.functionalList.FunctionalIterationAnHost(this);
        this.bull_move_xy();
        this.CorpusBullet();
        this.bullClearTime();
        this.Clear();

    }
    public void all_action_client(){
//        this.update();
        this.eclipse = new Ellipse2D.Double(this.x, this.y, this.size,this.size);
        this.functionalList.FunctionalIterationAnClient(this);
        this.bull_move_xy();
        this.CorpusBulletClient();
        this.bullClearTime();
        this.Clear();
    }
    public void update(){
        updaterBullet.Update(this);
    }
    protected final void bullClearTime(){
        time -= TimeGlobalBullet;
        if(time<0){this.clear_sost = true;}
    }
    public void BuildBulletCollision() {
        int yMaps = (int) (y * Main.WidthBlockDivided) - 1;
        int xMaps = (int) (x * Main.WidthBlockDivided) - 1;
        if (xMaps !=xMap || yMaps != yMap){
                xMap = xMaps;
                yMap = yMaps;
                this.UnitListCollision.clear();
                for (int i = 0; i < UnitList.size(); i++) {
                    Unit unit = UnitList.get(i);
                    if (this.type_team != unit.team && abs(unit.XMap - this.xMap) < 5 && abs(unit.YMap - this.yMap) < 5) {
                        this.UnitListCollision.add(unit);
                    }
                }
                for (int i = 0; i < DebrisList.size(); i++) {
                    Unit unit = DebrisList.get(i);
                    if (abs(unit.XMap - this.xMap) < 5 && abs(unit.YMap - this.yMap) < 5) {
                        this.UnitListCollision.add(unit);
                    }
                }

            if (xMap > -1 && yMap > -1 && xMap < Main.xMap && yMap < Main.yMap) {
                if (BlockList2D.get(yMap).get(xMap).passability & height == 1) {
                    this.clear_sost = true;
                    if (FlameSpawn) {
                        BuildingList.get(BlockList2D.get(yMap).get(xMap).iBuilding).time_flame += 10;
                        for (LightingMainSystem.Light light :
                                BuildingList.get(BlockList2D.get(yMap).get(xMap)
                                        .iBuilding).Lighting) {
                            light.work = true;
                            //LightingRender2(light);
                        }
                        LightingRender();
                    }
                }
            } else {
                this.clear_sost = true;
        }
    }
    }
    public static void BulletCollisionSync(){
        for(int i2 = 0; i2<BulletListInd.size();i2++) {
            Bullet bullet = BulletList.get(BulletListInd.get(i2));
            synchronized (bullet.UnitListCollision){
            bullet.UnitListCollision.clear();
            for (int i = 0; i < UnitList.size(); i++) {
                Unit unit = UnitList.get(i);
                if (bullet.type_team != unit.team && abs(unit.XMap - bullet.xMap) < 5 && abs(unit.YMap - bullet.yMap) < 5) {
                    bullet.UnitListCollision.add(unit);
                }
            }
            for (int i = 0; i < DebrisList.size(); i++) {
                Unit unit = DebrisList.get(i);
                if (abs(unit.XMap - bullet.xMap) < 5 && abs(unit.YMap - bullet.yMap) < 5) {
                    bullet.UnitListCollision.add(unit);
                }
            }
            }
        }
    }
    public static void BulletCollisionSync(Unit unit){
        for(int i2 = 0; i2<BulletListInd.size();i2++) {
            Bullet bullet = BulletList.get(BulletListInd.get(i2));
            //bullet.UnitListCollision.clear();
            if (bullet.type_team != unit.team && abs(unit.XMap - bullet.xMap) < 5 && abs(unit.YMap - bullet.yMap) < 5) {
                bullet.UnitListCollision.add(unit);
            }
        }
    }
    public void PackBulletFragment(Bullet bullet){
        BullPacket pack = new BullPacket();
        pack.x = bullet.x;
        pack.y = bullet.y;
        pack.team = bullet.type_team;
        pack.rotation = bullet.rotation;
        pack.time = bullet.time;
        pack.speed = bullet.speed;
        pack.height = bullet.height;
        pack.ID = bullet.ID;
        PacketBull.add(pack);

    }
//    protected final void CorpusBullet(){
//        for(int i = 0;i< UnitList.size();i++) {
//            Unit unit = UnitList.get(i);
//            if (this.type_team != unit.team & rect_bull((int)unit.x,(int)unit.y,(int)unit.corpus_width,
//                   (int)unit.corpus_height,(int)this.x,(int)this.y,this.size,-unit.rotation_corpus)) {
//               unit.time_trigger_bull_bot = unit.time_trigger_bull;
//               armor_damage(unit);
//               unit.green_len = ((float) unit.hp / unit.max_hp) * Option.size_x_indicator;
//               return;
//           }
//        }
//        for(int i = 0;i< DebrisList.size();i++) {
//            Unit unit = DebrisList.get(i);
//            if (rect_bull((int)unit.x, (int)unit.y,(int)unit.corpus_width,(int)unit.corpus_height,(int)this.x,(int)this.y,
//                    this.size,-unit.rotation_corpus)) {
//                unit.time_trigger_bull_bot = unit.time_trigger_bull;
//                armor_damage(unit);
//                unit.green_len = ((float) unit.hp / unit.max_hp) * Option.size_x_indicator;
//                return;
//            }
//        }
//    }
    public void BulletCollisionUnit(){
        if(unitB == null)return;
        if(0 == unitB.team){
            armor_damage(unitB, unitB.armorFront);
            return;
        }
        //int x1 = (int) (unit.x);
        unitB.TeamKill = type_team;
        int y1 = (int) (unitB.y+ unitB.corpus_height_2);
        int Height = (int) (unitB.corpus_height*0.4f);
        int Height2 = (int) (unitB.corpus_height*0.2f);
        float Height3 =  unitB.corpus_height_2*0.2f;
        float[]xy1 = Method.tower_xy_2(unitB.x, y1-Height3,
                -Height,0,-unitB.rotation_corpus);
    //                 float[]xy2 = Method.tower_xy_2(unit.x,y1-unit.corpus_height_2*0.6f,
    //                         0.0f,0,-unit.rotation_corpus);
        float[]xy3 = Method.tower_xy_2(unitB.x,y1-Height3,
                Height,0,-unitB.rotation_corpus);

        if (rect_bull((int) xy1[0] ,(int) xy1[1], (int) unitB.corpus_width,Height2, -unitB.rotation_corpus,this.eclipse)) {
            armor_damage(unitB, unitB.armorBack);
            //System.out.println("1");
        }
        else if (rect_bull((int) xy3[0],
                (int) xy3[1]
                , (int) unitB.corpus_width,
                Height2, -unitB.rotation_corpus,this.eclipse)) {
            armor_damage(unitB, unitB.armorFront);
            //System.out.println("3");
        }
    //                 else if (rect_bull((int) xy2[0],
    //                         (int) xy2[1]
    //                 , (int) unit.corpus_width,
    //                         (int) ((int) unit.corpus_height*0.6), (int) this.x, (int) this.y, this.size, -unit.rotation_corpus)) {
    //                     armor_damage(unit,unit.armorCenter);
    //                     System.out.println("2");
    //                 }
        else{
            //System.out.println("4");
            armor_damage(unitB, unitB.armorCenter);
        }
        unitB.IndicatorHpInit();
        return;

    }
    protected final void CorpusBullet(){
        for(int i = 0;i< this.UnitListCollision.size();i++) {
            Unit unit = this.UnitListCollision.get(i);
            if (rect_bull(unit.area,this.eclipse)) {
                clear_sost = true;
                unitB = unit;
                return;
             }

        }

    }
    protected final void CorpusBulletClient(){
        for(int i = 0;i< this.UnitListCollision.size();i++) {
            Unit unit = this.UnitListCollision.get(i);
            if (rect_bull(unit.area,this.eclipse)) {
                clear_sost = true;
                return;
            }

        }

    }
    protected final void armor_damage(Unit unit,float armor){
        int DamageTotal = (int) (this.damage-((this.damage*0.01f*(armor-this.penetration))));
        if(DamageTotal>0) {
            unit.hp -= DamageTotal;
        }
        unit.t += this.t_damage;
        this.clear_sost = true;
    }
    protected final boolean rect_bull(Area area1,Ellipse2D circle){
        return area1.intersects(circle.getBounds2D());
    }

    protected final boolean rect_bull(int x1,int y1,int width,int height,double rotation,Ellipse2D circle){
        Rectangle2D rect1 = new Rectangle2D.Double(x1,y1,width,height);
        AffineTransform transform1 = new AffineTransform();
        transform1.rotate(Math.toRadians(-rotation), rect1.getCenterX(), rect1.getCenterY());
        Area area1 = new Area(rect1);
        area1.transform(transform1);

        return area1.intersects(circle.getBounds2D());
    }
    public boolean rectCollisionCenter(float cx, float cy, float w, float h,
                                       double rotationDeg, Area area2) {
        Rectangle2D r = new Rectangle2D.Double(cx - w * 0.5, cy - h * 0.5, w, h);
        AffineTransform t = new AffineTransform();
        t.rotate(Math.toRadians(rotationDeg), cx, cy);   // пивот = центр самого квадранта
        Area a = new Area(t.createTransformedShape(r));
        a.intersect(area2);
        return !a.isEmpty();
    }
    protected final boolean rectBull(
            int rectCenterX,
            int rectCenterY,
            int rectOffsetX,
            int rectOffsetY,
            int rectWidth,
            int rectHeight,
            int circleX,
            int circleY,
            int circleDiameter,
            double rotation
    ) {
        // Центр круга и радиус.
        // circleX и circleY считаются координатами левого верхнего угла круга.
        double radius = circleDiameter *0.5;

        double circleCenterX = circleX + radius;
        double circleCenterY = circleY + radius;

        /*
         * Переносим центр круга относительно центра прямоугольника
         */
        double dx = circleCenterX - rectCenterX;
        double dy = circleCenterY - rectCenterY;

        /*
         * Поворачиваем точку обратно на угол прямоугольника.
         * Так повернутый прямоугольник превращается в обычный.
         */
        double angle = Math.toRadians(-rotation);

        double localX = dx * Math.cos(angle) - dy * Math.sin(angle);
        double localY = dx * Math.sin(angle) + dy * Math.cos(angle);

        /*
         * Координаты прямоугольника в его локальной системе.
         */
        double left   = -rectOffsetX;
        double top    = -rectOffsetY;
        double right  = left + rectWidth;
        double bottom = top + rectHeight;

        /*
         * Находим ближайшую к центру круга точку прямоугольника.
         */
        double closestX = Math.max(left, Math.min(localX, right));
        double closestY = Math.max(top, Math.min(localY, bottom));

        double distanceX = localX - closestX;
        double distanceY = localY - closestY;

        /*
         * Сравниваем квадрат расстояния с квадратом радиуса.
         */
        return distanceX * distanceX + distanceY * distanceY
                <= radius * radius;
    }

    protected final boolean rect_bull2(int x1,int y1,int width,int height,int x,int y,int size,double rotation){
        Rectangle2D rect1 = new Rectangle2D.Double(x1,y1,width,height);
        AffineTransform transform1 = new AffineTransform();
        transform1.rotate(Math.toRadians(-rotation), rect1.getCenterX(), rect1.getCenterY());
        Area area1 = new Area(rect1);
        area1.transform(transform1);

        Ellipse2D circle = new Ellipse2D.Double(x,y,size,size);
        return area1.intersects(circle.getBounds2D());
    }
}
