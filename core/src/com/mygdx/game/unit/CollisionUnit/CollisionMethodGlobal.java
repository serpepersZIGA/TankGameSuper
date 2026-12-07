package com.mygdx.game.unit.CollisionUnit;

import com.mygdx.game.Network.SoundPacket;
import com.mygdx.game.main.Main;
import com.mygdx.game.Sound.SoundPlay;
import com.mygdx.game.method.Method;
import com.mygdx.game.unit.ClassUnit;
import com.mygdx.game.unit.Controller.RegisterController;
import com.mygdx.game.unit.Unit;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;

import static com.mygdx.game.Sound.SoundRegister.SoundPack;
import static com.mygdx.game.main.Main.RegisterControl;
import static com.mygdx.game.method.Option.SoundConst;
import static com.mygdx.game.method.pow2.pow2;
import static com.mygdx.game.unit.CollisionUnit.CollisionFunctional.TowerRotate;
import static com.mygdx.game.unit.CollisionUnit.CollisionFunctional.v;
import static java.lang.StrictMath.*;

public class CollisionMethodGlobal {
    public static ArrayList<Unit>UnitsBuffer,DebrisBuffer;
    public CollisionMethodGlobal(){
        UnitsBuffer = new ArrayList<>();
        DebrisBuffer = new ArrayList<>();
    }
    public void CollisionIterationGlobal(){
        for(int i = 0;i<Main.UnitList.size();i++){
            Unit unit = Main.UnitList.get(i);
            for (Unit unit2 : UnitsBuffer){
                CollisionMethod(unit2,unit);
            }
            UnitsBuffer.add(unit);

        }
        UnitsBuffer.clear();

    }
    public void DebrisCollisionIterationGlobal(){
        for(int i = 0;i<Main.DebrisList.size();i++){
            Unit unit = Main.DebrisList.get(i);
            for (Unit unit2 : DebrisBuffer){
                CollisionMethod(unit,unit2);
            }
            DebrisBuffer.add(unit);

        }
        DebrisBuffer.clear();

    }
    public void CollisionMethod(Unit unit1,Unit unit2){

        if(unit1.height == unit2.height) {
            if (abs(unit1.XMap-unit2.XMap)<3 & abs(unit1.YMap-unit2.YMap)<3) {
                if (Method.rect_collision(unit1.area,unit2.area)) {
                    SoundPlay.soundPlay(unit1.x_rend, unit1.y_rend, (int) unit1.x, (int) unit1.y, 7, Main.ContentSound.hit);
                    if (unit1.classUnit != ClassUnit.Soldat & unit2.classUnit != ClassUnit.Soldat) {
                        if(unit1.team == unit2.team) {
                            if(unit1.control == RegisterControl.controllerBotSupport){
                                if (!unit1.bypassConf) {
                                    unit1.bypassConf = true;
                                    unit1.timeBypass = 1.5f;
                                }

                            }
                            else if((unit2.control == RegisterControl.controllerBotSupport)){
                                if (!unit2.bypassConf) {
                                    unit2.bypassConf = true;
                                    unit2.timeBypass = 1.5f;
                                }
                            }
                            else if ((unit1.control == RegisterControl.controllerBot)) {
                                if (!unit1.bypassConf) {
                                    unit1.bypassConf = true;
                                    unit1.timeBypass = 1.5f;
                                }

                            } else if ((unit2.control == RegisterControl.controllerBot)) {
                                if (!unit2.bypassConf) {
                                    unit2.bypassConf = true;
                                    unit2.timeBypass = 1.5f;
                                }
                            }
                        }
                        CollisionFunctional.PhysicCollision(unit1, unit2);
                        CollisionFunctional.PhysicCollision(unit2, unit1);
                        //CollisionFunctional.physicCollision(unit1, unit2);
                        CollisionFunctional.MethodCollisionTransport(unit1, unit2);

                    } else if (unit1.classUnit == ClassUnit.Soldat & unit2.classUnit == ClassUnit.Soldat) {
                        CollisionFunctional.MethodCollisionSoldatSoldat(unit1, unit2);
                    } else if (unit1.classUnit == ClassUnit.Soldat) {

                        if (unit1.team == unit2.team) {
                            CollisionFunctional.MethodCollisionTransportSoldatAlly(unit2, unit1);
                        } else {
                            unit1.hp = -1;
                            CollisionFunctional.MethodCollisionTransportSoldatAlly(unit2, unit1);
                        }


                    } else {
                        if (unit1.team == unit2.team) {
                            CollisionFunctional.MethodCollisionTransportSoldatAlly(unit1, unit2);
                        } else {
                            unit2.hp = -1;
                            //unit1.SpeedInertionX *=0.95f;
                            //unit1.SpeedInertionY *=0.95f;
                            CollisionFunctional.MethodCollisionTransportSoldatAlly(unit1, unit2);
                        }
                    }
                    //unit1.area.reset();
                }
            }
        }

    }

    private boolean CollisionRectCircle(Unit unit1,Unit unit2){
        Rectangle2D rect1 = new Rectangle2D.Double(unit1.x,unit1.y,unit1.corpus_width,unit1.corpus_height);
        AffineTransform transform1 = new AffineTransform();
        transform1.rotate(Math.toRadians(-unit1.rotation_corpus), rect1.getCenterX(), rect1.getCenterY());
        Area area1 = new Area(rect1);
        area1.transform(transform1);

        Ellipse2D circle = new Ellipse2D.Double(unit2.x,unit2.y,unit2.corpus_width,unit2.corpus_width);

        return area1.intersects(circle.getBounds2D());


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
    private boolean CollisionCircleCircle(Unit unit1,Unit unit2){
        return sqrt(pow(unit1.x -unit2.x,2)+pow(unit1.y -unit2.y,2))<unit1.corpus_width+unit2.corpus_width;

    }
}
