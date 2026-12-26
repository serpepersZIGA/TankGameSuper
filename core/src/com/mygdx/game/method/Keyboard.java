package com.mygdx.game.method;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.mygdx.game.Inventory.ItemObject;
import com.mygdx.game.Network.ConnectPlayer;
import com.mygdx.game.Shader.LightingMainSystem;
import com.mygdx.game.Weather.Ripple;
import com.mygdx.game.block.Block;
import com.mygdx.game.build.Building;
import com.mygdx.game.bull.Bullet;
import com.mygdx.game.main.ClientMain;
import com.mygdx.game.main.Main;
import com.mygdx.game.MenuInterface.button.Button;
import com.mygdx.game.object_map.MapObject;
import com.mygdx.game.particle.Particle;
import com.mygdx.game.unit.Unit;

import java.util.ArrayList;

import static com.mygdx.game.main.ActionGame.ActionGameCl;
import static com.mygdx.game.main.Main.*;

public class Keyboard extends InputAdapter{
    public static boolean PressW,PressA,PressS,PressD,PressE,PressUP,PressDown,PressF,PressEsc,ClickEsc,PressB,PressZ;
    public static boolean LeftMouse, RightMouse,LeftMouseClick, RightMouseClick,MiddleMouse;
    public static int MouseX,MouseY;
    public static float ZoomMax;
    public static float ZoomMin;
    public static float ZoomSpawnRippleWidth,ZoomSpawnRippleHeight;
    public static void ZoomMaxMin(){
        ZoomMax = 2;
        ZoomMin = (float) (0.4);
    }

    @Override
    public boolean keyDown(int keycode) {

        switch (keycode) {
            case Input.Keys.W: {
                PressW = true;
                break;
            }
            case Input.Keys.S: {
                PressS = true;
                break;
            }
            case Input.Keys.A: {
                PressA = true;
                break;
            }
            case Input.Keys.D: {
                PressD = true;
                break;
            }
            case Input.Keys.F: {
                PressF = true;
                break;
            }
            case Input.Keys.E: {
                PressE = true;
                break;
            }
            case Input.Keys.B: {
                PressB = true;
                break;
            }
            case Input.Keys.Z: {
                PressZ = true;
                break;
            }
            case Input.Keys.UP: {
                Button.YList += 4;
                PressUP = true;
                break;
            }
            case Input.Keys.DOWN: {
                Button.YList -= 4;
                PressDown = true;
                break;
            }
            case Input.Keys.ESCAPE: {
                PressEsc = true;
                ClickEsc = true;
                break;
            }
        }
        return true;
    }

    @Override
    public boolean keyUp(int keycode) {
        switch (keycode) {
            case Input.Keys.W:{
                PressW = false;
                break;
            } case Input.Keys.S: {
                PressS = false;
                break;
            } case Input.Keys.A: {
                PressA = false;
                break;
            } case Input.Keys.D: {
                PressD = false;
                break;
            } case Input.Keys.F: {
                PressF = false;
                break;
            } case Input.Keys.E:{
                PressE = false;
                inventoryMain.InventoryConf = !inventoryMain.InventoryConf;
                break;
            }
            case Input.Keys.B: {
                PressB = false;
                shopMain.InventoryConf = !shopMain.InventoryConf;
                break;
            }
            case Input.Keys.Z: {
                PressZ = false;
                equipmentMain.InventoryConf = !equipmentMain.InventoryConf;
                break;
            }
            case Input.Keys.UP: {
                PressUP = false;
                break;
            } case Input.Keys.DOWN:{
                PressDown = false;
                break;
            } case Input.Keys.ESCAPE: {
                PressEsc = false;
                break;
            }
        }
        return true;
    }

