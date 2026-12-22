package com.mygdx.game.unit.CollisionUnit;

import com.mygdx.game.method.Method;
import com.mygdx.game.unit.Unit;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;

import static com.mygdx.game.main.Main.*;
import static com.mygdx.game.main.Main.RC;
import static com.mygdx.game.method.Method.*;
import static com.mygdx.game.method.pow2.pow2;
import static java.lang.StrictMath.*;

public abstract class CollisionFunctional{
    public static float v = 0.2f;
    public static void PhysicCollision(Unit unit1,Unit unit2){
        // центр корпуса — вокруг него вращается танк
        float cx = unit1.x + unit1.corpus_width_2;
        float cy = unit1.y + unit1.corpus_height_2;

// полуразмеры квадранта (квадрант = четверть корпуса)
        float qw = unit1.corpus_width_2  * 0.5f;
        float qh = unit1.corpus_height_2 * 0.5f;

// в tower_xy_2: d2 -> локальное "вправо", d -> локальное "вниз"
        float rot = -unit1.rotation_corpus;
        float[]xy1 = Method.tower_xy_2(cx, cy,  qh, -qw, rot);
        float[]xy2 = Method.tower_xy_2(cx, cy,  qh,  qw, rot);
        float[]xy3 = Method.tower_xy_2(cx, cy, -qh, -qw, rot);
        float[]xy4 = Method.tower_xy_2(cx, cy, -qh,  qw, rot);

        float inertion;
        Rectangle rect1 = new Rectangle((int) unit2.x, (int) unit2.y,
                (int) unit2.corpus_width, (int) unit2.corpus_height); // Прямоугольник 1
        AffineTransform transform1 = new AffineTransform();
        transform1.rotate(Math.toRadians(unit2.rotation_corpus),rect1.getCenterX(),rect1.getCenterY());
        Area area1 = new Area(rect1);
        area1.transform(transform1);

        float w = qw * 2, h = qh * 2;
        float r1 = unit1.rotation_corpus;
        int torque = 0;
        boolean hit = false;

        if (unit1.rectCollisionCenter(xy1[0], xy1[1], w, h, r1, area1)) { torque += 1; hit = true; }
        if (unit1.rectCollisionCenter(xy2[0], xy2[1], w, h, r1, area1)) { torque -= 1; hit = true; }
        if (unit1.rectCollisionCenter(xy3[0], xy3[1], w, h, r1, area1)) { torque -= 1; hit = true; }
        if (unit1.rectCollisionCenter(xy4[0], xy4[1], w, h, r1, area1)) { torque += 1; hit = true; }

        if (hit) {
            if (torque != 0) {
                inertion = (abs(unit2.speed) + 0.2f) * v;
                float mass1 = (float) unit2.Mass /unit1.Mass;
                //float mass2 = (float) unit2.Mass /unit.Mass;
                if(mass1 > 1f){
                    mass1 = 1f;
                }
                //else {
                    //mass2 = 1f;
                //}
                TowerRotate(unit1, Math.signum(torque) * inertion*mass1);
            }
               // ровно один раз
        }


        unit1.IndicatorHpInit();
        return;


    }
    public static void PhysicCollisionBuild(Unit unit1,Area area1){
        // центр корпуса — вокруг него вращается танк
        float cx = unit1.x + unit1.corpus_width_2;
        float cy = unit1.y + unit1.corpus_height_2;

// полуразмеры квадранта (квадрант = четверть корпуса)
        float qw = unit1.corpus_width_2  * 0.5f;
        float qh = unit1.corpus_height_2 * 0.5f;

// в tower_xy_2: d2 -> локальное "вправо", d -> локальное "вниз"
        float rot = -unit1.rotation_corpus;
        float[]xy1 = Method.tower_xy_2(cx, cy,  qh, -qw, rot);
        float[]xy2 = Method.tower_xy_2(cx, cy,  qh,  qw, rot);
        float[] xy3 = Method.tower_xy_2(cx, cy, -qh, -qw, rot);
        float[] xy4 = Method.tower_xy_2(cx, cy, -qh,  qw, rot);

        float inertion;

        float w = qw * 2, h = qh * 2;
        float r1 = unit1.rotation_corpus;
        int torque = 0;
        boolean hit = false;

        if (unit1.rectCollisionCenter(xy1[0], xy1[1], w, h, r1, area1)) { torque += 1; hit = true; }
        if (unit1.rectCollisionCenter(xy2[0], xy2[1], w, h, r1, area1)) { torque -= 1; hit = true; }
        if (unit1.rectCollisionCenter(xy3[0], xy3[1], w, h, r1, area1)) { torque -= 1; hit = true; }
        if (unit1.rectCollisionCenter(xy4[0], xy4[1], w, h, r1, area1)) { torque += 1; hit = true; }

        if (hit) {
            if (torque != 0) {
                inertion = (abs(unit1.speed) + 0.2f) * v;
                TowerRotate(unit1, Math.signum(torque) * inertion);
            }
            // ровно один раз
        }


        unit1.IndicatorHpInit();
        return;


    }
    public static void PhysicCollisionBullet(Unit unit1,Area area1){
        // центр корпуса — вокруг него вращается танк
        float cx = unit1.x + unit1.corpus_width_2;
        float cy = unit1.y + unit1.corpus_height_2;

// полуразмеры квадранта (квадрант = четверть корпуса)
        float qw = unit1.corpus_width_2;
        float qh = unit1.corpus_height_2 * 0.9f;

// в tower_xy_2: d2 -> локальное "вправо", d -> локальное "вниз"
        float rot = -unit1.rotation_corpus;
        float[]xy1 = Method.tower_xy_2(cx, cy,  -qh, 0, rot);
        float[]xy2 = Method.tower_xy_2(cx, cy,  qh,  0, rot);
//        float[] xy3 = Method.tower_xy_2(cx, cy, -qh, -qw, rot);
//        float[] xy4 = Method.tower_xy_2(cx, cy, -qh,  qw, rot);

        float inertion;

        float w = qw * 2, h = unit1.corpus_height_2 * 0.2f;
        float r1 = unit1.rotation_corpus;

        if (unit1.rectCollisionCenter(xy1[0], xy1[1], w, h, r1, area1)){}
        else if (unit1.rectCollisionCenter(xy2[0], xy2[1], w, h, r1, area1)) {}
        else{

        }
//        if (unit1.rectCollisionCenter(xy3[0], xy3[1], w, h, r1, area1)) { torque -= 1; hit = true; }
//        if (unit1.rectCollisionCenter(xy4[0], xy4[1], w, h, r1, area1)) { torque += 1; hit = true; }

//        if (hit) {
//            if (torque != 0) {
//                inertion = (abs(unit1.speed) + 0.2f) * v;
//                TowerRotate(unit1, Math.signum(torque) * inertion);
//            }
//            // ровно один раз
//        }


        unit1.IndicatorHpInit();
        return;


    }
    private boolean CollisionRectRect(Unit unit1,Unit unit2){
        Rectangle rect1 = new Rectangle((int) unit1.x, (int) unit1.y, (int) unit1.corpus_width, (int) unit1.corpus_height); // Прямоугольник 1
        Rectangle rect2 = new Rectangle((int) unit2.x, (int) unit2.y, (int) unit2.corpus_width, (int) unit2.corpus_height); // Прямоугольник 2

        // Создаем аффинное преобразование для поворота
        AffineTransform transform1 = new AffineTransform();
        transform1.rotate(Math.toRadians(unit1.rotation_corpus), rect1.getCenterX(), rect1.getCenterY());
        AffineTransform transform2 = new AffineTransform();
        transform2.rotate(Math.toRadians(unit2.rotation_corpus), rect2.getCenterX(), rect2.getCenterY());

        // Преобразование прямоугольников с учетом поворота
        Area area1 = new Area(rect1);
        area1.transform(transform1);
        Area area2 = new Area(rect2);
        area2.transform(transform2);

        // Вычисление пересечения двух преобразованных прямоугольников
        area1.intersect(area2);

        // Проверка наличия пересечения
        //Rectangle intersection = area1.getBounds();
        //System.out.println("Прямоугольники пересекаются. Результат: " + intersection);
        return !area1.isEmpty();

    }
    public static void physicCollision(Unit unit,Unit unit2){
        float x = unit2.x+unit2.corpus_width_2;
        float y = unit2.y+unit2.corpus_height_2;
        float[]xy;
        float inertion;
        float x_2 = unit.x+ unit.corpus_width_2;
        float y_2 = unit.y+ unit.corpus_height_2;
        xy = Method.tower_xy(x,y,-unit2.corpus_height_2,-unit2.rotation_corpus);
        float x_1_2 = xy[0];
        float y_1_2 = xy[1];
        xy = Method.tower_xy(x_2,y_2,-unit.corpus_height_2,-unit.rotation_corpus);
        float x_2_2 = xy[0];
        float y_2_2 = xy[1];
        if(sqrt(pow2(x_1_2 - x_2_2) + pow2(y_1_2 - y_2_2))<(unit.corpus_width_2+unit2.corpus_width_2)*1.4){
            xy = Method.tower_xy_2(x_2,y_2,-unit.corpus_height_3, unit.corpus_width_3,-unit.rotation_corpus);
            float x_2_2_1 = xy[0];
            float y_2_2_1 = xy[1];
            xy = Method.tower_xy_2(x_2,y_2,-unit.corpus_height_3,-unit.corpus_width_3,-unit.rotation_corpus);
            float x_2_2_2 = xy[0];
            float y_2_2_2 = xy[1];
            xy = Method.tower_xy_2(x,y,-unit2.corpus_height_3,unit2.corpus_width_3,-unit2.rotation_corpus);
            float x_1_2_1 = xy[0];
            float y_1_2_1 = xy[1];
            xy = Method.tower_xy_2(x,y,-unit2.corpus_height_3,-unit2.corpus_width_3,-unit2.rotation_corpus);
            float x_1_2_2 = xy[0];
            float y_1_2_2 = xy[1];
            if(sqrt(pow2(x_2_2_1 - x_1_2) + pow2(y_2_2_1 - y_1_2))<(unit.corpus_width_2+unit2.corpus_width_2)/1.5) {
                inertion = (abs(unit2.speed) + 1) * v;
                TowerRotate(unit,inertion);
                //TowerRotate(unit2,-inertion);
            }
            if(sqrt(pow2(x_2_2_2 - x_1_2) + pow2(y_2_2_2 - y_1_2))<(unit.corpus_width_2+unit2.corpus_width_2)/1.5) {
                inertion = (abs(unit2.speed) + 1) * v;
                TowerRotate(unit,-inertion);
                //TowerRotate(unit2,inertion);
            }

            if(sqrt(pow2(x_1_2_1 - x_2_2) + pow2(y_1_2_1 - y_2_2))<(unit.corpus_width_2+unit2.corpus_width_2)/1.5) {
                inertion = (abs(unit.speed) + 1) * v;
                TowerRotate(unit2,inertion);
                //TowerRotate(unit,-inertion);
            }
            if(sqrt(pow2(x_1_2_2 - x_2_2) + pow2(y_1_2_2 - y_2_2))<(unit.corpus_width_2+unit2.corpus_width_2)/1.5) {
                inertion = (abs(unit.speed) + 1) * v;
                TowerRotate(unit2,-inertion);
                //TowerRotate(unit,inertion);
            }
            return;
        }
        xy = Method.tower_xy(x,y,unit2.corpus_height_2,-unit2.rotation_corpus);
        float x_1_1 = xy[0];
        float y_1_1 = xy[1];
        xy = Method.tower_xy(x_2,y_2, unit.corpus_height_2,-unit.rotation_corpus);
        float x_2_1 = xy[0];
        float y_2_1 = xy[1];
        if(sqrt(pow2(x_1_1 - x_2_1) + pow2(y_1_1 - y_2_1))<(unit.corpus_width_2+unit2.corpus_width_2)*0.8){
            xy = Method.tower_xy_2(x_2,y_2, unit.corpus_height_3, unit.corpus_width_3,-unit.rotation_corpus);
            float x_2_1_1 = xy[0];
            float y_2_1_1 = xy[1];
            xy = Method.tower_xy_2(x_2,y_2, unit.corpus_height_3,-unit.corpus_width_3,-unit.rotation_corpus);
            float x_2_1_2 = xy[0];
            float y_2_1_2 = xy[1];
            xy = Method.tower_xy_2(x,y,unit2.corpus_height_3,unit2.corpus_width_3,-unit2.rotation_corpus);
            float x_1_1_1 = xy[0];
            float y_1_1_1 = xy[1];
            xy = Method.tower_xy_2(x,y,unit2.corpus_height_3,-unit2.corpus_width_3,-unit2.rotation_corpus);
            float x_1_1_2 = xy[0];
            float y_1_1_2 = xy[1];
            if(sqrt(pow2(x_2_1_1 - x_1_1) + pow2(y_2_1_1 - y_1_1))<(unit.corpus_width_2+unit2.corpus_width_2)*0.8) {
                inertion = (abs(unit2.speed) + 1) * v;
                TowerRotate(unit,-inertion);
                //TowerRotate(unit2,inertion);
            }
            if(sqrt(pow2(x_2_1_2 - x_1_1) + pow2(y_2_1_2 - y_1_1))<(unit.corpus_width_2+unit2.corpus_width_2)*0.8) {
                inertion = (abs(unit2.speed) + 1) * v;
                TowerRotate(unit,inertion);
                //TowerRotate(unit2,-inertion);
            }
            if(sqrt(pow2(x_1_1_1 - x_2_1) + pow2(y_1_1_1 - y_2_1))<(unit.corpus_width_2+unit2.corpus_width_2)*0.8) {
                inertion = (abs(unit.speed) + 1) * v;
                TowerRotate(unit2,-inertion);
                //TowerRotate(unit,inertion);
            }
            if(sqrt(pow2(x_1_1_2 - x_2_1) + pow2(y_1_1_2 - y_2_1))<(unit.corpus_width_2+unit2.corpus_width_2)*0.8) {
                inertion = (abs(unit.speed) + 1) * v;
                TowerRotate(unit2,inertion);
                //TowerRotate(unit,-inertion);
            }
            return;
        }
        if(sqrt(pow2(x_1_1 - x_2_2) + pow2(y_1_1 - y_2_2))<(unit.corpus_width_2+unit2.corpus_width_2)*1.2){
            xy = Method.tower_xy_2(x_2,y_2,-unit.corpus_height_3, unit.corpus_width_3,-unit.rotation_corpus);
            float x_2_2_1 = xy[0];
            float y_2_2_1 = xy[1];
            xy = Method.tower_xy_2(x_2,y_2,-unit.corpus_height_3,-unit.corpus_width_3,-unit.rotation_corpus);
            float x_2_2_2 = xy[0];
            float y_2_2_2 = xy[1];
            xy = Method.tower_xy_2(x,y,unit2.corpus_height_3,unit2.corpus_width_3,-unit2.rotation_corpus);
            float x_1_1_1 = xy[0];
            float y_1_1_1 = xy[1];
            xy = Method.tower_xy_2(x,y,unit2.corpus_height_3,-unit2.corpus_width_3,-unit2.rotation_corpus);
            float x_1_1_2 = xy[0];
            float y_1_1_2 = xy[1];
            if(sqrt(pow2(x_2_2_1 - x_1_1) + pow2(y_2_2_1 - y_1_1))<(unit.corpus_width_2+unit2.corpus_width_2)*0.8) {
                inertion = (abs(unit2.speed) + 1) * v;
                TowerRotate(unit,-inertion);
                //TowerRotate(unit2,inertion);
            }
            if(sqrt(pow2(x_2_2_2 - x_1_1) + pow2(y_2_2_2 - y_1_1))<(unit.corpus_width_2+unit2.corpus_width_2)*0.8) {
                inertion = (abs(unit2.speed) + 1) * v;
                TowerRotate(unit,inertion);
                //TowerRotate(unit2,-inertion);
            }
            if(sqrt(pow2(x_1_1_1 - x_2_2) + pow2(y_1_1_1 - y_2_2))<(unit.corpus_width_2+unit2.corpus_width_2)*0.8) {
                inertion = (abs(unit.speed) + 1) * v;
                TowerRotate(unit2,-inertion);
                //TowerRotate(unit,inertion);
            }
            if(sqrt(pow2(x_1_1_2 - x_2_2) + pow2(y_1_1_2 - y_2_2))<(unit.corpus_width_2+unit2.corpus_width_2)*0.8) {
                inertion = (abs(unit.speed) + 1) * v;
                TowerRotate(unit2,inertion);
                //TowerRotate(unit,-inertion);
            }
        }
        if(sqrt(pow2(x_2_1 - x_1_2) + pow2(y_2_1 - y_1_2))<(unit.corpus_width_2+unit2.corpus_width_2)*1.4){
            xy = tower_xy_2(x_2,y_2, unit.corpus_height_3, unit.corpus_width_3,-unit.rotation_corpus);
            float x_2_1_1 = xy[0];
            float y_2_1_1 = xy[1];
            xy = tower_xy_2(x_2,y_2, unit.corpus_height_3,-unit.corpus_width_3,-unit.rotation_corpus);
            float x_2_1_2 = xy[0];
            float y_2_1_2 = xy[1];
            xy = tower_xy_2(x,y,-unit2.corpus_height_3,unit2.corpus_width_3,-unit2.rotation_corpus);
            float x_1_2_1 = xy[0];
            float y_1_2_1 = xy[1];
            xy = tower_xy_2(x,y,-unit2.corpus_height_3,-unit2.corpus_width_3,-unit2.rotation_corpus);
            float x_1_2_2 = xy[0];
            float y_1_2_2 = xy[1];
            if(sqrt(pow2(x_2_1_1 - x_1_2) + pow2(y_2_1_1 - y_1_2))<(unit.corpus_width_2+unit2.corpus_width_2)*0.8) {
                inertion = (abs(unit2.speed) + 1) * v;
                TowerRotate(unit,-inertion);
                //TowerRotate(unit2,inertion);
            }
            if(sqrt(pow2(x_2_1_2 - x_1_2) + pow2(y_2_1_2 - y_1_2))<(unit.corpus_width_2+unit2.corpus_width_2)*0.8) {
                inertion = (abs(unit2.speed) + 1) * v;
                TowerRotate(unit,inertion);
                //TowerRotate(unit2,-inertion);
            }
            if(sqrt(pow2(x_1_2_1 - x_2_1) + pow2(y_1_2_1 - y_2_1))<(unit.corpus_width_2+unit2.corpus_width_2)*0.8) {
                inertion = (abs(unit.speed) + 1) * v;
                TowerRotate(unit2,inertion);
                //TowerRotate(unit,-inertion);
            }
            if(sqrt(pow2(x_1_2_2 - x_2_1) + pow2(y_1_2_2 - y_2_1))<(unit.corpus_width_2+unit2.corpus_width_2)*0.8) {
                inertion = (abs(unit.speed) + 1) * v;
                TowerRotate(unit2,-inertion);
                //TowerRotate(unit,inertion);
            }
            return;
        }
    }
    public static void TowerRotate(Unit unit,float inertion){
        unit.RotationInertion += inertion;
    }
    private static void TowerRotate(Unit unit){
        float inertion = 0;
        for(Unit tower: unit.TowerUnitList){
            tower.rotation_tower += inertion;
        }
        unit.rotation_corpus += inertion;
    }
    public static void MethodCollisionTransport(Unit unit, Unit unit2){
        float mass1 = (float) unit.Mass /unit2.Mass;
        float mass2 = (float) unit2.Mass /unit.Mass;
        if(mass1 > 1f){
            mass1 = 1f;
        } else {
            mass2 = 1f;
        }

        //float v1 = (float) (atan2(unit.tower_y - unit2.tower_y, unit.tower_x - unit2.tower_x))-90;
        float x = (unit.SpeedInertionX*mass1 - unit2.SpeedInertionX*mass2);
        float y = (unit.SpeedInertionY*mass1 - unit2.SpeedInertionY*mass2);
//        float SpeedRotation = (float) atan2(unit.SpeedInertionY-unit2.SpeedInertionY,
//                unit.SpeedInertionX-unit2.SpeedInertionX);

//        float u1 = (float) (1f - abs(abs(cos(SpeedRotation))-abs(sin(unit.rotation_corpus*PR))));
//        float u2 = (float) (1f - abs(abs(cos(SpeedRotation+Math.PI))-abs(sin(unit2.rotation_corpus*PR))));
        float[]X =  SpeedXYCorrect(unit.SpeedInertionX,unit2.SpeedInertionX,
                -(x * mass2),x * mass1);
        float[]Y = SpeedXYCorrect(unit.SpeedInertionY,unit2.SpeedInertionY,
                -(y * mass2),y * mass1);
        unit.SpeedInertionX = (X[0]+unit.SpeedInertionX*-0.2f)*0.8f;
        unit.SpeedInertionY = (Y[0]+unit.SpeedInertionY*-0.2f)*0.8f;
        unit2.SpeedInertionX = (X[1]+unit2.SpeedInertionX*-0.2f)*0.8f;
        unit2.SpeedInertionY = (Y[1]+unit2.SpeedInertionY*-0.2f)*0.8f;;
//        unit2.SpeedInertionX += x * mass1;
//        unit2.SpeedInertionY += y * mass1;
//
//
//        unit.SpeedInertionX -= x * mass2;
//        unit.SpeedInertionY -= y * mass2;

//        unit2.SpeedInertionX *= 0.9f;
//        unit2.SpeedInertionY *= 0.9f;
//        unit.SpeedInertionX *= 0.9f;
//        unit.SpeedInertionY *= 0.9f;

        //unit2.speed *= 0.95f;
        //unit.speed *= 0.95f;
        //float rotation = (float) atan2(unit.tower_x-unit2.tower_x,unit.tower_y-unit2.tower_y);
        //float v1 = (float) (atan2(unit.tower_y - unit2.tower_y, unit.tower_x - unit2.tower_x) * RP)-90;

        //unit.speed *= 0.9f;
        //unit2.speed *= 0.9f;
//        float x1 = x*mass1;
//        float y1 = y*mass1;
//
//        float x2 =  -x*mass2;
//        float y2 =  -y*mass2;
//
//        unit2.SpeedInertionX += x1;
//        unit2.SpeedInertionY += y1;
//        unit.SpeedInertionX +=  x2;
//        unit.SpeedInertionY +=  y2;


//        unit2.x += (float) (2*sin(rotation));
//        unit2.y += (float) (2*cos(rotation));
//        unit.x +=  (float) (2*sin(rotation));
//        unit.y +=  (float) (2*cos(rotation));

        //float v1 = (float) (atan2(unit.TargetConstY - unit2.TargetConstY, unit.TargetConstX - unit2.TargetConstX) * RP)-90;
//        float v2 = (float) (atan2(unit2.tower_y - unit.tower_y, unit2.tower_x - unit.tower_x) * RP)-90;
//        float v2 = v1+180;
//        unit.x -= (float) (6*sin(v1));
//        unit.y -= (float) (6*cos(v1));
//
//        unit2.x -= (float) (6*sin(v2));
//        unit2.y -= (float) (6*cos(v2));

        if(unit2.x< unit.x) {
            unit2.x -= 2f;
            unit.x += 2f;
        }
        else if(unit2.x> unit.x) {
            unit2.x += 2f;
            unit.x -= 2f;
        }
        if(unit2.y< unit.y) {
            unit2.y -= 2f;
            unit.y += 2f;
        }
        else if(unit2.y> unit.y) {
            unit2.y += 2f;
            unit.y -= 2f;
        }
    }
    private static float SpeedBuffer1,SpeedBuffer2,SpeedBig;
    private static boolean SpeedNumber;
    private static float[] SpeedXYCorrect(float Speed1,float Speed2
            ,float SpeedAcceleration1,float SpeedAcceleration2){
        if((Speed1<0&&Speed2<0)){
            if(Speed1<Speed2){
                SpeedBig = Speed1;
                SpeedBuffer1 = Speed1 + abs(SpeedAcceleration1);
                SpeedBuffer2 = Speed2 - abs(SpeedAcceleration2);
                if(SpeedBuffer2<SpeedBig){
                    SpeedBuffer2 = SpeedBig;
                }
            }
            else {
                SpeedBig = Speed2;
                SpeedBuffer1 = Speed1 - abs(SpeedAcceleration1);
                SpeedBuffer2 = Speed2 + abs(SpeedAcceleration2);
                if(SpeedBuffer1<SpeedBig){
                    SpeedBuffer1 = SpeedBig;
                }
            }


        }
        else if((Speed1>0&&Speed2>0)){
            if(Speed1>Speed2){
                SpeedBig = Speed1;
                SpeedBuffer1 = Speed1 - abs(SpeedAcceleration1);
                SpeedBuffer2 = Speed2 + abs(SpeedAcceleration2);
                if(SpeedBuffer2>SpeedBig){
                    SpeedBuffer2 = SpeedBig;
                }
            }
            else {
                SpeedBig = Speed2;
                SpeedBuffer1 = Speed1 + abs(SpeedAcceleration1);
                SpeedBuffer2 = Speed2 - abs(SpeedAcceleration2);
                if(SpeedBuffer1>SpeedBig){
                    SpeedBuffer1 = SpeedBig;
                }
            }

        }
        else {
            Speed1+=SpeedAcceleration1;
            Speed2+=SpeedAcceleration2;
            return new float[]{Speed1,Speed2};
        }

        return new float[]{SpeedBuffer1,SpeedBuffer2};
    }
    public static void MethodCollisionSoldatSoldat(Unit unit, Unit unit2){
        if(unit.x>unit2.x){
            unit2.x -= 2;
            unit.x += 2;
        }
        else if(unit.x<unit2.x){
            unit2.x += 2;
            unit.x -= 2;
        }
        if(unit.y>unit2.y){
            unit2.y -= 2;
            unit.y += 2;
        }
        else if(unit.y<unit2.y){
            unit2.y += 2;
            unit.y -= 2;
        }
    }
    public static void MethodCollisionTransportSoldatAlly(Unit unit, Unit unit2){

        float speedX =abs(unit.SpeedInertionX)*2;
        float speedY =abs(unit.SpeedInertionY)*2;
        //unit2.y+=unit.SpeedInertionY;
        unit.SpeedInertionX *=0.97f;
        unit.SpeedInertionY *=0.97f;
        unit2.speed *= 0;
        if(unit.tower_x>unit2.tower_x){
            unit2.x -= speedX;
            unit.x += 0.2f;
        }
        else if(unit.tower_x<unit2.tower_x){
            unit2.x += speedX;
            unit.x -= 0.2f;
        }
        if(unit.tower_y>unit2.tower_y){
            unit2.y -= speedY;
            unit.y += 0.2f;
        }
        else if(unit.tower_y<unit2.tower_y){
            unit2.y += speedY;
            unit.y -= 0.2f;
        }
    }
}
