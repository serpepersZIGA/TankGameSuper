package com.mygdx.game.main;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.mygdx.game.Inventory.Inventory;
import com.mygdx.game.Inventory.InventoryInterface;
import com.mygdx.game.Network.DebrisPacket;
import com.mygdx.game.Network.TransportPacket;
import com.mygdx.game.Shader.FlameShader;
import com.mygdx.game.Shader.LiquidShader;
import com.mygdx.game.bull.Bullet;
import com.mygdx.game.method.Keyboard;
import com.mygdx.game.particle.Particle;
import com.mygdx.game.unit.SpawnPlayer.SpawnPlayerPack;
import com.mygdx.game.unit.Unit;

import java.util.ArrayList;
import java.util.Objects;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static com.mygdx.game.Inventory.ItemObject.ItemList;
import static com.mygdx.game.Sound.SoundPlay.soundPlayClient;
import static com.mygdx.game.Weather.WeatherMainSystem.RippleIteration;
import static com.mygdx.game.Weather.WeatherMainSystem.WeatherIteration;
import static com.mygdx.game.bull.Bullet.BulletCollisionSync;
import static com.mygdx.game.main.Main.*;
import static com.mygdx.game.main.ClientMain.Client;
import static com.mygdx.game.method.pow2.pow2;
import static com.mygdx.game.unit.TransportRegister.PacketDebris;
import static com.mygdx.game.unit.TransportRegister.PacketUnit;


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
            // запустить три обновления

            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
            RC.method();
            //if(RC.UnitCamera==null){
            if (RC.MainUnit == null) {
                if (Keyboard.PressW) RC.y += 10;
                if (Keyboard.PressS) RC.y -= 10;
                if (Keyboard.PressA) RC.x -= 10;
                if (Keyboard.PressD) RC.x += 10;
            }
            else {
                RC.x = RC.MainUnit.tower_x;
                RC.y = RC.MainUnit.tower_y;
            }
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
            frameStart.await(FRAME_TIMEOUT_MS, TimeUnit.MILLISECONDS);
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
            frameDone.await(FRAME_TIMEOUT_MS, TimeUnit.MILLISECONDS);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            onFrameFailure("interrupted");
            return;
        } catch (TimeoutException e) {
            onFrameFailure("main await timeout");
            return;
        } catch (BrokenBarrierException e) {
            onFrameFailure("barrier broken");
            return;
        }
        try {
            client_main();
        } catch (Throwable t) {
            System.err.println("ActionGameClient: client_main crashed");
            t.printStackTrace();
            onFrameFailure("client_main crashed");
            return;
        }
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
            boolean rebuild = DebrisList.size() != PacketDebris.size();
            if (!rebuild) {
                for (int k = 0; k < DebrisList.size(); k++) {
                    if (!Objects.equals(PacketDebris.get(k).UnitID, DebrisList.get(k).ID)) {
                        rebuild = true;
                        break;
                    }
                }
            }
            if (rebuild) {
                DebrisList.clear();
                for (DebrisPacket debris : PacketDebris) {
                    Main_client.debris_create(debris);
                    Main_client.debris_data_add(debris);
                }
                KeyboardObj.ZoomConstTransport();
                PacketServer.debrisConf = false;
            } else {
                for (int k = 0; k < DebrisList.size(); k++) {
                    Main_client.debris_data(DebrisList.get(k), PacketDebris.get(k));
                }
            }
//            if(UnitList.size()==PacketUnit.size()) {
            uPackets = PacketUnit;
            int n = Math.min(UnitList.size(), uPackets.size());
            for (int i = 0; i < n; i++) {
                Unit unit = UnitList.get(i);
                TransportPacket packet = uPackets.get(i);

                if (Objects.equals(packet.ID, unit.ID)) {
                    ClientMain.player_data(unit,packet);
                }
            }
//            }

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
                    ClientMain.player_data(UnitList.get(i),packet);
                    if (IDClient == packet.IDClient) {
                        conf = true;
                        //ClientMain.player_data(UnitList.get(i),packet);
                       // System.out.println(packet.x+" "+packet.y+" "+packet.ID);
                        RC.MainUnit = UnitList.get(i);
                        inventoryMain.inventory = RC.MainUnit.inventory;
                        equipmentMain.inventory = RC.MainUnit.equipment;
                        inventoryMain.inventory.inventoryStr = InventoryClientAdd.get(i);
                        equipmentMain.inventory.inventoryStr = EquipmentClientAdd.get(i);
                        inventoryMain.SlotGenerationClient();
                        equipmentMain.SlotGenerationClient();
                        RC.MainUnit.tower_x = packet.x+RC.MainUnit.corpus_width_2;
                        RC.MainUnit.tower_y = packet.y+RC.MainUnit.corpus_height_2;
                        //RC.x = packet.x;
                        //RC.y = packet.y;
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
    public static volatile CyclicBarrier frameStart;
    public static volatile CyclicBarrier frameDone;
    public volatile boolean running = true;
    private static ArrayList<TransportPacket>uPackets;
    public void startWorkers() {
        running = true;
        frameStart = new CyclicBarrier(3);
        frameDone  = new CyclicBarrier(3);

        BulletThread = new Thread(() -> worker(new IterationBullet()), "bullets");
        UnitThread   = new Thread(() -> worker(new IterationUnit()),   "units");
        BulletThread.setDaemon(true);   // ← JVM не зависнет, если stopWorkers не позвали
        UnitThread.setDaemon(true);
        BulletThread.start();
        UnitThread.start();
    }
    public void onFrameFailure(String reason) {
        System.err.println("ActionGameHost: " + reason);
        running = false;
        stopWorkers();
        ActionGameMain = ActionMenuClient;    // для клиента: ActionMenuClient
        ConfigMenu = 4;
    }
    public void stopWorkers() {
        running = false;

        if (BulletThread != null) BulletThread.interrupt();
        if (UnitThread != null)  UnitThread.interrupt();

        try {
            if (BulletThread != null) BulletThread.join(1000);
            if (UnitThread != null)  UnitThread.join(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // пересоздаём — reset() мог кинуть BrokenBarrierException в поток,
        // который ещё не успел выйти из await (если join не дождался).
        frameStart = new CyclicBarrier(3);
        frameDone  = new CyclicBarrier(3);
    }

    private void worker(Runnable update) {
        while (running) {
            try {
                frameStart.await(FRAME_TIMEOUT_MS, TimeUnit.MILLISECONDS);
                if (!running) return;

                update.run();

                frameDone.await(FRAME_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (BrokenBarrierException e) {
                return;
            } catch (TimeoutException e) {
                System.err.println(Thread.currentThread().getName() + ": await timeout");
                breakBarrier();
                return;
            } catch (Throwable t) {
                System.err.println(Thread.currentThread().getName() + ": worker crashed");
                t.printStackTrace();
                breakBarrier();
                return;
            }
        }
    }

    private void breakBarrier() {
        running = false;
        // reset() бросает BrokenBarrierException во все потоки, ждущие на этом барьере —
        // это будит main и второго воркера. После reset() барьер снова работоспособен,
        // но мы уже выходим из игры — это не страшно.
        try { frameStart.reset(); } catch (Throwable ignored) {}
        try { frameDone.reset(); }  catch (Throwable ignored) {}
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