    @Override
    public boolean keyTyped(char character) {
        return false;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        switch (button){
            case Input.Buttons.LEFT:{
                LeftMouse = true;
                break;
            }
            case Input.Buttons.MIDDLE:
            {
                if(inventoryMain.InventoryConf) {
                    inventoryMain.CollisionMouseItem();
                }
                if(shopMain.InventoryConf) {
                    shopMain.CollisionMouseItem();
                }
                if(equipmentMain.InventoryConf){
                    equipmentMain.CollisionMouseItem();
                }
                MiddleMouse = true;
                break;
            }
            case Input.Buttons.RIGHT:{
                if(inventoryMain.InventoryConf & inventoryMain.CollisionMouseInvert()){
                    inventoryMain.InventoryConfMoving = true;
                }
                else if(equipmentMain.InventoryConf & equipmentMain.CollisionMouseInvert()){
                    equipmentMain.InventoryConfMoving = true;
                }
                else if(shopMain.InventoryConf & shopMain.CollisionMouseInvert()){
                    shopMain.InventoryConfMoving = true;
                }
                RightMouse = true;
                break;
            }
        }
        return false;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        switch (button){
            case Input.Buttons.LEFT:{
                //RespawnPoint
                LeftMouse = false;
                LeftMouseClick = true;

                RC.BlockClickLX = (int) ((Keyboard.MouseX / Zoom + RC.x2)*WidthBlockDivided);
                RC.BlockClickLY = (int) ((Keyboard.MouseY / Zoom + RC.y2)*WidthBlockDivided);
                if(RC.BlockClickLX<0){
                    RC.BlockClickLX=0;
                }
                else if(RC.BlockClickLX> xMap2){
                    RC.BlockClickLX = xMap2;
                }
                if(RC.BlockClickLY<0){
                    RC.BlockClickLY=0;
                }
                else if(RC.BlockClickLY> yMap2){
                    RC.BlockClickLY = yMap2;
                }

                if(RC.MainUnit == null && ActionGameTotal == ActionGameMain){
                    Block block = BlockList2D.get(RC.BlockClickLY).get(RC.BlockClickLX);
                    if(block != null && block.objMap.team == Unit.TeamPlayer){
                        for(int[] i : MapObject.RespawnPointList){
                            if(RC.BlockClickLX == i[1] && RC.BlockClickLY == i[0]){
                                RespawnPoint = i;
                            }
                        }
                    }
                }
                break;
            }
            case Input.Buttons.MIDDLE:
            {
                MiddleMouse = false;
                break;
            }
            case Input.Buttons.RIGHT:{
                if(inventoryMain.InventoryConfMoving){
                    inventoryMain.InventoryConfMoving = false;
                }
                else if(shopMain.InventoryConfMoving){
                    shopMain.InventoryConfMoving = false;
                }
                else if(equipmentMain.InventoryConfMoving){
                    equipmentMain.InventoryConfMoving = false;
                }
                RightMouse = false;
                RightMouseClick = true;
                break;
            }
        }
        return false;
    }

    @Override
    public boolean touchCancelled(int screenX, int screenY, int pointer, int button) {
        MouseX = screenX;
        MouseY = (screenY-Main.screenHeight)*-1;
        return false;
    }


    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        MouseX = screenX;
        MouseY = (screenY-Main.screenHeight)*-1;
        return false;
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        MouseX = screenX;
        MouseY = (screenY-Main.screenHeight)*-1;
        return false;
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        if(amountY > 0) {
            if (Main.Zoom >ZoomMin) {
                Main.Zoom -= 0.1f;
                zoom_const();
            }
        } else {
            if (Main.Zoom < ZoomMax) {
                Main.Zoom += 0.1f;
                zoom_const();
            }
        }

