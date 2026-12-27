package com.mygdx.game.main;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.mygdx.game.Inventory.Inventory;
import com.mygdx.game.Inventory.InventoryInterface;
import com.mygdx.game.Network.TransportPacket;
import com.mygdx.game.Shader.FlameShader;
import com.mygdx.game.Shader.LiquidShader;
import com.mygdx.game.bull.Bullet;
import com.mygdx.game.method.Keyboard;
import com.mygdx.game.particle.Particle;
import com.mygdx.game.unit.SpawnPlayer.SpawnPlayerPack;
import com.mygdx.game.unit.Unit;

import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;

import static com.mygdx.game.Inventory.ItemObject.ItemList;
import static com.mygdx.game.Sound.SoundPlay.soundPlayClient;
import static com.mygdx.game.Weather.WeatherMainSystem.RippleIteration;
import static com.mygdx.game.Weather.WeatherMainSystem.WeatherIteration;
import static com.mygdx.game.bull.Bullet.BulletCollisionSync;
import static com.mygdx.game.main.Main.*;
import static com.mygdx.game.main.ClientMain.Client;
import static com.mygdx.game.method.pow2.pow2;


public class ActionGameClient extends ActionGame {
    private Thread BulletThread;
    private Thread UnitThread;


    public static void ActionGameClientIteration(){
        SpawnPlayerPack pack = new SpawnPlayerPack();
        //inventoryMain = new InventoryInterface(new Inventory(new Item[4][4]),200,200,500,400);
        pack.ID = SpawnIDPlayer;
        pack.Team = Unit.TeamPlayer;
        Client.sendTCP(pack);
    }
    int i;
    private static int timer = 0;
    @Override final
    public void action() {
        try {
            frameStart.await(); // запустить три обновления
            frameDone.await();  // дождаться их завершения

            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
            RC.method();
            //if(RC.UnitCamera==null){
            if(Keyboard.PressW){
                RC.y += 10;
            }
            if(Keyboard.PressS){
                RC.y -= 10;
            }
            if(Keyboard.PressA){
                RC.x -= 10;
            }
            if(Keyboard.PressD){
                RC.x += 10;}
            if(Keyboard.ClickEsc){
                ActionGameMain = ActionMenuClient;
                ConfigMenu = 4;
            }
    //        try {
    //                if(timer <= 0) {
    //
    //                    if (Keyboard.LeftMouse) {
    //                        FlameSpawnList.add(new FlameSpawn(Keyboard.MouseX / Zoom + RC.x2,Keyboard.MouseY / Zoom + RC.y2));
    //                        timer = 60;
    //
    //
    //                    }
    //                    if (Keyboard.RightMouse) {
    //                        //main.Main.bang_obj.add(new particle.bang(mouse_x,mouse_y,new Color(236,124,38),12));
    //                        LiquidList.add(new Acid(Keyboard.MouseX / Zoom + RC.x2,Keyboard.MouseY / Zoom + RC.y2));
    //                        //main.Main.liquid_obj.add(new particle.acid(mouse_x/1.23,mouse_y/1.23));
    //                        //main.Main.liquid_obj.add(new particle.acid(mouse_x/1.23,mouse_y/1.23));
    //                        //main.Main.liquid_obj.add(new particle.acid(mouse_x/1.23,mouse_y/1.23));
    //
    //                    }
    //                }
    //                else{timer-= 1;}
    //            }
    //            catch(Exception ignored){

                //}

            //}



            Batch.begin();
            //Render.polyBatch.begin();
            RC.render_block();
            RippleIteration(Batch);

            if(flame_spawn_time > 0){flame_spawn_time-=1;}
            LiquidShader.AcidShaderIteration();

            //LiquidShader.BloodShaderIteration();

    //        for (i = 0; i< FlameStaticList.size(); i++){
    //            FlameStaticList.get(i).all_action();}
    //        for (i = 0; i< FlameList.size(); i++){
    //            FlameList.get(i).all_action();}
    //        for (i = 0; i< FlameParticleList.size(); i++){
    //            FlameParticleList.get(i).all_action();}

            //Render.polyBatch.flush();

            FlameShader.FlameShaderIteration();
            Batch.setShader(LightSystem.shader);
            //Batch.flush();
            for(int i = 0;i<ItemList.size();i++){
                ItemList.get(i).IterationItemClient();
            }
           // Render.polyBatch.flush();

            for (Integer ind : Bullet.BulletListInd) {
                Bullet bullet = BulletList.get(ind);
                if(bullet.height == 1) {
                    bullet.update();
                }

            }
            for(i = 0;i< UnitList.size();i++) {
                Unit unit = UnitList.get(i);
                if(unit.height == 1) {
                    unit.UpdateUnit();
                    unit.update();
                    for (Unit tower : unit.TowerUnitList){
                        tower.updateTower();
                    }
                }
            }
            for(i = 0;i< DebrisList.size();i++) {
                Unit unit = DebrisList.get(i);
                unit.UpdateUnit();

            }

            soundPlayClient();



            RC.BuildingUpdate();

            for (Integer ind : Bullet.BulletListInd) {
                Bullet bullet = BulletList.get(ind);
                if(bullet.height == 2) {
                    bullet.update();
                }

            }
            for(i = 0;i< UnitList.size();i++) {
                Unit unit = UnitList.get(i);
                if(unit.height == 2) {
                    unit.UpdateUnit();
                    unit.update();
                    for (Unit tower : unit.TowerUnitList){
                        tower.updateTower();
                    }
                }
            }
            shopMain.InventoryIterationClient();
            equipmentMain.InventoryIterationClient();
            inventoryMain.InventoryIterationClient();


            if(InventoryInterface.SlotBuffer != null){
                InventoryInterface.SlotBuffer.SlotXY();
                InventoryInterface.SlotBuffer.SlotRender();
                InventoryInterface.SlotBuffer.SlotPasteClient();
            }
            if(InventoryInterface.WindowName.conf){
                InventoryInterface.WindowName.RenderWindow();
            }

            for (i= 0; i< BangList.size(); i++){
                BangList.get(i).all_action();
            }
            if(flame_spawn_time < 0){flame_spawn_time=flame_spawn_time_max;}
            //Render.polyBatch.end();
            Batch.end();
            WeatherIteration(Batch);
        //PackUpdateUnit();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        } catch (BrokenBarrierException e) {
            return;
        }
        client_main();
        LightSystem.begin(Batch);
    }
    protected static boolean ConfBulletAdd;
    protected static void client_main(){
        for (Particle particle : Particle.ClearLiquidList){
            LiquidList.remove(particle);
        }
        Particle.ClearLiquidList.clear();
        for (Integer ind : Bullet.BulletListInd) {
            Bullet bullet = BulletList.get(ind);
            bullet.BuildBulletCollision();
        }
        for(Bullet bullet : Bullet.BulletListClear){
            bullet.clearClient();
            //Bullet.BulletListClear.remove(bullet);
        }
        Bullet.BulletListClear.clear();


        R_LOCK.lock();
        try {

            for (int i2 = 0;i2<BulletAddList.size();i2++){
                Bullet bullet = BulletAddList.get(i2);

                if(bullet != null) {
                    ConfBulletAdd = false;
                    for (int i = 0; i < BulletList.size(); i++) {
                        //Bullet bull = BulletList.get(i);
                        if (BulletList.get(i) == null) {
                            bullet.ind = i;
                            Bullet.BulletListInd.add(bullet.ind);
                            BulletList.set(i, bullet);
                            ConfBulletAdd = true;
                            break;
                        }
                    }
                    if (!ConfBulletAdd) {
                        bullet.ind = BulletList.size();
                        Bullet.BulletListInd.add(bullet.ind);
                        BulletList.add(bullet);
                    }
                }
            }
            BulletAddList.clear();
            if(Main.ClientClearUnitConf) {
                Main_client.UnitCreate(ClientAddUnitList);
//                System.out.println(ClientAddUnitList.size()+" rgfr");

                boolean conf = false;
                for (int i = 0; i < ClientAddUnitList.size(); i++) {
                    TransportPacket packet = ClientAddUnitList.get(i);
                    UnitList.get(i).inventory = new Inventory(InventoryClientAdd.get(i));
                    UnitList.get(i).equipment = new Inventory(EquipmentClientAdd.get(i));
                    if (IDClient == packet.IDClient) {
                        conf = true;
                        RC.MainUnit = UnitList.get(i);
                        inventoryMain.inventory = RC.MainUnit.inventory;
                        equipmentMain.inventory = RC.MainUnit.equipment;
                        inventoryMain.inventory.inventoryStr = InventoryClientAdd.get(i);
                        equipmentMain.inventory.inventoryStr = EquipmentClientAdd.get(i);
                        inventoryMain.SlotGenerationClient();
                        equipmentMain.SlotGenerationClient();
                    }

                }
                if (!conf) {
                    RC.MainUnit = null;
                    inventoryMain.inventory = null;
                    equipmentMain.inventory = null;
                    InventoryInterface.SlotBuffer = null;
                }
                BulletCollisionSync();
                Main.ClientClearUnitConf = false;
                ClientAddUnitList.clear();

            }
        }
        finally {
            R_LOCK.unlock();
        }
    }
    public static CyclicBarrier frameStart;
    public static CyclicBarrier frameDone ;
    public volatile boolean running = true;
    public void startWorkers() {
        running = true;
        frameStart = new CyclicBarrier(3);
        frameDone  = new CyclicBarrier(3);
        BulletThread = new Thread(() -> worker(new IterationBullet()), "bullets");
        UnitThread = new Thread(() -> worker(new IterationUnit()), "units");
        BulletThread.start();
        UnitThread.start();
        //new Thread(() -> worker(new IterationDebris()), "debris").start();
    }
    public void stopWorkers() {
        running = false;

        if (BulletThread != null)BulletThread.interrupt();
        if (UnitThread != null)UnitThread.interrupt();

        try {
            if (BulletThread != null)BulletThread.join();
            if (UnitThread != null)UnitThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        frameStart.reset();
        frameDone.reset();
    }

    private void worker(Runnable update) {
        while (running) {
            try {
                frameStart.await(); // ждать начала кадра
                if (!running) return;

                update.run();       // один проход обновления
                frameDone.await();  // сообщить, что обновление завершено
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (BrokenBarrierException e) {
                return;
            }
        }
    }
//    protected static class IterationDebris implements Runnable{
//        public void run() {
//            for (int i = 0;i< DebrisList.size();i++){
//                Unit debris = DebrisList.get(i);
//                if(debris != null) {
//                    debris.XYMapCordDebrisClient();
//                    debris.all_action_client();
//
//                }
//            }
//            // результат
//        }
//    }
    protected static class IterationBullet implements Runnable{
        public void run(){
            for (Integer ind : Bullet.BulletListInd) {
                Bullet bullet = BulletList.get(ind);
                bullet.all_action_client();
            }
//            for (int i = 0; i< BulletList.size(); i++){
//                Bullet bullet = BulletList.get(i);
//                if(bullet != null) {
//                    bullet.all_action_client();
//
//                }
//            }
        }
    }
    protected static class IterationUnit implements Runnable{
        public void run(){
            //System.out.println(UnitList.get(0).press_a+" "+UnitList.get(0).press_d);
            for(int i = 0;i< UnitList.size();i++) {

                Unit unit = UnitList.get(i);
                if(unit != null) {
                    unit.XYMapCordClient();
                    if (unit.host || unit.nConnect != IDClient) {
                        unit.all_action_client_2();}
                    else {
                        unit.all_action_client_1();
                    }
                }
            }
            for (int i = 0;i< DebrisList.size();i++){
                Unit debris = DebrisList.get(i);
                if(debris != null) {
                    debris.XYMapCordDebrisClient();
                    debris.all_action_client();

                }
            }

        }
    }
}
