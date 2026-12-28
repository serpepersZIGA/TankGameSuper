package com.mygdx.game.unit;

import com.mygdx.game.FunctionalComponent.FunctionalList;
import com.mygdx.game.FunctionalComponent.FunctionalUnit.FunctionalComponentUnitRegister;
import com.mygdx.game.Network.DebrisPacket;
import com.mygdx.game.method.RenderMethod;
import com.mygdx.game.unit.CollisionUnit.TypeCollision;
import com.mygdx.game.unit.moduleUnit.*;

import java.util.ArrayList;

import static Data.DataImage.TextureAtl;
import static com.mygdx.game.main.ActionGameHost.packet_debris_server;
import static com.mygdx.game.main.Main.DebrisList;
import static com.mygdx.game.main.Main.EventData;
import static com.mygdx.game.unit.TransportRegister.PacketDebris;

public class UnitPattern extends Unit {
    public UnitPattern(String str,Corpus corpus, Engine engine, ArrayList<Cannon> cannon, int[][]TowerXY,ClassUnit classUnit,int medic_help,int Height){
        super(corpus,engine,cannon,TowerXY,classUnit,medic_help,Height);
        TowerUnitList = new ArrayList<>();
        this.TrackUnitList = new ArrayList<>();
        time_spawn_soldat_max = 200;
        behavior = 3;
        this.collision = TypeCollision.rect;
        corpus.CorpusLoad(this);
        engine.EngineLoad(this);
        ID = str;
        data();
        IDList.put(str,this);
    }
    public UnitPattern(String str, String corpus, String engine, ArrayList<String> cannon,int[]RotateBase, int[][]TowerXY,
            ArrayList<String>track,int[][]TrackXY,int[]Side, ClassUnit classUnit, int HillHp, int Height,int Mass){
        super(corpus,engine,cannon,RotateBase,TowerXY,track,TrackXY,Side,classUnit,HillHp,Height);
        TowerUnitList = new ArrayList<>();
        this.TrackUnitList = new ArrayList<>();
        behavior = 3;
        this.Mass = Mass;
        //this.classUnit = ClassUnit.Transport;
        this.collision = TypeCollision.rect;
        this.CorpusUnit.CorpusLoad(this);
        this.EngineUnit.EngineLoad(this);
        CorpusImage = TextureAtl.createSprite(this.corpus_img);
        ID = str;
        data();
        IDList.put(str,this);
    }
    public UnitPattern(Cannon cannon,Unit unit){
        super(cannon);
        this.CorpusUnit = unit.CorpusUnit;
        cannon.XTower = (int) unit.CorpusUnit.CenterCorpusX;
        cannon.YTower = (int) unit.CorpusUnit.CenterCorpusY;
        cannon.CannonLoad(this);
//        for(int i = 0;i<CannonUnitList.size();i++){
//            Unit UnitTower = new UnitPattern(CannonUnitList.get(i).
//                    CannonAdd(this,this.TowerXY[i][0],this.TowerXY[i][1]
//                            ,this.RotateBaseList[i]),this);
//            UnitTower.CorpusUnit = this.CorpusUnit;
//            CannonUnitList.get(i).CannonAddInit(UnitTower);
//
//            this.TowerUnitList.add(UnitTower);
//        }
        data_tower();
        cannon.CannonAddInit(this);
        CorpusImage = TextureAtl.createSprite(this.tower_img);

    }
    public UnitPattern(Track track, Unit unit){
        super(track);
        //track.XTower = (int) unit.CorpusUnit.CenterCorpusX;
        //track.YTower = (int) unit.CorpusUnit.CenterCorpusY;
        this.Side = track.Side;
        track.TrackLoad(this);
        data_tower();

    }
    public UnitPattern(Corpus corpus,String str,float x,float y,float rotation,float speed,int Height,
                       float SpeedInertionX,float SpeedInertionY,int Mass){
        super(corpus,x,y,rotation,speed,Height);
        corpus.functional = new FunctionalList();

        corpus.functional.Add(FunctionalComponentUnitRegister.MoveDebris);
        corpus.functional.Add(FunctionalComponentUnitRegister.BuildCollision);

        this.EventClear = EventData.eventDeadDebris;
        this.SpeedMaxInertionX = SpeedInertionX;
        this.SpeedMaxInertionY = SpeedInertionY;
        this.Mass = Mass;
        this.Acceleration = 0.025f;
        this.TrackUnitList = new ArrayList<>();
        this.TowerUnitList = new ArrayList<>();
        this.corpus_width_2 = corpus.corpus_width_2;
        this.corpus_height_2 = corpus.corpus_height_2;
        ID = str;
        this.UnitListCollision = new ArrayList<>();
        corpus.CorpusLoad(this);
        data();
        this.PackDebris = packet_debris_server(this);
        PacketDebris.add(this.PackDebris);

    }
    public UnitPattern(Corpus corpus,String str,float x,float y,float rotation,float speed,int Height,
                       float SpeedInertionX,float SpeedInertionY,int Mass,int u){
        super(corpus,x,y,rotation,speed,Height);
        corpus.functional = new FunctionalList();

        corpus.functional.Add(FunctionalComponentUnitRegister.MoveDebris);
        corpus.functional.Add(FunctionalComponentUnitRegister.BuildCollision);

        this.EventClear = EventData.eventDeadDebris;
        this.SpeedMaxInertionX = SpeedInertionX;
        this.SpeedMaxInertionY = SpeedInertionY;
        this.Mass = Mass;
        this.Acceleration = 0.025f;
        this.TrackUnitList = new ArrayList<>();
        this.TowerUnitList = new ArrayList<>();
        this.corpus_width_2 = corpus.corpus_width_2;
        this.corpus_height_2 = corpus.corpus_height_2;
        ID = str;
        this.UnitListCollision = new ArrayList<>();
        corpus.CorpusLoad(this);
        data();

    }
    public UnitPattern(String str, Soldat soldat){
        super(soldat);
        ConfSquad = true;
        EventClear = EventData.eventDeadSoldat;
        TowerUnitList = new ArrayList<>();
        ID = str;
        dataSoldat();
        CorpusImage = TextureAtl.createSprite(this.corpus_img);
        IDList.put(str,this);
    }
    @Override final
    public void all_action() {
        super.all_action();
    }
    @Override final
    public void all_action_client() {
        super.all_action_client();
    }
    @Override final
    public void all_action_client_1() {
        super.all_action_client_1();
    }
    @Override final
    public void all_action_client_2() {
        super.all_action_client_2();
    }
    public void UpdateUnit(){
        center_render();
        for(Unit Tower : TrackUnitList){
            Tower.x = x;
            Tower.y = y;
            Tower.rotation_corpus = rotation_corpus;
            Tower.UpdateTrack(Tower.speed);
        }
        RenderMethod.transorm_img(this.x_rend,this.y_rend,this.corpus_width_zoom,this.corpus_height_zoom
                ,this.rotation_corpus,CorpusImage,const_x_corpus,const_y_corpus);
        for(Unit Tower : TowerUnitList){
            Tower.x = x;
            Tower.y = y;
            Tower.rotation_corpus = rotation_corpus;
            TowerAction(Tower,Tower.rotation_tower);
        }
    }
    @Override final
    public void UpdateUnitMenu(){
        center_render();
        for(Unit Tower : TrackUnitList){
            Tower.x = x;
            Tower.y = y;
            Tower.rotation_corpus = rotation_corpus;
            Tower.UpdateTrack();
        }
        RenderMethod.transorm_img(this.x_rend,this.y_rend,this.corpus_width_zoom,this.corpus_height_zoom
                ,this.rotation_corpus,CorpusImage,const_x_corpus,const_y_corpus);
        for(Unit Tower : TowerUnitList){
            Tower.x = x;
            Tower.y = y;
            Tower.rotation_corpus = rotation_corpus;
            TowerAction(Tower,Tower.rotation_tower);
        }
    }
    public void update(){
        //indicator_reload();
        indicator_hp_2();
    }
    public void updateTower(){
        //indicator_reload();
        this.fire.FireUpdate(this);
        for(Unit tower : TowerUnitList){
            tower.fire.FireUpdate(tower);
            //tower.indicator_reload();
        }
        for(Unit tower : TrackUnitList){
            //tower.indicator_reload();
            tower.fire.FireUpdate(tower);
        }
    }
    public void UpdateTower(){
        //this.x = tower_x;
        //this.y = tower_y;
        center_renderTower();
        RenderMethod.transorm_img(this.x_tower_rend,this.y_tower_rend,this.width_tower_zoom,this.height_tower_zoom
                ,this.rotation_tower,CorpusImage,const_x_tower,const_y_tower
        );
    }
    public void UpdateTrack(float speed){
        //this.x = tower_x;
        //this.y = tower_y;
        TowerXY2();
        center_renderTower();
        animator.render(x_tower_rend,y_tower_rend,this.width_tower_zoom,this.height_tower_zoom,
                this.const_x_tower,this.const_y_tower,this.rotation_corpus,speed);
    }
    public void UpdateTrack(){
        //this.x = tower_x;
        //this.y = tower_y;
        TowerXY2();
        center_renderTower();
        animator.render(x_tower_rend,y_tower_rend,this.width_tower_zoom,this.height_tower_zoom,
                this.const_x_tower,this.const_y_tower,this.rotation_corpus,0);
    }
    private void TowerAction(Unit unit,float rotation){
        unit.TowerXY2();
        for(Unit Tower : unit.TrackUnitList){
            Tower.x = unit.tower_x-unit.ConstTowerCenterX;
            Tower.y = unit.tower_y-unit.ConstTowerCenterY;
            Tower.rotation_corpus = rotation;
            TowerAction(Tower,Tower.rotation_tower);
        }
        //System.out.println(unit.ConstTowerCenterX+"  "+unit.ConstTowerCenterY);
        unit.UpdateTower();
        for(Unit Tower : unit.TowerUnitList){
            Tower.x = unit.tower_x-unit.ConstTowerCenterX;                 //9,68
            Tower.y = unit.tower_y-unit.ConstTowerCenterY;
            //float x = unit.tower_width_2-unit.const_tower_x;
            //float y = unit.tower_height_2-unit.const_tower_y;

            Tower.rotation_corpus = rotation;
            TowerAction(Tower,Tower.rotation_tower);
        }
    }
}
