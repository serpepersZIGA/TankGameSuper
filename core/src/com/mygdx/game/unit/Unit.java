package com.mygdx.game.unit;
import Content.Particle.Blood;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.mygdx.game.Event.EventGame;
import com.mygdx.game.Inventory.*;
import com.mygdx.game.Inventory.Equipment.EquipmentInterface;
import com.mygdx.game.Network.DebrisPacket;
import com.mygdx.game.Network.TransportPacket;
import com.mygdx.game.Sound.SoundPlay;
import com.mygdx.game.Network.BullPacket;
import com.mygdx.game.bull.Bullet;
import com.mygdx.game.main.ActionGameHost;
import com.mygdx.game.main.Main;
import com.mygdx.game.method.*;
import Content.Particle.FlameSpawn;
import Content.Particle.Bang;
import com.mygdx.game.unit.CollisionUnit.TypeCollision;
import com.mygdx.game.unit.Controller.Controller;
import com.mygdx.game.unit.Fire.Fire;
import com.mygdx.game.FunctionalComponent.FunctionalList;
import com.mygdx.game.unit.Fire.FireRegister;
import com.mygdx.game.unit.moduleUnit.*;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.HashMap;

import static com.mygdx.game.Inventory.Item.IDListItem;
import static com.mygdx.game.bull.Bullet.BulletCollisionSync;
import static com.mygdx.game.main.Main.*;
import static com.mygdx.game.method.Method.*;
import static com.mygdx.game.method.pow2.pow2;
import static com.mygdx.game.unit.ClassUnit.SupportTransport;
import static com.mygdx.game.unit.CollisionUnit.CollisionFunctional.*;
import static com.mygdx.game.unit.Fire.FireRegister.FireVoid;
import static com.mygdx.game.unit.TransportRegister.*;
import static java.lang.StrictMath.*;

public abstract class Unit implements Cloneable{
    public static HashMap<String,Unit> IDList = new HashMap<>();
    public Item GunUse = null;
    public boolean bypassConf;
    public String ID;
    public TypeCollision collision = TypeCollision.rect;
    public UnitType TypeUnit;
    public TransportPacket PackUnit;

    public DebrisPacket PackDebris;
    public int[][]TowerXY,TrackXY;
    public int SizeBullet,TimeBullet,TimeBulletRand,ReloadBetweenShots,ReloadShots,
    QuantityShots,QuantityShotsTotal;
    public boolean ConfShot,ConfShotDrum;
    public float SpeedBullet,SpeedBulletRand,ReloadBetweenTotal,ReloadUP, OneShot,Zoom;
    public static boolean AIScan;
    public ClassUnit classUnit = ClassUnit.Transport;
    public Inventory inventory, equipment;
    public Sprite CorpusImage;
    public float x, y;
    public Corpus CorpusUnit;
    public Engine EngineUnit;
    public Animator animator;
    public ArrayList<Cannon> CannonUnitList = new ArrayList<>();
    public ArrayList<Track> TrackUnitLists = new ArrayList<>();
    public Cannon CannonUnit;
    public int differenceY, differenceX,hp,max_hp,time_spawn_soldat_max = 200,x_rend,y_rend,x_tower_rend,y_tower_rend,
    nConnect,HpBase,differenceZoom,difference2Zoom,differenceTotalZoom;
    public float time_sound_motor = time_max_sound_motor;
    public static float time_max_sound_motor = 0.52f;
    public Sound sound_fire;
    public float fire_x,time_spawn_soldat;
    public byte TeamKill = 0;
    public float fire_y,timeBypass;
    public float SpeedUp, SpeedDown,damage,penetration,damage_fragment,penetration_fragment,t,t_damage, armorFront,armorCenter,armorBack,reload_max, Acceleration,speed, rotation_tower, speed_tower, speed_rotation
            , rotation_corpus,tower_x,tower_y
            , tower_x_const, tower_y_const, tower_width_2, tower_height_2,reload,corpus_width,corpus_height,corpus_width_2,corpus_height_2,
            tower_width, tower_height, TargetX, TargetY,corpus_height_3,corpus_width_3,
            ArmorFrontBase,ArmorCenterBase,ArmorBackBase,DamageBase, SpeedUpBase, SpeedDownBase,AccelerationBase, MaxRotate,MaxRotate2,RotateBase
            ,TowerFireConstX,TowerFireConstY,PenetrationBase;
    protected static float slowing = 0.05f;
    public static float speed_minimum = 0.5f;
    public int time_max_relocation = 300,time_relocation = 0,HillHp;
    public float x_relocation,y_relocation,rotation_relocation,priority_paint = 0,ai_x_const = 24f,ai_y_const = 62f;
    public static int range_see=2000,range_see_2 = (int)(range_see*1.5),time_trigger_bull_bot,time_trigger_bull = 700;
    public boolean PlayerConf;
    public float AngleTarget,RadiusTarget;
    public float differenceTotal,RotationDifference;

    public byte behavior,behavior_buffer, medic_help, team,height = 1,trigger_drive,Side;
    private static float g;
    public FunctionalList functional = new FunctionalList();
    public static int BorderDetected = 200;
    public boolean host,crite_life;
    public Soldat soldat;
    public int[] RotateBaseList;