        return false;
    }
    public void zoom_const(){
        if(ActionGameMain == ActionGameCl){
            ConnectPlayer pack = new ConnectPlayer();
            pack.conf = false;
            pack.Zoom = Zoom;
            pack.IDPlayerConnect = IDClient;
            ClientMain.Client.sendTCP(pack);
        }
        Main.Option.size_y_indicator_zoom = (int) (Main.Option.size_y_indicator* Main.Zoom);
        Main.Option.size_x_indicator_zoom = (int) (Main.Option.size_x_indicator* Main.Zoom);

        Main.Option.const_hp_x_zoom = (int)(Main.Option.const_hp_x* Main.Zoom);
        Main.Option.const_hp_y_zoom= (int)(Main.Option.const_hp_y* Main.Zoom);
        Main.Option.const_reload_x_zoom = (int)(Main.Option.const_reload_x* Main.Zoom);
        Main.Option.const_reload_y_zoom = (int)(Main.Option.const_reload_y* Main.Zoom);
        for(Particle particle : Main.FlameParticleList){
            particle.size_render = (int)(particle.size* Main.Zoom);
        }
        ItemObject.widthRender = (int)(ItemObject.width* Main.Zoom);
        ItemObject.heightRender = (int)(ItemObject.height* Main.Zoom);

        Ripple.widthRender = (int)(Ripple.width* Main.Zoom);
        Ripple.heightRender = (int)(Ripple.height* Main.Zoom);

        RC.WidthRenderZoom = RC.WidthRender /Main.Zoom;
        RC.HeightRenderZoom = RC.HeightRender /Main.Zoom;
        RC.WidthRenderZoom2 = RC.WidthRenderZoom *0.5f;
        RC.HeightRenderZoom2 = RC.HeightRenderZoom *0.5f;
        RC.width_2_zoom = RC.width_2/Main.Zoom;
        RC.height_2_zoom = RC.height_2/Main.Zoom;
        RC.CameraMapConf();
        RC.cam_x_width = (int) (RC.WidthRenderZoom*Main.WidthBlockDivided);
        RC.cam_y_height= (int) (RC.HeightRenderZoom*Main.WidthBlockDivided);

        LightSystem.lightsRender.clear();
        for(LightingMainSystem.Light light : LightSystem.lights){
            if(light != null) {
                light.radiusZoom = light.radius * Main.Zoom;
                light.radiusZoom2 = light.radiusZoom * 0.5f;
                if (light.XRender + LightSystem.limitLightingRender > 0 &&
                        light.YRender + LightSystem.limitLightingRender > 0 &&
                        light.XRender - LightSystem.limitLightingRender < Main.screenWidth &&
                        light.YRender - LightSystem.limitLightingRender < Main.screenHeight &&
                        light.work
                ) {
                    LightSystem.lightsRender.add(light);

                }
            }
        }

        Main.width_block_zoom = (int) (Main.width_block_render * Main.Zoom);
        Main.height_block_zoom = (int) (Main.height_block_render * Main.Zoom);
        radius_air_max_zoom = radius_air_max*Main.Zoom;
        for (ArrayList<Block> blocks : BlockList2D) {
            for (Block block : blocks) {
                if (block.objMap != null) {
                    block.objMap.width_render = (int) (block.objMap.width * Main.Zoom);
                    block.objMap.height_render = (int) (block.objMap.height * Main.Zoom);
                }
            }
        }
//        for (ArrayList<Block> air1 : AirList){
//            for(Block air : air1){
//                if(air.radius!= 0) {
//                    air.rad = air.radius / lighting_zoom;
//                }
//            }
//        }
        for(Building building : Main.BuildingList){
            building.width_render = (int) (building.width * Main.Zoom);
            building.height_render = (int) (building.height * Main.Zoom);
            building.width_render2 = (int) (building.width_render * 0.5f);
            building.height_render2 = (int) (building.height_render * 0.5f);
        }
        for(Particle particle : Main.FlameList){
            if(particle!= null) {
                particle.size_render = (int) (particle.size * Main.Zoom);
            }
        }
        for(Particle particle : Main.FlameStaticList){
            if(particle!= null) {
                particle.size_render = (int) (particle.size * Main.Zoom);
            }
        }
        for(Particle particle : Main.LiquidList){
            if(particle!= null) {
                particle.size_render = (int) (particle.size * Main.Zoom);
            }
        }
        for(Particle particle : Main.BangList){
            if(particle!= null) {
                particle.size_render = (int) (particle.size * Main.Zoom);
            }
        }
        for(Particle particle : Main.FlameParticleList){
            particle.size_render = (int)(particle.size* Main.Zoom);
        }
        for(Particle particle : Main.BangList){
            if(particle!= null) {
                particle.size_render = (int) (particle.size * Main.Zoom);
            }
        }

        for(Particle particle : FlameList){
            if(particle!= null) {
                particle.size_render = (int) (particle.size * Main.Zoom);
            }
        }
        for(int i = 0;i<FlameSpawnList.size();i++){
            Particle particle = FlameSpawnList.get(i);
            if(particle != null) {
                particle.size_render = (int) (particle.size * Main.Zoom);
                particle.size_render2 = (int) (particle.size_render * 0.5f);
            }
        }

        for(Bullet bull : Main.BulletList){
            if(bull != null) {
                bull.size_render = (int) (bull.size * Main.Zoom);
                bull.size_render2 = (int) (bull.size2 * Main.Zoom);
            }
        }
        for(int i = 0;i<UnitList.size();i++){
            Unit tr = UnitList.get(i);
            tr.corpus_width_zoom = (int)(tr.corpus_width*Main.Zoom);
            tr.corpus_height_zoom = (int)(tr.corpus_height*Main.Zoom);
            tr.width_tower_zoom = (int)(tr.tower_width *Main.Zoom);
            tr.height_tower_zoom = (int)(tr.tower_height *Main.Zoom);
            tr.const_x_corpus = (int)(tr.corpus_width_2*Main.Zoom);
            tr.const_y_corpus = (int)(tr.corpus_height_2*Main.Zoom);
            tr.const_x_tower = (int)(tr.const_tower_x*Main.Zoom);
            tr.const_y_tower = (int)(tr.const_tower_y*Main.Zoom);
            tr.IndicatorHpInit();
            for (Unit tower : tr.TowerUnitList){
                tower.width_tower_zoom = (int)(tower.tower_width *Main.Zoom);
                tower.height_tower_zoom = (int)(tower.tower_height *Main.Zoom);
                tower.const_x_tower = (int)(tower.const_tower_x*Main.Zoom);
                tower.const_y_tower = (int)(tower.const_tower_y*Main.Zoom);
//                tower.IndicatorReloadBetweenInit();
                ZoomTower(tower);
            }
            for (Unit track : tr.TrackUnitList){
                track.width_tower_zoom = (int)(track.tower_width *Main.Zoom);
                track.height_tower_zoom = (int)(track.tower_height *Main.Zoom);
                track.const_x_tower = (int)(track.tower_width *Main.Zoom*0.5);
                track.const_y_tower = (int)(track.tower_height *Main.Zoom*0.5);

            }
            if(tr.host){
                for (Unit tower : tr.TowerUnitList){
                    tower.difference2Zoom = (int)(tower.differenceX * Zoom);
                    tower.differenceZoom = (int)(tower.differenceY * Zoom);
                    tower.differenceTotalZoom = (int)(tower.differenceTotal* Zoom);
                    ZoomTower2(tower);
                }
            }

        }
        for(int i = 0;i<DebrisList.size();i++){
            Unit tr = DebrisList.get(i);
            tr.corpus_width_zoom = (int)(tr.corpus_width*Main.Zoom);
            tr.corpus_height_zoom = (int)(tr.corpus_height*Main.Zoom);
            tr.const_x_corpus = (int)(tr.corpus_width_2*Main.Zoom);
            tr.const_y_corpus = (int)(tr.corpus_height_2*Main.Zoom);

        }
    }
    public void ZoomConstTransport(){
        for(int i = 0;i<UnitList.size();i++){
            Unit tr = UnitList.get(i);
            tr.corpus_width_zoom = (int)(tr.corpus_width*Main.Zoom);
            tr.corpus_height_zoom = (int)(tr.corpus_height*Main.Zoom);
            tr.width_tower_zoom = (int)(tr.tower_width *Main.Zoom);
            tr.height_tower_zoom = (int)(tr.tower_height *Main.Zoom);
            tr.const_x_corpus = (int)(tr.corpus_width_2*Main.Zoom);
            tr.const_y_corpus = (int)(tr.corpus_height_2*Main.Zoom);
            tr.const_x_tower = (int)(tr.const_tower_x*Main.Zoom);
            tr.const_y_tower = (int)(tr.const_tower_y*Main.Zoom);
            tr.IndicatorHpInit();
            for (Unit tower : tr.TowerUnitList){
                tower.width_tower_zoom = (int)(tower.tower_width *Main.Zoom);
                tower.height_tower_zoom = (int)(tower.tower_height *Main.Zoom);
                tower.const_x_tower = (int)(tower.const_tower_x*Main.Zoom);
                tower.const_y_tower = (int)(tower.const_tower_y*Main.Zoom);
                //tower.IndicatorReloadBetweenInit();
                ZoomTower(tower);
            }
            for (Unit track : tr.TrackUnitList){
                track.width_tower_zoom = (int)(track.tower_width *Main.Zoom);
                track.height_tower_zoom = (int)(track.tower_height *Main.Zoom);
                track.const_x_tower = (int)(track.tower_width *Main.Zoom*0.5);
                track.const_y_tower = (int)(track.tower_height *Main.Zoom*0.5);

            }
            if(tr.host){
                for (Unit tower : tr.TowerUnitList){
                    tower.difference2Zoom = (int)(tower.differenceX * Zoom);
                    tower.differenceZoom = (int)(tower.differenceY * Zoom);
                    tower.differenceTotalZoom = (int)(tower.differenceTotal* Zoom);
                    ZoomTower2(tower);
                }
            }


        }
        for(int i = 0;i<DebrisList.size();i++){
            Unit tr = DebrisList.get(i);
            tr.corpus_width_zoom = (int)(tr.corpus_width*Main.Zoom);
            tr.corpus_height_zoom = (int)(tr.corpus_height*Main.Zoom);
            tr.const_x_corpus = (int)(tr.corpus_width_2*Main.Zoom);
            tr.const_y_corpus = (int)(tr.corpus_height_2*Main.Zoom);

        }
    }
    public void ZoomConstTransport2(){
        for(Unit tr : Main.UnitList){
            tr.corpus_width_zoom = (int)(tr.corpus_width*Main.Zoom);
            tr.corpus_height_zoom = (int)(tr.corpus_height*Main.Zoom);
            tr.width_tower_zoom = (int)(tr.tower_width *Main.Zoom);
            tr.height_tower_zoom = (int)(tr.tower_height *Main.Zoom);
            tr.const_x_corpus = (int)(tr.corpus_width_2*Main.Zoom);
            tr.const_y_corpus = (int)(tr.corpus_height_2*Main.Zoom);
            tr.const_x_tower = (int)(tr.const_tower_x*Main.Zoom);
            tr.const_y_tower = (int)(tr.const_tower_y*Main.Zoom);
            for (Unit tower : tr.TowerUnitList){
                tower.width_tower_zoom = (int)(tower.tower_width *Main.Zoom);
                tower.height_tower_zoom = (int)(tower.tower_height *Main.Zoom);
                tower.const_x_tower = (int)(tower.const_tower_x*Main.Zoom);
                tower.const_y_tower = (int)(tower.const_tower_y*Main.Zoom);
                tower.difference2Zoom = (int)(tower.differenceX * Zoom);
                tower.differenceZoom = (int)(tower.differenceY * Zoom);
                tower.differenceTotalZoom = (int)(tower.differenceTotal* Zoom);
                ZoomTower(tower);
            }


        }
        for(Unit tr : Main.DebrisList){
            tr.corpus_width_zoom = (int)(tr.corpus_width*Main.Zoom);
            tr.corpus_height_zoom = (int)(tr.corpus_height*Main.Zoom);
            tr.const_x_corpus = (int)(tr.corpus_width_2*Main.Zoom);
            tr.const_y_corpus = (int)(tr.corpus_height_2*Main.Zoom);

        }
    }
    private static void ZoomTower( Unit tr){
        for (Unit tower :tr.TowerUnitList){
            tower.width_tower_zoom = (int)(tower.tower_width *Main.Zoom);
            tower.height_tower_zoom = (int)(tower.tower_height *Main.Zoom);
            tower.const_x_tower = (int)(tower.const_tower_x*Main.Zoom);
            tower.const_y_tower = (int)(tower.const_tower_y*Main.Zoom);
            //tower.IndicatorReloadBetweenInit();
            ZoomTower(tower);
        }
        for (Unit tower : tr.TrackUnitList){
            tower.width_tower_zoom = (int)(tower.tower_width *Main.Zoom);
            tower.height_tower_zoom = (int)(tower.tower_height *Main.Zoom);
            tower.const_x_tower = (int)(tower.const_tower_x*Main.Zoom);
            tower.const_y_tower = (int)(tower.const_tower_y*Main.Zoom);
           // tower.IndicatorReloadBetweenInit();
            ZoomTower(tower);

        }
    }
    public static void ZoomTower2( Unit tr){
        for (Unit tower :tr.TowerUnitList){
            tower.difference2Zoom = (int)(tower.differenceX * Zoom);
            tower.differenceZoom = (int)(tower.differenceY * Zoom);
            tower.differenceTotalZoom = (int)(tower.differenceTotal* Zoom);
            //tower.IndicatorReloadBetweenInit();
            ZoomTower2(tower);
        }
        for (Unit tower : tr.TrackUnitList){
            tower.difference2Zoom = (int)(tower.differenceX * Zoom);
            tower.differenceZoom = (int)(tower.differenceY * Zoom);
            tower.differenceTotalZoom = (int)(tower.differenceTotal* Zoom);
            //tower.IndicatorReloadBetweenInit();
            ZoomTower2(tower);

        }
    }
}