    private static int i;
    protected static int distance_target = 200;
    public float SpeedCollision = 10,ConstTowerCenterX,ConstTowerCenterY;
    protected static int distance_target_2 = 230;
    public float green_len,green_len_reload,RotationInertion,RotationInertionTimeSyncrone
            ,green_len_Zoom,green_len_reload_Zoom;
    public float rotation_fire;
    public int corpus_width_zoom, corpus_height_zoom,width_tower_zoom,height_tower_zoom,AmountFragment;
    public static float ai_sost = 5;
    public float SpeedMaxInertion,SpeedInertionX,SpeedInertionY,SpeedMaxInertionX,SpeedMaxInertionY,
            speedX,speedY,speedTrack;
    public EventGame EventClear = EventData.eventDeadTransport;
    public ArrayList<int[]>path;
    public ArrayList<Unit> TowerUnitList = new ArrayList<>(),TrackUnitList = new ArrayList<>();
    public int const_x_corpus,const_y_corpus,const_x_tower,const_y_tower,const_tower_x,const_tower_y;
    public boolean sost_fire_bot,guidance,left_mouse,right_mouse,trigger_attack,trigger_fire;
    public boolean press_w;
    public boolean press_a;
    public boolean press_s;
    public boolean press_d,press_f;
    public String tower_img,corpus_img;
    public Fire fire = FireVoid;
    public Controller control = RegisterControl.controllerVoid;
    public int HPTriggerHill,Mass;
    public boolean ConfSquad;
    public Unit TargetUnit,EnemyFire;
    public Squad SquadAlly;
    public float TargetConstX,TargetConstY;
    public Area area;
    public float SpeedMod = 0.08f;
    public static byte TeamPlayer = 1;
    public ArrayList<Unit>UnitListCollision;
    public Unit(){
    }
    public Unit(float x, float y, float rotation, float speed,
                String corpus, float width, float height, UnitType type){
        this.x = x;
        this.y = y;
        this.rotation_corpus = rotation;
        this.speed = speed;
        this.corpus_img = corpus;
        this.corpus_width = width;
        this.corpus_height = height;
        this.TypeUnit = type;

    }
    public Unit(Corpus corpus, Engine engine, ArrayList<Cannon> cannon, int[][]TowerXY,ClassUnit classUnit
    ,int medic_help,int Height){

        this.HillHp =  medic_help;
        this.height = (byte) Height;
        this.CorpusUnit = corpus.CorpusAdd();
        this.EngineUnit = engine.EngineAdd();
        this.CannonUnitList = cannon;
        //this.TrackUnitLists = cannon;
        this.TowerXY = TowerXY;
        this.classUnit = classUnit;
//        for(int i = 0;i<cannon.size();i++){
//            tower_obj.add(new UnitPattern(cannon.get(i).CannonAdd(this,TowerXY[i][0],TowerXY[i][1]),this));
//        }
    }
    public Unit(String corpus, String engine, ArrayList<String> cannon,int[]RotateBase, int[][]TowerXY,
            ArrayList<String>track,int[][]TrackXY,int[] Side, ClassUnit classUnit
            , int HillHp, float Height){
        this.height = (byte) Height;
        this.HillHp = HillHp;
//        if(this.HillHp>0){
//            this.classUnit = SupportTransport;
//        }
        this.RotateBaseList = RotateBase;
        this.CorpusUnit = Corpus.CorpusAdd(corpus);
        this.EngineUnit = Engine.EngineAdd(engine);
        for (int i = 0;i<cannon.size();i++) {
            this.CannonUnitList.add(Cannon.CannonAdd(cannon.get(i),this,TowerXY[i][0],
                    TowerXY[i][1],RotateBase[i]));
            //for(int i2 = 0;i2<cannon.get(i))
        }
        for (int i = 0;i<track.size();i++) {
            this.TrackUnitLists.add(Track.TrackAdd(track.get(i),this,TrackXY[i][0],TrackXY[i][1],Side[i]));
        }
        this.TowerXY = TowerXY;
        this.TrackXY = TrackXY;
        //System.out.println(Arrays.deepToString(TrackXY));
        this.classUnit = classUnit;
//        for(int i = 0;i<cannon.size();i++){
//            tower_obj.add(new UnitPattern(cannon.get(i).CannonAdd(this,TowerXY[i][0],TowerXY[i][1]),this));
//        }
    }
    public Unit(Soldat soldat){
        this.soldat = soldat.SoldatAdd();
        this.behavior = (byte) (2+ rand.rand(1));
//        collision = TypeCollision.circle;
        this.EventClear = EventData.eventDeadSoldat;
        this.speed_rotation = 1.2F;
        soldat.SoldatLoad(this);
    }
    public Unit(Corpus corpus,float x,float y,float rotation,float speed,int Height){
        this.x = x;
        this.y = y;
        this.rotation_corpus = rotation;
        this.speed = speed;
        this.height = (byte) Height;
        this.CorpusUnit = corpus.CorpusAdd();
        this.area = new Area(new Rectangle((int) this.x, (int) this.y,
                0, 0));




    }
    public void UnitDelete(){
        //Unit unit = IDList.get(this.ID);
        DebrisList.add(new UnitPattern(this.CorpusUnit,this.ID,x,y,rotation_corpus,speed,1,
                SpeedMaxInertionX,SpeedMaxInertionY,Mass,true));


    }
    public Unit(Cannon cannon){
        classUnit = ClassUnit.Tower;
        this.CannonUnit = cannon;
    }
    public Unit(Track track){
        classUnit = ClassUnit.Tower;
        //data_tower();
    }
    public Unit UnitAdd(int x, int y, boolean host, byte team, Controller controller,Inventory inventory,Inventory equipment
    ,int nConnect){
        try {
            Unit unitAdd = (Unit) this.clone();
            unitAdd.x = x;
            unitAdd.inventory =inventory;
            unitAdd.equipment = equipment;
            unitAdd.y = y;
            unitAdd.classUnit = this.classUnit;
            unitAdd.UnitListCollision = new ArrayList<>();
            unitAdd.host = host;
            unitAdd.team = team;
            unitAdd.nConnect = nConnect;
            unitAdd.control = controller;
            unitAdd.TowerUnitList = new ArrayList<>();
            unitAdd.TrackUnitList = new ArrayList<>();
            //unitAdd.TrackUnitList.add(new UnitPattern(RegisterModuleTrack.Track.TrackAdd(this,22,0),this));
            //unitAdd.TrackUnitList.add(new UnitPattern(RegisterModuleTrack.Track.TrackAdd(this,-22,0),this));
            unitAdd.medic_help = this.medic_help;
            unitAdd.ConfSquad = this.ConfSquad;
            unitAdd.EventClear = this.EventClear;//EventData.eventDeadSoldat;
            unitAdd.area = new Area(new Rectangle((int) unitAdd.x, (int) unitAdd.y,
                    (int) unitAdd.corpus_width, (int) unitAdd.corpus_height));
            if(unitAdd.control == RegisterControl.controllerPlayer){
                unitAdd.PlayerConf = true;
                if(host){
                    equipmentMain = new EquipmentInterface(equipment);
                    inventoryMain = new InventoryInterface(inventory);
                    RC.MainUnit = unitAdd;
                }
                else{
                    Main.unitConf = true;
                }

            }


            for(int i = 0;i<TrackUnitLists.size();i++){
                unitAdd.TrackUnitList.add(new UnitPattern(TrackUnitLists.get(i).
                        TrackAdd(unitAdd,unitAdd.TrackXY[i][0],unitAdd.TrackXY[i][1]),unitAdd));
            }
            for(int i = 0;i<CannonUnitList.size();i++){
                Unit UnitTower = new UnitPattern(CannonUnitList.get(i).
                        CannonAdd(unitAdd,unitAdd.TowerXY[i][0],unitAdd.TowerXY[i][1]
                                ,unitAdd.RotateBaseList[i]),unitAdd);
                UnitTower.CorpusUnit = unitAdd.CorpusUnit;
                //CannonUnitList.get(i).CannonAddInit(UnitTower);

                unitAdd.TowerUnitList.add(UnitTower);
            }

            unitAdd.corpus_width_zoom = (int)(unitAdd.corpus_width* Zoom);
            unitAdd.corpus_height_zoom = (int)(unitAdd.corpus_height* Zoom);
            unitAdd.width_tower_zoom = (int)(unitAdd.tower_width * Zoom);
            unitAdd.height_tower_zoom = (int)(unitAdd.tower_height * Zoom);
            unitAdd.const_x_corpus = (int)(unitAdd.corpus_width_2* Zoom);
            unitAdd.const_y_corpus = (int)(unitAdd.corpus_height_2* Zoom);
            unitAdd.const_x_tower = (int)(unitAdd.const_tower_x* Zoom);
            unitAdd.speedTrack = unitAdd.speed_rotation*2f;


            unitAdd.TowerFireConstX = -this.const_tower_x;
            unitAdd.TowerFireConstY = -this.const_tower_y;
            // this.const_y_tower = (int)(unitAdd.const_tower_y* Zoom);
            //for (int i = 0;i<unitAdd.TowerUnitList.size();i++){
            for (Unit tower : unitAdd.TowerUnitList){
                //Unit tower = unitAdd.TowerUnitList.get(i);
                tower.width_tower_zoom = (int)(tower.tower_width * Zoom);
                tower.height_tower_zoom = (int)(tower.tower_height * Zoom);
                tower.const_x_tower = (int)(tower.const_tower_x*Main.Zoom);
                tower.const_y_tower = (int)(tower.const_tower_y*Main.Zoom);
                tower.team = team;
                int size = 0;
                if(this.fire == FireRegister.FireAcid){
                    size= 13;
                }
                else if(this.fire == FireRegister.FireBullet){
                    size = 6;
                }else if(this.fire == FireRegister.FireMortar){
                    size = 8;
                }
                else if(this.fire == FireRegister.FireFlame){
                    size = 15;
                }


                tower.TowerFireConstX = -tower.const_tower_x;
                tower.TowerFireConstY = -tower.const_tower_y*0.5f+size;
                TowerInit(tower);
                //C.CannonAddInit();

                //tower.CannonUnitList.get(i).CannonAddInit(tower);



            }

            for(Unit Track : unitAdd.TrackUnitList){
                Track.width_tower_zoom = (int)(Track.tower_width * Main.Zoom);
                Track.height_tower_zoom = (int)(Track.tower_height *Main.Zoom);
                Track.const_x_tower = (int)(Track.tower_width *Main.Zoom*0.5);
                Track.const_y_tower = (int)(Track.tower_height *Main.Zoom*0.5);

                Track.team = team;

            }
//            for(Unit cannons : tower_obj){
//                unitAdd.tower_obj.add((Unit) cannons.clone());
//                //cannons.team = team;
//            }
//            for(int i = 0;i<unitAdd.CannonUnitList.size();i++){
//                unitAdd.tower_obj.add(new UnitPattern(unitAdd.CannonUnitList.get(i).CannonAdd(unitAdd,unitAdd.TowerXY[i][0],unitAdd.TowerXY[i][1]),unitAdd));
//            }
//            for(Unit cannons : unitAdd.tower_obj){
//                cannons.team = team;
//            }
            R_LOCK.lock();
            try {
                InitUnitAdd = true;
                unitAdd.PackUnit = ActionGameHost.packet_player_server(unitAdd);
                PacketUnit.add(unitAdd.PackUnit);
                UnitList.add(unitAdd);
            }
            finally {
                R_LOCK.unlock();
            }
            boolean n = false;
            for(int i = 0;i<AI.SquadList.size();i++){
                Squad squad = AI.SquadList.get(i);
                if (!squad.Max & squad.classSquad == unitAdd.classUnit & unitAdd.team == squad.Team){
                    n = true;
                    unitAdd.SquadAlly = squad;
                    unitAdd.ConfSquad = true;
                    squad.UnitSquad.add(unitAdd);
                    if(Squad.MaxQuantity<=squad.UnitSquad.size()){
                        squad.Max = true;
                    }
                    break;
                }

            }
            if(!n){
                if(unitAdd.classUnit == ClassUnit.Transport) {
                    AI.SquadList.add(new Squad(unitAdd));
                }
            }
            if(PacketServer != null) {
                Main.unitConf = true;
            }
            KeyboardObj.ZoomConstTransport();
            return unitAdd;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }
    public static boolean InitUnitAdd;
    private void TowerInit(Unit towerUnit){
        for (int i = 0;i<towerUnit.TowerUnitList.size();i++){
            Unit tower = towerUnit.TowerUnitList.get(i);
            tower.width_tower_zoom = (int)(tower.tower_width * Zoom);
            tower.height_tower_zoom = (int)(tower.tower_height * Zoom);
            tower.const_x_tower = (int)(tower.const_tower_x*Main.Zoom);
            tower.const_y_tower = (int)(tower.const_tower_y*Main.Zoom);
            tower.team = towerUnit.team;
            int size = 0;
            if(this.fire == FireRegister.FireAcid){
                size= 13;
            }
            else if(this.fire == FireRegister.FireBullet){
                size = 6;
            }else if(this.fire == FireRegister.FireMortar){
                size = 8;
            }
            else if(this.fire == FireRegister.FireFlame){
                size = 15;
            }


            tower.TowerFireConstX = -tower.const_tower_x;
            tower.TowerFireConstY = -tower.const_tower_y*0.5f+size;
            TowerInit(tower);
        }
        for (int i = 0;i<towerUnit.TrackUnitList.size();i++){
            Unit tower = towerUnit.TrackUnitList.get(i);
            tower.width_tower_zoom = (int)(tower.tower_width * Zoom);
            tower.height_tower_zoom = (int)(tower.tower_height * Zoom);
            tower.const_x_tower = (int)(tower.const_tower_x*Main.Zoom);
            tower.const_y_tower = (int)(tower.const_tower_y*Main.Zoom);
            tower.team = towerUnit.team;
            int size = 0;
            if(this.fire == FireRegister.FireAcid){
                size= 13;
            }
            else if(this.fire == FireRegister.FireBullet){
                size = 6;
            }else if(this.fire == FireRegister.FireMortar){
                size = 8;
            }
            else if(this.fire == FireRegister.FireFlame){
                size = 15;
            }


            tower.TowerFireConstX = -tower.const_tower_x;
            tower.TowerFireConstY = -tower.const_tower_y*0.5f+size;
            TowerInit(tower);
        }
    }
    public Unit UnitAdd(int x, int y,boolean host,byte team){
        try {
            Unit unitAdd = (Unit) this.clone();
            unitAdd.x = x;
            unitAdd.y = y;
            unitAdd.host = host;
            unitAdd.classUnit = this.classUnit;
            unitAdd.TowerUnitList = new ArrayList<>();
            unitAdd.TrackUnitList = new ArrayList<>();
            unitAdd.tower_x = x;
            unitAdd.tower_y = y;
            unitAdd.EventClear = this.EventClear;
            unitAdd.area = new Area(new Rectangle((int) unitAdd.x, (int) unitAdd.y,
                    (int) unitAdd.corpus_width, (int) unitAdd.corpus_height));

            for(int i = 0;i<TrackUnitLists.size();i++){
                unitAdd.TrackUnitList.add(new UnitPattern(TrackUnitLists.get(i).
                        TrackAdd(unitAdd,unitAdd.TrackXY[i][0],unitAdd.TrackXY[i][1]),unitAdd));
            }
            for(int i = 0;i<CannonUnitList.size();i++){
                Unit UnitTower = new UnitPattern(CannonUnitList.get(i).
                        CannonAdd(unitAdd,unitAdd.TowerXY[i][0],unitAdd.TowerXY[i][1],unitAdd.RotateBaseList[i]),unitAdd);
                UnitTower.CorpusUnit = unitAdd.CorpusUnit;
                //CannonUnitList.get(i).CannonAddInit(UnitTower);

                unitAdd.TowerUnitList.add(UnitTower);
            }
            unitAdd.corpus_width_zoom = (int)(unitAdd.corpus_width* Zoom);
            unitAdd.corpus_height_zoom = (int)(unitAdd.corpus_height* Zoom);
            unitAdd.width_tower_zoom = (int)(unitAdd.tower_width * Zoom);
            unitAdd.height_tower_zoom = (int)(unitAdd.tower_height * Zoom);
            unitAdd.const_x_corpus = (int)(unitAdd.corpus_width_2* Zoom);
            unitAdd.const_y_corpus = (int)(unitAdd.corpus_height_2* Zoom);
            unitAdd.const_x_tower = (int)(unitAdd.const_tower_x* Zoom);
            unitAdd.speedTrack = unitAdd.speed_rotation*2f;

            unitAdd.TowerFireConstX = -this.const_tower_x;
            unitAdd.TowerFireConstY = -this.const_tower_y;
            this.const_y_tower = (int)(unitAdd.const_tower_y* Zoom);
            for (Unit tower : unitAdd.TowerUnitList){
                tower.width_tower_zoom = (int)(tower.tower_width * Zoom);
                tower.height_tower_zoom = (int)(tower.tower_height * Zoom);
                tower.const_x_tower = (int)(tower.const_tower_x* Zoom);
                tower.const_y_tower = (int)(tower.const_tower_y* Zoom);


                tower.differenceTotalZoom = (int)(tower.differenceTotal*Zoom);
                tower.differenceZoom = (int)(tower.differenceY * Zoom);
                tower.difference2Zoom= (int)(tower.differenceX * Zoom);
                tower.team = team;
                TowerInit(tower);
            }
            for(Unit Track : unitAdd.TrackUnitList){
                Track.width_tower_zoom = (int)(Track.tower_width * Zoom);
                Track.height_tower_zoom = (int)(Track.tower_height * Zoom);
                Track.const_x_tower = (int)(Track.tower_width *Main.Zoom*0.5);
                Track.const_y_tower = (int)(Track.tower_height *Main.Zoom*0.5);
                Track.team = team;




            }



            //KeyboardObj.ZoomConstTransport2();
            return unitAdd;
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }
    protected final void data(){


        //tower_obj = new ArrayList<>();
        path = new ArrayList<>();
        this.reload = this.reload_max;
        this.hp = this.max_hp;
        this.HpBase = this.max_hp;
        this.HPTriggerHill = (int) (this.max_hp*0.8f);
        this.time_spawn_soldat = this.time_spawn_soldat_max;
        this.corpus_width_2 = this.corpus_width*0.5f;
        this.corpus_height_2 = this.corpus_height*0.5f;
        corpus_height_3 = (float) (corpus_height_2/1.5);
        corpus_width_3 = (float)(corpus_width_2*1.2);
        if(tower_img != null){
            this.tower_width_2 = this.tower_width *0.5f;
            this.tower_height_2 = this.tower_height *0.5f;
            this.const_x_tower = (int)(const_tower_x* Zoom);
            this.const_y_tower = (int)(const_tower_y* Zoom);}
        this.corpus_width_zoom = (int)(corpus_width* Zoom);
        this.corpus_height_zoom = (int)(corpus_height* Zoom);

        for (Unit cannon : TowerUnitList){
            cannon.tower_x_const = tower_x_const;
            cannon.tower_y_const = tower_y_const;
        }
        for (Unit track : TrackUnitList){
            track.tower_x_const = tower_x_const;
            track.tower_y_const = tower_y_const;
        }

//        this.corpus_width_zoom = (int)(corpus_width*Main.Zoom);
//        this.corpus_height_zoom = (int)(corpus_height*Main.Zoom);
        this.width_tower_zoom = (int)(tower_width * Zoom);
        this.height_tower_zoom = (int)(tower_height * Zoom);
        this.const_x_corpus = (int)(corpus_width_2* Zoom);
        this.const_y_corpus = (int)(corpus_height_2* Zoom);
        this.IndicatorHpInit();
    }
    protected final void dataSoldat(){
        classUnit = ClassUnit.Soldat;
        path = new ArrayList<>();
        this.reload = this.reload_max;
        this.hp = this.max_hp;
        this.HpBase = this.max_hp;
        this.HPTriggerHill = (int) (this.max_hp*0.4f);
        this.time_spawn_soldat = this.time_spawn_soldat_max;
        this.corpus_width_2 = this.corpus_width/2;
        this.corpus_height_2 = this.corpus_height/2;
        corpus_height_3 = (float) (corpus_height_2/1.5);
        corpus_width_3 = (float)(corpus_width_2*1.2);
        this.corpus_width_zoom = (int)(corpus_width* Zoom);
        this.corpus_height_zoom = (int)(corpus_height* Zoom);
        this.width_tower_zoom = (int)(tower_width * Zoom);
        this.height_tower_zoom = (int)(tower_height * Zoom);
        this.const_x_corpus = (int)(corpus_width_2* Zoom);
        this.const_y_corpus = (int)(corpus_height_2* Zoom);
        this.IndicatorHpInit();
    }
    protected final void data_tower(){
        classUnit = ClassUnit.Tower;
        this.reload = this.reload_max;
        this.tower_width_2 = this.tower_width /2;
        this.tower_height_2 = this.tower_height /2;
        this.width_tower_zoom = (int)(tower_width * Zoom);
        this.height_tower_zoom = (int)(tower_height * Zoom);

        this.const_x_tower = (int)(const_tower_x* Zoom);
        this.const_y_tower = (int)(const_tower_y* Zoom);
    }
    public void UpdateTower(){

    }
    public void UpdateTrack(float speed){

    }
    public void UpdateTrack(){

    }
    public void UpdateUnit(){

    }
    public void UpdateUnitMenu(){

    }
    public final void behavior_bot(){
        //review_field();
//        if(SquadAlly != null) {
//            this.trigger_attack = SquadAlly.AttackSquad;
//        }
        motor_bot_bypass();

    }
    protected final void review_field(){
        // Object[] sp = detection_near_transport(this);
        if(EnemyFire != null) {
             //RadiusTarget = (float) sqrt(pow2(EnemyFire.x - this.x) + pow2(EnemyFire.y - this.y));
             trigger_attack = true;
             trigger_fire = findIntersection2(this.XMap,this.YMap,EnemyFire.XMap,EnemyFire.YMap);
//            if(EnemyFire.team != this.team) {
//                this.trigger_attack = (int) RadiusTarget < this.range_see;
//            }
//            else {
//                if (this.SquadAlly != null) {
//                    if (this.SquadAlly.EnemySquad != null) {
//                        float b = (float) sqrt(pow2(SquadAlly.EnemySquad.x - this.x)
//                                + pow2(SquadAlly.EnemySquad.y - this.y));
//                        this.trigger_attack = (int) b < this.range_see & SquadAlly.AttackSquad;
//                    }
//                }
//            }
        }
        else{
            trigger_fire = false;
            trigger_attack = false;
        }


    }
    public final void TowerAI() {
        if (this.trigger_attack) {
            if(EnemyFire != null) {
                this.TargetX = EnemyFire.tower_x;
                this.TargetY = EnemyFire.tower_y;

                this.sost_fire_bot = fire_bot(EnemyFire.tower_x, EnemyFire.tower_y);
                //this.left_mouse = sost_fire_bot & trigger_fire;
            }

        }
//        else {
//            if (this.rotation_tower > this.rotation_corpus + 180) {
//                this.rotation_tower -= this.speed_tower;
//            }
//            if (this.rotation_tower < this.rotation_corpus + 180) {
//                this.rotation_tower += this.speed_tower;
//            }
//        }
    }
    public final void MotorControl(){
        this.time_sound_motor -= TimeGlobal;
        for(Unit Track : TrackUnitList) {
            Track.speed = this.speed;
        }
        if(!this.crite_life) {
            if (this.press_w) {
                if (this.time_sound_motor < 0) {
                    SoundPlay.soundPlay(x_rend, y_rend, (int) x, (int) y, 1, ContentSound.motor_back);
                    this.time_sound_motor = this.time_max_sound_motor;

                }
                if (this.SpeedUp > this.speed) {
                    this.speed += this.Acceleration;
                }
            }
            if (this.press_s) {
                if (this.time_sound_motor < 0) {
                    SoundPlay.soundPlay(x_rend, y_rend, (int) x, (int) y, 0, ContentSound.motor);
                    this.time_sound_motor = this.time_max_sound_motor;
                }
                if (this.SpeedDown < this.speed) {
                    this.speed -= this.Acceleration;
                }
            }
            float speed = this.speed_rotation * TimeGlobalBullet;
            if (this.press_a) {
                for (Unit Tower : TowerUnitList) {
                    Tower.rotation_tower += speed;
                    for (Unit Tower2 : Tower.TowerUnitList) {
                        Tower2.rotation_tower += speed;
                    }
                    for (Unit Tower2 : Tower.TrackUnitList) {
                        Tower2.rotation_tower += speed;
                    }
                    //Tower.RotateNotTower -= speed;
                }
                for (Unit Track : TrackUnitList) {
                    switch (Track.Side){
                        case 0:
                            Track.speed += this.speedTrack;
                            break;
                        case 1:
                            Track.speed -= this.speedTrack;
                            break;
                    }
                }
                this.rotation_corpus += speed;
            }
            if (this.press_d) {
                for (Unit Tower : TowerUnitList) {
                    Tower.rotation_tower -= speed;
                    for (Unit Tower2 : Tower.TowerUnitList) {
                        Tower2.rotation_tower -= speed;
                    }
                    for (Unit Tower2 : Tower.TrackUnitList) {
                        Tower2.rotation_tower -= speed;
                    }
                    //Tower.RotateNotTower += speed;
                }
                for (Unit Track : TrackUnitList) {
                    switch (Track.Side){
                        case 0:
                            Track.speed -=this.speedTrack;
                            break;
                        case 1:
                            Track.speed += this.speedTrack;
                            break;
                    }
                }
                this.rotation_corpus -= speed;
            }
        }
        if((!this.press_w & !this.press_s)|| this.crite_life) {
            if (this.speed > 0.1f) {
                this.speed -= this.slowing;
                //if (this.speed< Unit.speed_minimum){this.speed = 0;}
            } else if (this.speed < -0.1f) {
                this.speed += this.slowing;
                //if (this.speed> Unit.speed_minimum){this.speed = 0;}
            } else{
                this.speed = 0;
            }
        }
        move_xy_transport();
        press_w = false;
        press_a = false;
        press_s = false;
        press_d = false;
    }
    private void RotationTowerAuxiliary(Unit Tower){
        for (Unit Tower2 : Tower.TowerUnitList) {
            Tower2.rotation_tower -= speed;
        }
        for (Unit Tower2 : Tower.TrackUnitList) {
            Tower2.rotation_tower -= speed;
        }
    }
    public final void move_xy_transport(){
        float speed = this.speed*TimeGlobalBullet;
        float rotation_corpus2 = -this.rotation_corpus*PR;
        //SpeedMaxInertion = abs(speed);
        //SpeedMaxInertionY = this.SpeedInertionY*0.3f;
        float SpeedInertion = this.SpeedInertionX*0.035f;
        float SpeedInertion2 = this.SpeedInertionY*0.035f;
        speedX = (speedX+move.move_sin2(speed, rotation_corpus2))*0.5f;
        speedY = (speedY+move.move_cos2(speed, rotation_corpus2))*0.5f;
        //SpeedMaxInertionX = abs(speedX);
        //SpeedMaxInertionY = abs(speedY);

        //if(SpeedMaxInertionX-abs(SpeedInertionX)>0) {
            //this.SpeedInertionX -= speedX;
        //}
        //if(SpeedMaxInertionY-abs(SpeedInertionY)>0) {
            //this.SpeedInertionY -= speedY;
        //}
        this.SpeedInertionX -= speedX*SpeedMod;
        this.SpeedInertionY -= speedY*SpeedMod;
        if(abs(SpeedInertionX) < 0.01f){
            SpeedInertionX = 0;
        }
        if(abs(SpeedInertionY) < 0.01f){
            SpeedInertionY = 0;
        }

        this.SpeedInertionX -= SpeedInertion;
        this.SpeedInertionY -= SpeedInertion2;
        this.x += (SpeedInertionX);
        this.y += (SpeedInertionY);

    }
    public void InertionRotate(){
        float SpeedInertion = this.RotationInertion*0.035f;
        this.RotationInertion -= SpeedInertion;
        this.RotationInertionTimeSyncrone = RotationInertion * TimeGlobalBullet;
        this.rotation_corpus += RotationInertionTimeSyncrone;
    }
    public void InertionTowerRotate(Unit unit){
        this.rotation_tower += unit.RotationInertionTimeSyncrone;
    }
    public final void move_xy_soldat(){
        float speed = this.speed*TimeGlobalBullet;
        float rotation_corpus2 = -this.rotation_corpus*PR;
        this.x -= move.move_sin2(speed, rotation_corpus2);
        this.y -= move.move_cos2(speed, rotation_corpus2);
    }
    public static int j = 0;
    public void TowerControl() {
//        float[] xy = Method.tower_xy_2(this.tower_x+const_tower_x-const_x_tower,
//                this.tower_y+const_tower_y-const_y_tower
//                ,this.const_tower_y-const_y_tower,
//                this.const_tower_x-const_x_tower,-this.rotation_tower);
//        Unit.j++;
//        System.out.println(j);
        TowerXYTarget();
        tower(this.fire_x,this.fire_y,TargetX,TargetY, this.speed_tower*TimeGlobalBullet);
    }
    public void NotTowerControl() {
        //rotationTower = -this.rotation_tower-90;
        //SoundPlay.soundPlay(this.x_rend,this.y_rend, (int) this.x, (int) this.y,4, this.sound_fire);
        TowerXYTarget();

        NotTower(this.fire_x,this.fire_y,TargetX,TargetY, this.speed_tower*TimeGlobalBullet);
    }
    private void TowerXYTarget(){
//        float[] xy = Method.tower_xy_2(this.x,
//                this.tower_y
//                ,0,
//                0
//                ,-this.rotation_corpus);
        float []xy = tower_xy_2(this.TargetConstX,this.TargetConstY
                ,this.differenceZoom,this.difference2Zoom,-this.rotation_corpus);
//        System.out.println(this);
//        System.out.println(this.fire_x+"  "+this.fire_y);

//        this.tower_x = xy[0];this.tower_y = xy[1];
        this.fire_x = xy[0];
        this.fire_y = xy[1];
    }
    public void tower(float x, float y, float x_2, float y_2, float speed_tower) {
        int gh = (int) (atan2(y - y_2, x - x_2) * RP);
        if(gh>50 && rotation_tower<-50){
            gh= -180;
        }
        if(gh<-50 && rotation_tower>50){
            gh= 180;
        }
        if (rotation_tower > 180F){rotation_tower = -180F;}
        else if (rotation_tower < -180F){rotation_tower = 180F;}
        if (rotation_tower < gh) {
            rotation_tower += speed_tower;
        } else if (rotation_tower > gh) {
            rotation_tower -= speed_tower;
        }
        if(trigger_fire & abs(rotation_tower-gh)<20){
            left_mouse = true;
        }

        //left_mouse = abs(rotation_tower - gh) < 20 & trigger_fire;

    }
    public float RotateNotTower;
    public void NotTower(float x, float y, float x_2, float y_2, float speed_tower) {
        int gh = (int) (atan2(y - y_2, x - x_2) *RP);
        if(gh>50 && rotation_tower<-50){
            gh= -182;
        }
        if(gh<-50 && rotation_tower>50){
            gh= 182;
        }
        rotation_tower = RotateBase + rotation_corpus+RotateNotTower;
//        if (rotation_tower > 180F){rotation_tower = -180F;}
//        else if (rotation_tower < -180F){rotation_tower = 180F;}
//        if(abs(abs(rotation_tower)-abs(rotation_corpus))>MaxRotate2){
//            if(RotateNotTower<-MaxRotate) {
//                rotation_tower = RotateBase + rotation_corpus-MaxRotate;
//                RotateNotTower = -MaxRotate;
//            }
//            else if(RotateNotTower>MaxRotate){
//                rotation_tower = RotateBase + rotation_corpus+MaxRotate;
//                RotateNotTower = MaxRotate;
////                System.out.println(abs((rotation_tower) - rotation_corpus));
//            }
//        }

        if (rotation_tower < gh & RotateNotTower <= MaxRotate) {
            RotateNotTower += speed_tower;
            //rotation_tower += speed_tower;
            //System.out.println(RotateNotTower+"+");
        }else if (rotation_tower > gh & RotateNotTower >=-MaxRotate) {
            RotateNotTower -= speed_tower;
            //rotation_tower -= speed_tower;
            //System.out.println(RotateNotTower+"-");
        }
        if(trigger_fire & abs(rotation_tower-gh)<20){
            left_mouse = true;
        }

        //left_mouse = abs(rotation_tower - gh) < 20 & trigger_fire;

    }
    public void SoldatRotate(float x, float y, float x_2, float y_2, float speed_tower) {
        int gh = (int) (atan2(y - y_2, x - x_2) *RP);
        if(gh>50 && rotation_corpus<-50){
            gh= -180;
        }
        if(gh<-50 && rotation_corpus>50){
            gh= 180;
        }
        if (rotation_corpus > 179){rotation_corpus = -179;}
        else if (rotation_corpus < -179){rotation_corpus = 179;}
        if (rotation_corpus < gh) {
            rotation_corpus += speed_tower;
        } else if (rotation_corpus > gh) {
            rotation_corpus -= speed_tower;
        }
        if(abs(rotation_corpus-gh)<20 & trigger_fire){
            left_mouse = true;
        }

    }
    public void BotSoldatFire(){
        //Unit unit = detection_near_transport_i(this);
        //System.out.println(GunUse);
            if(AIScan) {
                //trigger_fire = true;
                if (GunUse == null) {
                    inventory.ItemUseType(TypeItem.Gun,this);
                }else if(RadiusTarget<650f){
                    inventory.ItemUseTeg(TegItem.intimately,this);
                }
                else{
                    inventory.ItemUseTeg(TegItem.afar,this);
                }
                //this.g = (float) sqrt(pow2((xy[0] - BlockList2D.get(path.get(0)[1]).get(path.get(0)[0]).x_center)) + pow2(xy[1] - BlockList2D.get(path.get(0)[1]).get(path.get(0)[0]).y_center));

            }
            //this.sost_fire_bot = fire_bot_not_tower(unit.tower_x, unit.tower_y);
            //this.sost_fire_bot = fire_bot();
            this.left_mouse = fire_bot() & trigger_fire;
            rotation_tower = rotation_corpus+90;
//            left_mouse = true;
//            System.out.println(left_mouse);
        }

    protected void blade_helicopter(){
        this.rotation_tower += speed_tower;
    }
    public void bull_packets(BullPacket bullPack,Bullet bullet){
        if(bullet != null) {
            bullPack.x = bullet.x;
            bullPack.y = bullet.y;
            bullPack.team = this.team;
            bullPack.rotation = bullet.rotation;
            bullPack.time = bullet.time;
            bullPack.speed = bullet.speed;
            bullPack.height = bullet.height;
            bullPack.ID = bullet.ID;
        }
    }
//dvfb
    protected void motor_bot_bypass() {

        //Object[]ObjList = less_hp_bot();
        //if(ObjList[0] != null) {
        //Unit unit = (Unit) ObjList[0];
        //Enemy = unit;
        //if(Enemy != null) {
            //System.out.println("ggggg");
        review_field();
        AITransport(TargetUnit);
        //}
        //else{
            //trigger_fire = false;
        //}
        //}
    }
    protected void indicator_hp_2() {
        Render.rect(((this.x_rend - Option.const_hp_x_zoom)), ((this.y_rend - Option.const_hp_y_zoom)), Option.size_x_indicator_zoom, Option.size_y_indicator_zoom
        ,new Color(Option.hp_2_r_indicator, Option.hp_2_g_indicator, Option.hp_2_b_indicator, 0.3F));
        if(!crite_life){
            Render.rect(((this.x_rend - Option.const_hp_x_zoom)), ((this.y_rend - Option.const_hp_y_zoom)),
                    (int) green_len, Option.size_y_indicator_zoom,
                    new Color(Option.hp_r_indicator, Option.hp_g_indicator, Option.hp_b_indicator, 0.3F));
        }
        else{
            Render.rect(((this.x_rend - Option.const_hp_x_zoom)), ((this.y_rend - Option.const_hp_y_zoom)),
                    (int) green_len, Option.size_y_indicator_zoom
            ,new Color(Option.hp_crite_r_indicator, Option.hp_crite_g_indicator, Option.hp_crite_b_indicator, 0.3F));
        }
    }
    public void indicator_reload(){
        Render.rect((this.x_tower_rend+ width_tower_zoom-Option.size_x_indicator_zoom),(this.y_tower_rend- height_tower_zoom),
                Option.size_x_indicator_zoom,
                Option.size_y_indicator_zoom,new Color(Option.reload_r_indicator, Option.reload_g_indicator, Option.reload_b_indicator,0.3f));
        Render.rect((this.x_tower_rend+ width_tower_zoom-Option.size_x_indicator_zoom),
                (this.y_tower_rend- height_tower_zoom),
                (int)green_len_reload*Main.Zoom,
                Option.size_y_indicator_zoom,new Color(Option.reload_2_r_indicator,
                        Option.reload_2_g_indicator, Option.reload_2_b_indicator,0.3f));
    }

//    public int ReloadBetweenShots,ReloadUP,OneShot,QuantityShot;
//    public boolean ConfShot;
    public void FireDrumControl(){
        if(this.reloadDrum() && this.left_mouse){
            R_LOCK.lock();
            try {
                fire.FireIteration(this);
            }
            finally {
                R_LOCK.unlock();
            }
            QuantityShotsTotal -=1;
            if(QuantityShotsTotal == 0){
                reload = reload_max;
                ConfShotDrum = false;
            }
            ReloadBetweenTotal = ReloadBetweenShots;
            this.left_mouse = false;
        }
    }
    public void FireTankCumulativeControl(){
        if(this.reloadTankCumulative() && this.left_mouse){
            R_LOCK.lock();
            try {
                fire.FireIteration(this);
            }
            finally {
                R_LOCK.unlock();
            }
            //QuantityShotsTotal -=1;
            //if(QuantityShotsTotal == 0){
            reload -= OneShot;
                //ConfShotDrum = false;
            //}
            //ReloadBetweenTotal = ReloadBetweenShots;
            this.left_mouse = false;
        }
    }
    public void FireControl(){
        if(this.reload_bot() && this.left_mouse){
            R_LOCK.lock();
            try {
                fire.FireIteration(this);
            }
            finally {
                R_LOCK.unlock();
            }
            this.reload = this.reload_max;
            this.left_mouse = false;
        }
    }
    public boolean reload_bot(){
        if(this.reload > 0){
            this.reload -= TimeGlobalBullet;
            return false;
        }
        return true;
    }
    public boolean reloadDrum(){
        if(ConfShotDrum) {
            if (this.ReloadBetweenTotal > 0) {
                this.ReloadBetweenTotal -= TimeGlobalBullet;
                return false;
            }
            return true;
        }
        else {
            if (this.reload > 0) {
                this.reload -= TimeGlobalBullet;
                return false;
            }
            else{
                ConfShotDrum = true;
                QuantityShotsTotal = QuantityShots;
                ReloadBetweenTotal = 0;
                return true;
            }
        }
    }
    public boolean reloadTankCumulative(){
        if (this.reload < this.reload_max) {
            this.reload += TimeGlobalBullet*ReloadUP;
            return (this.reload > OneShot);
        }
        return true;

    }


    public void TowerXY(){
    float []xy = tower_xy(this.x+this.tower_x_const,this.y+this.tower_y_const,this.differenceY,-this.rotation_corpus);
        this.tower_x = xy[0];this.tower_y = xy[1];}
    public void TowerXY2(){
        float []xy = tower_xy(this.x+this.tower_x_const,this.y+this.tower_y_const,differenceTotal,-this.rotation_corpus+RotationDifference-90);
        //System.out.println(differenceTotal+" "+RotationDifference);
        this.tower_x = xy[0];this.tower_y = xy[1];}
    protected boolean fire_bot(float obj_x,float obj_y){
        float g = (float) (atan2(this.tower_y - obj_y,this.tower_x-obj_x ) *RP);
        return abs(g - (rotation_tower)) < 20;
    }
    protected boolean fire_bot(){
        //rotation_tower = rotation_corpus;
        return abs(AngleTarget - (rotation_corpus)) < 20;
    }

    private void motor_bot_base(float g,byte behavior){
        this.time_sound_motor -=1;

        if (this.trigger_drive == 1) {
            switch (behavior) {
                case 1:{
                    if (this.speed > this.SpeedDown) {
                        press_w = true;
                    }
                    break;
                }
                case 2:{
                    if (g > distance_target) {
                        press_w = true;
                        return;
                    }
                    press_s = true;
                    break;

                }
                case 3:{
                    if (g > distance_target) {
                        press_w = true;
                        return;
                    }else if (g < distance_target_2) {
                        press_s = true;

                    }
                    break;
                }
            }
        }
    }


    private void rotation_bot() {
//        if(AngleTarget>50 && rotation_corpus<-50){
//            AngleTarget= -180;
//        }
//        if(AngleTarget<-50 && rotation_corpus>50){
//            AngleTarget= 180;
//        }
//        if (rotation_corpus > 179){rotation_corpus = -179;}
//        else if (rotation_corpus < -179){rotation_corpus = 179;}


        if (AngleTarget > 20 && this.rotation_corpus < -180) {
            AngleTarget = -300;
            //if (this.rotation_corpus <= g) {
            //this.rotation_corpus = 91;
            //}
        }
        else if (AngleTarget < -160 && this.rotation_corpus > 0) {
            AngleTarget = 120;
            //if (this.rotation_corpus >= g) {
            //this.rotation_corpus = -271;
            //}
        }
//        if (this.rotation_corpus > 91) {
//            this.rotation_corpus = -268;
//        }
//        else if (this.rotation_corpus < -271) {
//            this.rotation_corpus = 88;
//        }

        if (AngleTarget > this.rotation_corpus) {
            press_a = true;
        } else if (AngleTarget < this.rotation_corpus) {
            press_d = true;
        }
        if (abs(AngleTarget-(rotation_corpus))<10f){
            this.trigger_drive = 1;
        }
        else{
            this.trigger_drive = 0;
        }
    }
    private void motor_bot_base() {
        //this.time_sound_motor -= 1;
        if (this.trigger_drive == 1& this.speed<2.5f) {
            press_w = true;
        }
    }
    public boolean AttackSquad;
    private void AITransportSupport(Unit Target,float rad) {
        if (AIScan) {

//            if(Target.team != this.team) {
//                SquadAlly.EnemySquad = Target;
//                EnemyDetectedInit(this.SquadAlly);
//            }
            if (null != findIntersection(this.XMap, this.YMap, Target.XMap, Target.YMap)) {
                //trigger_fire = false;
                Ai.pathAIAStar(this, Target);

//            for (ArrayList<Block> i2:Main.BlockList2D){
//                for (Block i3:i2){
//                    i3.render_block = UpdateRegister.GrassUpdate;
//                }
//            }
//            for(int[]i: path){
//                Main.BlockList2D.get(i[1]).get(i[0]).render_block = UpdateRegister.Update3;
//            }

            } else {
                this.path.clear();
                //trigger_fire = true;
            }




        }
        if(this.bypassConf){
            press_s = true;
            timeBypass -= TimeGlobal;
            if(timeBypass<0){
                this.bypassConf = false;
            }
        }
        else if(!this.path.isEmpty()) {
            //System.out.println(path.size());
            //float []xy = Method.tower_xy_2(this.x,this.y,this.ai_x_const,this.ai_y_const,-this.rotation_corpus);
            AngleTarget = (float) ((atan2(tower_y - BlockList2D.get(this.path.get(0)[1])
                    .get(this.path.get(0)[0]).y_center,tower_x - BlockList2D.get(this.path.get(0)[1])
                    .get(this.path.get(0)[0]).x_center)*RP)-90);
            rotation_bot();
            //System.out.println(trigger_drive);
            motor_bot_base();
            //System.out.println(path.size());
            for(int i = 0;i<path.size();i++) {
                if (XMap == path.get(i)[0]&YMap == path.get(i)[1]) {
                    path.remove(0);
//                    for(int i2 = 0;i2<i;i2++){
//                        path.remove(path.get(i2));
//                    }

                }
//                else if(RadiusTarget<30){
//                    path.remove(0);
//                }

            }
        }
        else{
            for(Unit tower : TowerUnitList) {
                tower.AngleTarget = (float) ((atan2(tower.tower_y - Target.tower_y,
                        tower.tower_x - Target.tower_x) * RP) - 90);
            }
            AngleTarget = (float) ((atan2(tower_y - Target.tower_y,
                    tower_x - Target.tower_x) * RP) - 90);
            rotation_bot();
            motor_bot_base(rad, this.behavior);
        }
    }
    private void AITransport(Unit Target) {
//        for (ArrayList<Block> i2:Main.BlockList2D){
//            for (Block i3:i2){
//                i3.render_block = UpdateRegister.GrassUpdate;
//            }
//        }
//        for(int[]i: path){
//            Main.BlockList2D.get(i[1]).get(i[0]).render_block = UpdateRegister.Update3;
//        }
//        Main.BlockList2D.get(YMap).get(XMap).render_block = UpdateRegister.UpdateAsphalt1;
        if (AIScan) {
            if(Target!= null) {
                if (null != findIntersection(this.XMap, this.YMap,Target.XMap, Target.YMap)) {
                    //trigger_fire = false;
                    Ai.pathAIAStar(this, Target);


//               for(int[]i: path){
//                   Main.BlockList2D.get(i[1]).get(i[0]).render_block = BlockID.get(3);
//               }


                } else {
                    this.path.clear();
                    //trigger_fire = true;
                }

            }



        }
        if(this.bypassConf){
            press_s = true;
            timeBypass -= TimeGlobal;
            if(timeBypass<0){
                this.bypassConf = false;
            }
        }
        else if(!this.path.isEmpty()) {
            //System.out.println(path.size());
            //float []xy = Method.tower_xy_2(this.x,this.y,this.ai_x_const,this.ai_y_const,-this.rotation_corpus);
            RadiusTarget = (float)sqrt(pow2(tower_x - BlockList2D.get(path.get(0)[1]).get(path.get(0)[0]).x_center)
                    + pow2(tower_y - BlockList2D.get(path.get(0)[1]).get(path.get(0)[0]).y_center));
            AngleTarget = (float) ((atan2(this.tower_y - BlockList2D.get(this.path.get(0)[1])
                    .get(this.path.get(0)[0]).y_center,this.tower_x - BlockList2D.get(this.path.get(0)[1])
                    .get(this.path.get(0)[0]).x_center)*RP)-90);
            rotation_bot();
            motor_bot_base();
            if(RadiusTarget<70){
                path.remove(0);
                return;
            }
            for(int i = 0;i<this.path.size();i++) {
                if (this.XMap == this.path.get(i)[0]&this.YMap == this.path.get(i)[1]) {
                    this.path.remove(0);
                    break;

                }
//                else if(RadiusTarget<30){
//                    path.remove(0);
//                }

            }
        }
        else if(Target != null){
            RadiusTarget = (float) sqrt(pow2(this.tower_x-Target.tower_x)+pow2(this.tower_y-Target.tower_y));
            AngleTarget = (float) ((atan2(tower_y - Target.tower_y,
                    tower_x - Target.tower_x)*RP)-90);
            rotation_bot();
            motor_bot_base(RadiusTarget, this.behavior);
        }
    }
    public static float[] findIntersection(float x, float y, float dx, float dy) {
//        float x = dx/width_block-1;
//        float y = dy/ width_block -1;
//        dx = x0/width_block-1;
//        dy = y0/ width_block -1;
        float xy_r = (float)(atan2(y-dy, x-dx));
        float speed_x = (float) cos(xy_r);
        float speed_y = (float) sin(xy_r);
        if (y > dy) {
            if (x > dx) {
                while (x > dx && y > dy) {
                    x -= speed_x;
                    y -= speed_y;
                    if (BlockList2D.get((int)y).get((int)x).passability) {
                        return new float[]{x, y};
                    }

                }
            } else if(x < dx){
                while (x < dx && y > dy) {
                    x -= speed_x;
                    y -= speed_y;
                    if (BlockList2D.get((int)y).get((int)x).passability) {
                        return new float[]{x, y};
                    }
                }
            }
            else{
                while (y > dy) {
                    y -= speed_y;
                    if (BlockList2D.get((int)y).get((int)x).passability) {
                        return new float[]{x, y};
                    }
                }
            }
            return null;
        } else if(y < dy){
            if (x > dx) {
                while (x > dx && y < dy) {
                    x -= speed_x;
                    y -= speed_y;
                    if (BlockList2D.get((int)y).get((int)x).passability) {
                        return new float[]{x, y};
                    }
                }
            } else if (x < dx){
                while (x < dx && y < dy) {
                    x -= speed_x;
                    y -= speed_y;
                    if (BlockList2D.get((int)y).get((int)x).passability) {
                        return new float[]{x, y};
                    }
                }
            }
            else {
                while (y < dy) {
                    y -= speed_y;
                    //System.out.println(x+" "+y);
                    if (BlockList2D.get((int)y).get((int)x).passability) {
                        return new float[]{x, y};
                    }
                }
            }
            return null;
        }
        else {
            if (x > dx) {
                while (x > dx) {
                    x -= speed_x;
                    if (BlockList2D.get((int)y).get((int)x).passability) {
                        return new float[]{x, y};
                    }
                }
            } else if (x < dx){
                while (x < dx) {
                    x -= speed_x;
                    if (BlockList2D.get((int)y).get((int)x).passability) {
                        return new float[]{x, y};
                    }
                }
            }
            return null;
        }

    }
    public static boolean findIntersection2(float x, float y, float dx, float dy) {
        //float x = dx/width_block-1;
        //float y = dy/ width_block -1;
        //dx = x0/width_block-1;
        //dy = y0/ width_block -1;
        float xy_r = (float)(atan2(y-dy, x-dx));
        float speed_x = (float) cos(xy_r);
        float speed_y = (float) sin(xy_r);
        if (y > dy) {
            if (x > dx) {
                while (x > dx && y > dy) {
                    x -= speed_x;
                    y -= speed_y;
                    if (BlockList2D.get((int)y).get((int)x).passability) {
                        return false;
                    }

                }
            } else if(x < dx){
                while (x < dx && y > dy) {
                    x -= speed_x;
                    y -= speed_y;
                    if (BlockList2D.get((int)y).get((int)x).passability) {
                        return false;
                    }
                }
            }
            else{
                while (y > dy) {
                    y -= speed_y;
                    if (BlockList2D.get((int)y).get((int)x).passability) {
                        return false;
                    }
                }
            }
            return true;
        } else if(y < dy){
            if (x > dx) {
                while (x > dx && y < dy) {
                    x -= speed_x;
                    y -= speed_y;
                    if (BlockList2D.get((int)y).get((int)x).passability) {
                        return false;
                    }
                }
            } else if (x < dx){
                while (x < dx && y < dy) {
                    x -= speed_x;
                    y -= speed_y;
                    if (BlockList2D.get((int)y).get((int)x).passability) {
                        return false;
                    }
                }
            }
            else {
                while (y < dy) {
                    y -= speed_y;
                    //System.out.println(x+" "+y);
                    if (BlockList2D.get((int)y).get((int)x).passability) {
                        return false;
                    }
                }
            }
            return true;
        }
        else {
            if (x > dx) {
                while (x > dx) {
                    x -= speed_x;
                    if (BlockList2D.get((int)y).get((int)x).passability) {
                        return false;
                    }
                }
            } else if (x < dx){
                while (x < dx) {
                    x -= speed_x;
                    if (BlockList2D.get((int)y).get((int)x).passability) {
                        return false;
                    }
                }
            }
            return true;
        }

    }



    private void speed_balance(){
        if(this.speed<this.Acceleration && this.speed>-this.Acceleration){
            this.speed = 0;
        }
    }
    public final void BotHelicopter(){
        if(AIScan) {
            EnemyFire = detection_near_transport_i(this);
        }
        review_field();
        helicopterAi();

    }
    public void helicopterAi(){
        if(TargetUnit != null) {
            AngleTarget = (float) (atan2(this.y - TargetUnit.y, this.x - TargetUnit.x) *RP)-90;
            RadiusTarget = (float) sqrt(pow2(this.x - TargetUnit.x)+pow2(this.y - TargetUnit.y));

            trigger_fire = true;
            rotation_bot();
            motor_bot_base(RadiusTarget, this.behavior);
        }
        else{
            trigger_fire = false;
        }
        //speed_balance();


    }
    private boolean ConfMedicBuffer;
    public Object[] less_hp_bot(){
        if ((this.hp > HPTriggerHill|| crite_life) && this.medic_help == 0) {
            //ConfMedicBuffer = false;
            return DetectionNearTransport(this);

        } else{
            if(!ConfMedicBuffer) {
                this.behavior_buffer = this.behavior;
                this.behavior = 3;
                this.medic_help = 1;
                ConfMedicBuffer = true;
                //TargetUnit = null;
                //EnemyFire = null;
            }
            if (this.hp >= this.max_hp - 40) {
                this.medic_help = 0;
                this.behavior = this.behavior_buffer;
                ConfMedicBuffer = false;
                TargetUnit = null;
                return new Object[]{null,0};
            }

            Unit unit2 = null;
            float radius = 0;
            //System.out.println("eeeeeee1008");
            for (Unit unitSupport : UnitList) {
                if(this != unitSupport && unitSupport.classUnit == SupportTransport) {
                    g = (float) sqrt(pow2(unitSupport.x - this.x) + pow2(unitSupport.y - this.y));
                    if (radius == 0 || radius > g) {
                        unit2 = unitSupport;
                        radius = g;

                    }
                }
            }
            if(unit2 != null){
                return new Object[]{unit2,radius};
            }
            return DetectionNearTransport(this);
        }

    }
    public void corpus_corpus(ArrayList<Unit> obj_2){
        for (int i = 0;i<obj_2.size();i++) {
            Unit unit = obj_2.get(i);
                if (unit.height == this.height && rect_collision(this.area,unit.area)) {
                    SoundPlay.soundPlay(x_rend,y_rend, (int) x, (int) y,7, ContentSound.hit);
                    PhysicCollision(this,unit);
                    PhysicCollision(unit,this);

                    //physicCollision(this,unit);
                    MethodCollisionTransport(this,unit);

                }

        }
    }






    private void damage_temperature(){
        if(abs(this.t) > 25){
            this.hp -= (int) abs(this.t*0.1f);
            this.t -=this.t*0.02f;
            IndicatorHpInit();

        }
    }
    public void IndicatorHpInit(){
        //Option.size_x_indicator = 0;
        this.green_len = ((float) this.hp / this.max_hp) * Option.size_x_indicator_zoom;
        //System.out.println(this.green_len);
    }
    public void IndicatorReloadInit(){
        //Option.size_x_indicator = 0;
        this.green_len_reload = ((float) this.reload / this.reload_max) * Option.size_x_indicator;
        //System.out.println(this.green_len_reload);
    }
    public void IndicatorReloadBetweenInit(){
        //Option.size_x_indicator = 0;
        this.green_len_reload = ((float) this.ReloadBetweenTotal / this.ReloadBetweenShots) * Option.size_x_indicator;


        //System.out.println(this.green_len);
    }
    public void clearSoldat(){
        if(this.hp <0){
            for(int i1 =0;i1<12;i1++){
                LiquidList.add(new Blood(this.x+i1, this.y));}
            Main.unitConf = true;
            ClearUnitList.add(this);
            //UnitList.remove(this);
        }
    }
    public void transportDelete(){
        if(this.hp>0)return;
        if(this.crite_life){
//            Main.DebrisList.add(new DebrisTransport(this.x,this.y,this.rotation_corpus,this.speed,this.RotationInert,this.SpeedInert,
//                    this.corpus_img,this.corpus_width,this.corpus_height,this.type_unit));
            R_LOCK.lock();
            try {
                UnitDelete();
            }
            finally {
                R_LOCK.unlock();
            }
            KeyboardObj.ZoomConstTransport();
            int money = 5+rand.rand(5);
            //PacketServer.MoneyAdd += money;
            money += TeamGlobal.get(TeamKill);
            TeamGlobal.replace(TeamKill,money);
            //System.out.println(TeamGlobal.get(TeamKill));
            //PacketServer.Money = Inventory.Money;
            eventDead();
            Main.unitConf = true;
            ClearUnitList.add(this);
            AI.SquadDeleteList.add(this.SquadAlly);
            if(PlayerConf){
                if(this.host){
                    inventoryMain.inventory = null;
                    equipmentMain.inventory = null;
                    RC.MainUnit = null;
                    InventoryInterface.SlotBuffer = null;
                }
                else {
                    //PacketServer.InventoryConf = true;
                }
                RespawnList.add(new Object[]{this.host,this.nConnect,this.ID,10.0f,this.team});

            }
            //SquadAlly.UnitSquad.remove(this);
            //UnitList.remove(this);
            return;
        }
        this.crite_life = true;
        this.hp = (int) (this.max_hp*0.5f);
    }
    public void DebrisDelete() {
        if (this.hp > 0) return;
        eventDead();
        PacketServer.debrisConf = true;
        ClearDebrisList.add(this);




    }
    protected void debrisDelete(){
        if(this.hp<0){
            ClearDebrisList.add(this);
            PacketServer.debrisConf = true;
            //DebrisList.remove(this);

        }
    }
    public void eventDead(){
        for(int i = 0;i<4;i++){
        BangList.add(new Bang(this.x+corpus_width_2 + -20+rand.rand(40),
                this.y+corpus_height_2 +-20+rand.rand(40),5));}
        for(int i = 0;i<5;i++){
            FlameSpawnList.add(new FlameSpawn(this.x + -5+rand.rand(50),this.y + -5+rand.rand(50)));}
        SoundPlay.soundPlay(x_rend,y_rend, (int) x, (int) y,9, ContentSound.kill);

    }
    public boolean rectCollision(int x1, int y1, int width, int height, double rotation,
                                 int x2, int y2, int width2, int height2, double rotation_2){

        Rectangle rect1 = new Rectangle(x1,y1,width,height); // Прямоугольник 1
        Rectangle rect2 = new Rectangle(x2,y2,width2,height2); // Прямоугольник 2

        // Создаем аффинное преобразование для поворота
        AffineTransform transform1 = new AffineTransform();
        transform1.rotate(Math.toRadians(rotation), rect1.getCenterX(), rect1.getCenterY());
        AffineTransform transform2 = new AffineTransform();
        transform2.rotate(Math.toRadians(rotation_2), rect2.getCenterX(), rect2.getCenterY());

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
    public boolean rectCollisionCenter(float cx, float cy, float w, float h,
                                       double rotationDeg, Area area2) {
        Rectangle2D r = new Rectangle2D.Double(cx - w * 0.5, cy - h * 0.5, w, h);
        AffineTransform t = new AffineTransform();
        t.rotate(Math.toRadians(rotationDeg), cx, cy);   // пивот = центр самого квадранта
        Area a = new Area(t.createTransformedShape(r));
        a.intersect(area2);
        return !a.isEmpty();
    }
//    public boolean rectCircleCollisionCenter(float cx, float cy, float w, float h,
//                                       double rotationDeg,float x,float y,float size) {
//        Rectangle2D r = new Rectangle2D.Double(cx - w * 0.5, cy - h * 0.5, w, h);
//        AffineTransform t = new AffineTransform();
//        t.rotate(Math.toRadians(rotationDeg), cx, cy);   // пивот = центр самого квадранта
//        Area a = new Area(t.createTransformedShape(r));
//        a.intersect(area2);
//        return !a.isEmpty();
//    }
    public boolean rectCollision(int x1, int y1, int width, int height, double rotation,
                                 Area area2,int x2,int y2){

        Rectangle rect1 = new Rectangle(x1,y1,width,height); // Прямоугольник 1
        // Прямоугольник 2

        // Создаем аффинное преобразование для поворота
        AffineTransform transform1 = new AffineTransform();
        transform1.rotate(Math.toRadians(rotation),x2,y2);

        // Преобразование прямоугольников с учетом поворота
        Area area1 = new Area(rect1);
        area1.transform(transform1);

        // Вычисление пересечения двух преобразованных прямоугольников
        area1.intersect(area2);

        // Проверка наличия пересечения
        //Rectangle intersection = area1.getBounds();
        //System.out.println("Прямоугольники пересекаются. Результат: " + intersection);
        return !area1.isEmpty();
    }
    private static AffineTransform transform2;
    private static Rectangle rect = new Rectangle();
    private static AffineTransform transformDebris;
    private static Rectangle rectDebris = new Rectangle();

    public void XYMapCord(){
        //rect = new Rectangle((int) this.x, (int) this.y, (int) this.corpus_width, (int) this.corpus_height); // Прямоугольник 2
        rect.setBounds((int) this.x, (int) this.y, (int) this.corpus_width, (int) this.corpus_height);
        // Создаем аффинное преобразование для поворота

        transform2 = new AffineTransform();
        transform2.rotate(Math.toRadians(rotation_corpus),this.x+corpus_width_2,this.y+corpus_height_2);

        // Преобразование прямоугольников с учетом поворотаaw
        this.area = new Area(rect);
        this.area.transform(transform2);
        int xMaps = (int) (tower_x* WidthBlockDivided)-1;
        int yMaps = (int) (tower_y* WidthBlockDivided)-1;
        if(xMaps!= XMap || yMaps != YMap) {
            this.XMap = xMaps;
            this.YMap = yMaps;
            BulletCollisionSync(this);
            this.UnitListCollision.clear();

            for (int i = 0;i<UnitList.size();i++) {
                Unit unit = UnitList.get(i);
                if (this.height == unit.height && unit != this) {
                    if (abs(this.XMap - unit.XMap) < 3 && abs(this.YMap - unit.YMap) < 3) {
                        this.UnitListCollision.add(unit);
                    }
                }
            }
            for (int i = 0;i<DebrisList.size();i++) {
                Unit unit = DebrisList.get(i);
                if (this.height == unit.height) {
                    if (abs(this.XMap - unit.XMap) < 3 && abs(this.YMap - unit.YMap) < 3) {
                        this.UnitListCollision.add(unit);
                    }
                }
            }

//        XMap = xMap;
//        YMap = yMap;
            if (XMap < 0) {
                XMap = 0;
            } else if (XMap > xMap2) {
                XMap = xMap2;
            }
            if (YMap < 0) {
                YMap = 0;
            } else if (YMap > yMap2) {
                YMap = yMap2;
            }
            this.SpeedMod = BlockList2D.get(YMap).get(XMap).render_block.SpeedMod;
            render_x_max = XMap + 3;
            render_x_min = XMap - 3;
            render_y_max = YMap + 3;
            render_y_min = YMap - 3;

            if (render_x_min < 0) {
                render_x_min = 0;
            }
            if (render_x_max > xMap) {
                render_x_max = xMap;
            }
            if (render_y_min < 0) {
                render_y_min = 0;
            }
            if (render_y_max > yMap) {
                render_y_max = yMap;
            }
        }

    }
    public void XYMapCordClient(){
        rect.setBounds((int) this.x, (int) this.y, (int) this.corpus_width, (int) this.corpus_height);

        transform2 = new AffineTransform();
        transform2.rotate(Math.toRadians(rotation_corpus),this.x+corpus_width_2,this.y+corpus_height_2);

        this.area = new Area(rect);
        this.area.transform(transform2);

        int xMaps = (int) (tower_x* WidthBlockDivided)-1;
        int yMaps = (int) (tower_y* WidthBlockDivided)-1;
        if(xMaps!= XMap || yMaps != YMap) {
            this.XMap = xMaps;
            this.YMap = yMaps;
            BulletCollisionSync(this);
            if (XMap < 0) {
                XMap = 0;
            } else if (XMap > xMap2) {
                XMap = xMap2;
            }
            if (YMap < 0) {
                YMap = 0;
            } else if (YMap > yMap2) {
                YMap = yMap2;
            }
            this.SpeedMod = BlockList2D.get(YMap).get(XMap).render_block.SpeedMod;
            render_x_max = XMap + 3;
            render_x_min = XMap - 3;
            render_y_max = YMap + 3;
            render_y_min = YMap - 3;

            if (render_x_min < 0) {
                render_x_min = 0;
            }
            if (render_x_max > xMap) {
                render_x_max = xMap;
            }
            if (render_y_min < 0) {
                render_y_min = 0;
            }
            if (render_y_max > yMap) {
                render_y_max = yMap;
            }
        }

    }
    public void XYMapCordDebris(){
        rectDebris.setBounds((int) this.x, (int) this.y, (int) this.corpus_width, (int) this.corpus_height);
        transformDebris = new AffineTransform();
        transformDebris.rotate(Math.toRadians(rotation_corpus),this.x+corpus_width_2,this.y+corpus_height_2);

        // Преобразование прямоугольников с учетом поворота
        this.area = new Area(rectDebris);
        this.area.transform(transformDebris);

        int xMaps = (int) (x* WidthBlockDivided)-1;
        int yMaps = (int) (y* WidthBlockDivided)-1;
        if(xMaps!= XMap || yMaps != YMap) {
            this.XMap = xMaps;
            this.YMap = yMaps;
            BulletCollisionSync(this);
            this.UnitListCollision.clear();
            for (int i = 0;i<UnitList.size();i++) {
                Unit unit = UnitList.get(i);
                if (this.height == unit.height) {
                    if (abs(this.XMap - unit.XMap) < 3 && abs(this.YMap - unit.YMap) < 3) {
                        this.UnitListCollision.add(unit);
                    }
                }
            }
            for (int i = 0;i<DebrisList.size();i++) {
                Unit unit = DebrisList.get(i);
                if (this.height == unit.height && unit != this) {
                    if (abs(this.XMap - unit.XMap) < 3 && abs(this.YMap - unit.YMap) < 3) {
                        this.UnitListCollision.add(unit);
                    }
                }
            }

            if (XMap < 0) {
                XMap = 0;
            } else if (this.XMap > xMap) {
                this.XMap = xMap;
            }
            if (YMap < 0) {
                YMap = 0;
            } else if (this.YMap > yMap) {
                this.YMap = yMap;
            }
            render_x_max = XMap + 3;
            render_x_min = XMap - 3;
            render_y_max = YMap + 3;
            render_y_min = YMap - 3;

            if (render_x_min < 0) {
                render_x_min = 0;
            }
            if (render_x_max > xMap) {
                render_x_max = xMap;
            }
            if (render_y_min < 0) {
                render_y_min = 0;
            }
            if (render_y_max > yMap) {
                render_y_max = yMap;
            }
        }

    }
    public void XYMapCordDebrisClient(){
        rectDebris.setBounds((int) this.x, (int) this.y, (int) this.corpus_width, (int) this.corpus_height);
        transformDebris = new AffineTransform();
        transformDebris.rotate(Math.toRadians(rotation_corpus),this.x+corpus_width_2,this.y+corpus_height_2);

        // Преобразование прямоугольников с учетом поворота
        this.area = new Area(rectDebris);
        this.area.transform(transformDebris);
        int xMaps = (int) (x* WidthBlockDivided)-1;
        int yMaps = (int) (y* WidthBlockDivided)-1;
        if(xMaps!= XMap || yMaps != YMap) {
            this.XMap = xMaps;
            this.YMap = yMaps;
            BulletCollisionSync(this);
            if (XMap < 0) {
                XMap = 0;
            } else if (this.XMap > xMap) {
                this.XMap = xMap;
            }
            if (YMap < 0) {
                YMap = 0;
            } else if (this.YMap > yMap) {
                this.YMap = yMap;
            }
            render_x_max = XMap + 3;
            render_x_min = XMap - 3;
            render_y_max = YMap + 3;
            render_y_min = YMap - 3;

            if (render_x_min < 0) {
                render_x_min = 0;
            }
            if (render_x_max > xMap) {
                render_x_max = xMap;
            }
            if (render_y_min < 0) {
                render_y_min = 0;
            }
            if (render_y_max > yMap) {
                render_y_max = yMap;
            }
        }

    }
    public int render_x_max,render_x_min,render_y_max,render_y_min;
    public int XMap,YMap;
    public void build_corpus(){
        for (int iy = render_y_min; iy < render_y_max; iy++) {
            for (int ix = render_x_min; ix < render_x_max; ix++) {
                if (BlockList2D.get(iy).get(ix).passability) {

                    if (rect_collision(this.area,BlockList2D.get(iy).get(ix).area)) {
                        if (this.speed > 2 || this.speed < -2) {
                            SoundPlay.soundPlay(x_rend,y_rend, BlockList2D.get(iy).get(ix).x_center,
                                    BlockList2D.get(iy).get(ix).y_center,3, ContentSound.break_wooden);
                        }
                        PhysicCollisionBuild(this,BlockList2D.get(iy).get(ix).area);
                        MethodCollision(BlockList2D.get(iy).get(ix).x_center
                                , BlockList2D.get(iy).get(ix).y_center);
                    }
                } else {
                    BlockList2D.get(iy).get(ix).objMap.Collision.collision(this, ix, iy);
                }
            }
        }
    }
    public void BuildingSoldat(){

        for (int iy = render_y_min; iy < render_y_max; iy++) {
            for (int ix = render_x_min; ix < render_x_max; ix++) {
                if (BlockList2D.get(iy).get(ix).passability) {

                    if (rect_collision(this.area, BlockList2D.get(iy).get(ix).area)) {
//                        if (this.speed > 2 || this.speed < -2) {
//                            SoundPlay.soundPlay(x_rend,y_rend, BlockList2D.get(iy).get(ix).x_center,
//                                    BlockList2D.get(iy).get(ix).y_center,3, ContentSound.break_wooden);
//                        }
                        //PhysicCollisionBuild(this,BlockList2D.get(iy).get(ix).area);
                        MethodCollision(BlockList2D.get(iy).get(ix).x_center
                                , BlockList2D.get(iy).get(ix).y_center);
                    }
                } else {
                    BlockList2D.get(iy).get(ix).objMap.Collision.collision(this, ix, iy);
                }
            }
        }
    }
    private void MethodCollision(Unit unit){
        //this.SpeedInertionX = 0;
        //this.SpeedInertionY = 0;

        if(SpeedMaxInertion-abs(SpeedInertionX)>0) {
            this.SpeedInertionX -= unit.SpeedInertionX * 0.5f;
        }
        if(SpeedMaxInertion-abs(SpeedInertionY)>0) {
            this.SpeedInertionY -= unit.SpeedInertionY * 0.5f;
        }
        if(unit.SpeedMaxInertion-abs(unit.SpeedInertionX)>0) {
            unit.SpeedInertionX -= this.SpeedInertionX * 0.5f;
        }
        if(unit.SpeedMaxInertion-abs(unit.SpeedInertionY)>0) {
            unit.SpeedInertionY -= this.SpeedInertionY * 0.5f;
        }
        this.speed *= -0.8f;
        unit.speed *= -0.8f;

        if(this.x< unit.x) {
            this.x -= 2f;
            unit.x += 2f;
            //this.SpeedInert += unit.speed*0.5f;
            //unit.SpeedInert += this.speed*0.5f;
            //this.RotationInert = unit.rotation_corpus;
            //unit.RotationInert = this.rotation_corpus;
        }
        else if(this.x> unit.x) {
            this.x += 2;
            unit.x -= 2;
            //this.SpeedInert += unit.speed*0.5f;
            //unit.SpeedInert += this.speed*0.5f;
            //this.RotationInert = unit.rotation_corpus;
            //unit.RotationInert = this.rotation_corpus;
        }
        if(this.y< unit.y) {
            this.y -= 2f;
            unit.y += 2f;
        }
        else if(this.y> unit.y) {
            this.y += 2f;
            unit.y -= 2f;
        }
    }
    public void MethodCollision(int x, int y){
        //this.SpeedInertionX = 0;
        //this.SpeedInertionY = 0;
        this.SpeedInertionX *= -0.45f;
        this.SpeedInertionY *= -0.45f;
        if(this.tower_x<x) {
            this.x -= 4f;
            this.speed *= -0.6f;
        }
        else if(this.tower_x>x) {
            this.x += 4f;
            this.speed *= -0.6f;
        }
        if(this.tower_y<y) {
            this.y -= 4f;
        }
        else if(this.tower_y>y) {
            this.y += 4f;
        }
    }

    public void move_debris(){
        if(speed != 0) {
            //this.x -= move.move_sin(this.speed, -this.rotation_corpus);
            //this.y -= move.move_cos(this.speed, -this.rotation_corpus);

            if (this.speed < -this.Acceleration) {
                this.speed += this.Acceleration;
            } else if (this.speed > this.Acceleration) {
                this.speed -= Acceleration;
            } else {
                speed = 0;
            }
            move_xy_transport();
        }
    }
    public void hill_bot(ArrayList<Unit> obj){
        for (Unit unit : obj) {
            if (sqrt(pow2(this.x - unit.x) + pow2(this.y - unit.y)) < 230 && unit.max_hp > unit.hp
                    && unit.team == this.team) {
                unit.hp += this.HillHp;
                unit.IndicatorHpInit();
                if(unit.hp >= unit.max_hp  && unit.crite_life){
                    unit.crite_life = false;
                }
            }
        }
    }
    public void bypass_hiller() {
        Object[] sp = detectionNearSupportTransport(this);
        Unit unit = (Unit) sp[0];
        if(unit != null) {
            AITransportSupport( unit, (Float)sp[1]);
        }
    }
    public void spawn_soldat(){
        this.time_spawn_soldat -= TimeGlobalBullet;
        if(this.time_spawn_soldat <= 0){
            this.time_spawn_soldat = this.time_spawn_soldat_max;
            Main.unitConf = true;
            Inventory inventory1 = new Inventory(new Item[3][4],1);
            inventory1.ItemAdd(IDListItem.get("AK74"));
            inventory1.ItemAdd(IDListItem.get("flamethrower"));
            R_LOCK.lock();
            try {
                switch (rand.rand(2)) {
                    case 0: {
                        Veteran.UnitAdd((int) this.x, (int) this.y, true, this.team,
                                RegisterControl.controllerSoldatBot, inventory1,new Inventory(new Item[1][1],1),0);
                        break;
                    }
                    case 1: {
                        Jaeger.UnitAdd((int) this.x, (int) this.y, true, this.team,
                                RegisterControl.controllerSoldatBot, inventory1,new Inventory(new Item[1][1],1),0);
                        break;
                    }
                    //case 3->{soldat.add(new soldat_(this.x,this.y));}
                }
            } finally {
                // 3. ОБЯЗАТЕЛЬНО отпускаем замок в finally
                KeyboardObj.ZoomConstTransport();
                R_LOCK.unlock();
            }
        }
    }
    public void SoldatRotateBot() {
        if (AngleTarget > 20 && this.rotation_corpus < -180) {
            AngleTarget = -270;
        } else if (AngleTarget < -160 && this.rotation_corpus > 0) {
            AngleTarget = 90;
        }
//        if (this.rotation_corpus > 91) {
//            this.rotation_corpus = -269;
//        } else if (this.rotation_corpus < -271) {
//            this.rotation_corpus = 89;
//        }
        if (AngleTarget > this.rotation_corpus) {
            //this.rotation_corpus += this.speed_rotation;
            //System.out.println(press_a);
            this.press_a = true;
        } else if (AngleTarget < this.rotation_corpus) {
            //System.out.println(press_a);
            this.press_d = true;
        }
    }
    public void SoldatMoveBot(){
        if(abs(AngleTarget-rotation_corpus)<20 & RadiusTarget<200){
            this.press_s = true;
        }
        else if(abs(AngleTarget-rotation_corpus)<20 & RadiusTarget>250){
            this.press_w = true;
        }
    }
    public void SoldatMovePathBot(){
        if(abs(AngleTarget-rotation_corpus)<20){
            this.press_w = true;
        }
    }
    public final void SoldatControl(){
        //this.time_sound_motor -= 1;
        if (this.press_w) {
            if (this.time_sound_motor < 0) {
                this.time_sound_motor = this.time_max_sound_motor;

            }
            if (this.SpeedUp > this.speed) {
                this.speed += this.Acceleration *TimeGlobalBullet;
            }
        }
        if (this.press_s) {
            if (this.time_sound_motor < 0) {
                this.time_sound_motor = this.time_max_sound_motor;
            }
            if(this.SpeedDown < this.speed) {
                this.speed -= this.Acceleration *TimeGlobalBullet;
            }

        }
        if (this.press_a){
            this.rotation_corpus += this.speed_rotation*TimeGlobalBullet;
        }
        if (this.press_d){
            this.rotation_corpus -= this.speed_rotation*TimeGlobalBullet;
        }

        if (this.speed > 0 && !this.press_w && !this.press_s) {
            this.speed -= this.slowing*TimeGlobalBullet;
            if (this.speed< Unit.speed_minimum){this.speed = 0;}
        } else if (this.speed < 0 && !this.press_w && !this.press_s) {
            this.speed += this.slowing*TimeGlobalBullet;
            if (this.speed> Unit.speed_minimum){this.speed = 0;}
        }
        move_xy_soldat();
        press_w = false;
        press_a = false;
        press_s = false;
        press_d = false;
    }
    public void AISoldatPath(Unit iEnemy){
        if (AIScan) {
            if (null != findIntersection(XMap,YMap, iEnemy.XMap, iEnemy.YMap)) {
                //path.clear();
                Ai.pathAIAStar(this,iEnemy);
                trigger_fire = false;
            } else {
                path.clear();
                trigger_fire = true;
            }
        }
        if(!path.isEmpty()) {
            RadiusTarget = (float) sqrt(pow2((tower_x - BlockList2D.get(path.get(0)[1]).get(path.get(0)[0]).x_center)) + pow2(tower_y - BlockList2D.get(path.get(0)[1]).get(path.get(0)[0]).y_center));
            AngleTarget = (float) ((atan2(tower_y - BlockList2D.get(path.get(0)[1]).get(path.get(0)[0]).y_center,tower_x - BlockList2D.get(path.get(0)[1]).get(path.get(0)[0]).x_center)/3.1415926535*180)-90);
            SoldatRotateBot();
            SoldatMovePathBot();
            if(RadiusTarget< 70){
                path.remove(0);
            }
        }
        else {
            RadiusTarget = (float) sqrt(pow2((x - iEnemy.tower_x)) + pow2(y - iEnemy.tower_y));
            AngleTarget = (float) ((atan2(y - iEnemy.tower_y,x - iEnemy.tower_x)*RP)-90);
            SoldatRotateBot();
            SoldatMoveBot();
        }
    }
    public boolean rect_bull(int x1,int y1,int width,int height,int x,int y,int size,float rotation){
        Rectangle2D rect1 = new Rectangle2D.Double(x1,y1,width,height);
        AffineTransform transform1 = new AffineTransform();
        transform1.rotate(Math.toRadians(-rotation), rect1.getCenterX(), rect1.getCenterY());
        Area area1 = new Area(rect1);
        area1.transform(transform1);

        Ellipse2D circle = new Ellipse2D.Double(x,y,size,size);

        return area1.intersects(circle.getBounds2D());
    }
    public boolean rect_bull(Area area1,int x,int y,int size){

        Ellipse2D circle = new Ellipse2D.Double(x,y,size,size);

        return area1.intersects(circle.getBounds2D());
    }
    public void all_action(){
        center_render();
        damage_temperature();
        InertionRotate();
        if (this.rotation_corpus > 91) {
            this.rotation_corpus = -268;
        }
        else if (this.rotation_corpus < -271) {
            this.rotation_corpus = 88;
        }
        //inertia_xy();
        functional.FunctionalIterationAnHost(this);
        control.ControllerIteration(this);
        EventClear.EventIteration(this);
    }
    public void all_action_client(){
        center_render();
        damage_temperature();
        InertionRotate();
        if (this.rotation_corpus > 91) {
            this.rotation_corpus = -268;
        }
        else if (this.rotation_corpus < -271) {
            this.rotation_corpus = 88;
        }
        //this.green_len = (float) this.hp /this.max_hp * Option.size_x_indicator;
        functional.FunctionalIterationClientAnHost(this);
        control.ControllerIterationClientAnHost(this);
        EventClear.EventIteration(this);

    }
    public void all_action_client_1(){
        center_render();
        this.IndicatorHpInit();
        functional.FunctionalIterationAnClient(this);
        control.ControllerIterationClientAnClient(this);
    }
    public void all_action_client_2(){
        center_render();
        this.IndicatorHpInit();
        functional.FunctionalIterationAnClient(this);
    }
    public void update(){

    }
    public void updateTower(){

    }
    protected void center_render(){
        float[]xy = RC.render_objZoom(this.x,this.y);
        this.x_rend = (int)xy[0];
        this.y_rend = (int)xy[1];
        xy = RC.render_objZoom(this.tower_x,this.tower_y);
        this.x_tower_rend = (int)xy[0];
        this.y_tower_rend = (int)xy[1];

    }
    public void center_renderTower(){
        float[]xy = RC.render_objZoom(this.tower_x,this.tower_y);
        this.x_tower_rend = (int)xy[0];
        this.y_tower_rend = (int)xy[1];

    }
}

