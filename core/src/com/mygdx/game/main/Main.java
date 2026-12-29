package com.mygdx.game.main;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.mygdx.game.Event.EventRegister;
import com.mygdx.game.FunctionalComponent.FunctionalBullet.FunctionalComponentBulletRegister;
import com.mygdx.game.Inventory.*;
import com.mygdx.game.Inventory.Equipment.EquipmentInterface;
import com.mygdx.game.Inventory.Shop.ShopInterface;
import com.mygdx.game.MapFunction.MapScan;
import com.mygdx.game.Network.*;
import com.mygdx.game.Parsing.*;
import com.mygdx.game.Shader.LightingMainSystem;
import com.mygdx.game.Sound.SoundRegister;
import com.mygdx.game.MenuInterface.button.ButoonTeam.CommandAllLoad;
import com.mygdx.game.Weather.WeatherMainSystem;
import com.mygdx.game.block.Block;
import com.mygdx.game.block.BlockMap;
import com.mygdx.game.build.*;
import com.mygdx.game.build.BuildingScan;
import com.mygdx.game.bull.Bullet;
import Data.DataImage;
import com.mygdx.game.bull.BulletRegister;
import com.mygdx.game.bull.Updater.UpdateRegister;
import com.mygdx.game.MenuInterface.InputWindow;
import com.mygdx.game.MenuInterface.MapAllLoad;
import com.mygdx.game.MenuInterface.button.*;
import com.mygdx.game.method.*;
import com.mygdx.game.object_map.MapObject;
import com.mygdx.game.object_map.VoidObject;
import com.mygdx.game.particle.*;
import com.mygdx.game.Sound.DataSound;
import com.mygdx.game.unit.*;
import com.mygdx.game.unit.CollisionUnit.CollisionMethodGlobal;
import com.mygdx.game.unit.Controller.RegisterController;
import com.mygdx.game.unit.Fire.FireRegister;
import com.mygdx.game.FunctionalComponent.FunctionalUnit.FunctionalComponentUnitRegister;
import com.mygdx.game.MenuInterface.button.ButtonTank.PlayerAllLoad;
import com.mygdx.game.unit.SpawnPlayer.PlayerSpawnData;
import com.mygdx.game.unit.SpawnPlayer.PlayerSpawnListData;
import com.mygdx.game.unit.moduleUnit.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import static com.mygdx.game.FunctionalComponent.FunctionalBuilding.FunctionalComponentBuildingRegister.FunctionalComponentBuildingRegisters;
import static com.mygdx.game.MapFunction.MapScan.MapSize;
import static com.mygdx.game.Shader.FlameShader.FlameShaderAdd;
import static com.mygdx.game.Shader.LiquidShader.LiquidShaderAdd;
import static com.mygdx.game.main.ActionGame.ActionGameCl;
import static com.mygdx.game.main.ActionGame.ActionGameH;
import static com.mygdx.game.main.ServerMain.nConnect;
import static com.mygdx.game.method.Keyboard.ClickEsc;
import static com.mygdx.game.method.Keyboard.ZoomMin;
import static com.mygdx.game.unit.SpawnPlayer.PlayerSpawnListData.PlayerSpawnCannonVoid;


public class Main extends ApplicationAdapter {
	public static ArrayList<Unit> UnitList = new ArrayList<>();
	public static ArrayList<Building> BuildingList = new ArrayList<>();
	public static ArrayList<Bullet> BulletList = new ArrayList<>();
	public static ArrayList<Bullet> BulletAddList = new ArrayList<>();
	public static ArrayList<Particle> FlameStaticList = new ArrayList<>();
	public static ArrayList<Button>ButtonList = new ArrayList<>();
	public static ArrayList<Particle> FlameList = new ArrayList<>();
	public static ArrayList<Particle> BangList = new ArrayList<>();
	public static ArrayList<Particle> FlameParticleList = new ArrayList<>();
	public static ArrayList<Particle> LiquidList = new ArrayList<>();
	public static ArrayList<Particle> FlameSpawnList = new ArrayList<>();
	public static ArrayList<Unit> DebrisList = new ArrayList<>();

	public static ArrayList<Object[]>RespawnList = new ArrayList<>();

	public static DataSound ContentSound;
	public static ArrayList<ArrayList<Block>> BlockList2D = new ArrayList<>();

	public static RenderCenter RC;
	public static DataImage ContentImage;
	public static SpriteBatch Batch;
	public static Keyboard KeyboardObj;
	public static int screenWidth;
	public static int screenHeight;
	public static float Zoom = 1,ZoomWindowX,ZoomWindowY;
	public static AI Ai;
	public static ActionGame ActionGameMain;
	public static boolean GameStart,unitConf;
	public static int FPS;
	public static boolean GameHost;
	public static int width_block_2,x_block,y_block,width_block= 70,quantity_width,quantity_height;
	public static int width_block_zoom= 70,height_block_zoom =70,width_block_render= 73,height_block_render =73;
	public static float radius_air_max = 150,radius_air_max_zoom,TimeGlobal,TimeGlobalBullet,WidthBlockDivided;
	public static ServerMain serverMain;
	public static ClientMain Main_client;
	public static Option Option;
	public static PacketServer PacketServer;
	public static MapObject VoidObj;
	public static com.mygdx.game.Network.PacketBuildingServer PacketBuildingServer;
	public static Packet_client PacketClient;
	public static float TickBlock,TickBlockMax = 600;
	public static BitmapFont font,font2,font3;
	public static byte ConfigMenu;
	public static InputWindow InputWindow;
	public static int xMap,yMap,xMap2,yMap2,i;
	public static EventRegister EventData;
	public static int IDClient;
	public static PlayerSpawnData SpawnPlayer;
	public static String SpawnIDPlayer;
	public static CycleTimeDay CycleDayNight;
	public static int flame_spawn_time,flame_spawn_time_max = 20;
	public static RegisterController RegisterControl;
	public static FunctionalComponentUnitRegister RegisterFunctionalComponent;
	public static CollisionMethodGlobal Collision;
	public static ArrayList<Unit> ClearUnitList = new ArrayList<>();
	public static ArrayList<Unit> ClearDebrisList = new ArrayList<>();
	public static ArrayList<PacketInventory> InventoryPack = new ArrayList<>();
	public static InventoryInterface inventoryMain;
	public static ShopInterface shopMain;
	public static EquipmentInterface equipmentMain;
	public static ArrayList<ItemPacket>ItemPackList = new ArrayList<>();
	public static LightingMainSystem LightSystem;
	public static RenderPrimitive Render;
	public static HashMap<Byte,Integer>TeamGlobal = new HashMap<>();
	public static ActionGame ActionGameTotal;
    public static int udpPort = 27950, tcpPort = 27950;

	public static final Lock R_LOCK = new ReentrantLock();
	public static int portConst = 0;
	public static int[] RespawnPoint;
	public static boolean ClientClearUnitConf;
	public static ArrayList<TransportPacket>ClientAddUnitList = new ArrayList<>();
	public static ArrayList<String[][]>InventoryClientAdd,EquipmentClientAdd;






	public Main(int x,int y,int FPS){
		screenWidth = x;
		screenHeight = y;
		Main.FPS = FPS;
		ZoomWindowX = (float) screenWidth /1920;
		ZoomWindowY = (float) screenHeight /1080;
	}
	public static void spawn_object(){
		//PlayerList.add(new PlayerCannonFlame(200,200, PlayerList,true));
		//SoldatList.add(new SoldatBull(1200,200, UnitList));
		MapScan.MapInput("Map/maps/MapBase.mapt");
		MapAllLoad.MapCount();
		//TrackSoldatT1.UnitAdd(2000,1200,true, (byte) 2,
				//RegisterControl.controllerBotSupport,new Inventory(new Item[3][4],1),new Inventory(new Item[3][4],1));
        //TrackSoldatT1.UnitAdd(1200,1200,true, (byte) 2,
				//RegisterControl.controllerBotSupport,new Inventory(new Item[3][4],1),new Inventory(new Item[1][1],1));

		//UnitList.add(new TrackSoldatT1(2700,2000,Main.UnitList,true,(byte)2));
	}
	public static void field(int width_field,int height_field){
        BlockList2D.clear();
		quantity_width = width_field;
		quantity_height = height_field;
		//System.out.println();
		//width_block*=1.24;
		//height_block*=1.24;

		x_block = width_block_2;
		y_block = 0;
		for(int i = 0;i<quantity_height;i++){
			BlockList2D.add(new ArrayList<>());
			y_block += width_block;
			x_block = 0;
			for(int i2 = 0;i2<quantity_width;i2++){
				x_block += width_block;
				BlockList2D.get(i).add(new BlockMap(x_block,y_block));


			}
		}
		for(int i = 0;i<quantity_height;i++){

			for(int i2 = 0;i2<quantity_width;i2++){
				BlockList2D.get(quantity_height-1).get(i2).passability= true;
				BlockList2D.get(0).get(i2).passability= true;

			}
			BlockList2D.get(i).get(0).passability= true;
			BlockList2D.get(i).get(quantity_width-1).passability= true;
		}
        xMap = width_field;
        yMap = height_field;
		xMap2 = width_field-1;
		yMap2 = height_field-1;
		//for()
		//width_block-= 1;
		//height_block-= 1;
//		quantity_width = (int)(screenWidth/width_block_air);
//		quantity_height = (int)(screenHeight/height_block_air);
//		y_block = -height_block_air;
//		for(int i = 0; i<quantity_height+1;i++){
//			AirList.add(new ArrayList<>());
//			y_block += height_block_air;
//			x_block = -width_block_air;
//			for(int i2 = 0; i2<quantity_width+1;i2++){
//				x_block += width_block_air;
//				AirList.get(i).add(new Air(x_block,y_block));
//
//			}
//		}
//		MapLighting = new boolean[quantity_height][quantity_width];
//		for(int i = 0;i<quantity_height;i++){
//			for(int i2 = 0;i2<quantity_width;i2++){
//				MapLighting[i][i2] = BlockList2D.get(i).get(i2).passability;
//			}
//		}

//
	}

	@Override final
	public void create () {
		width_block_2 = (int) (width_block*0.5F);
		WidthBlockDivided = 1f/width_block;
		//System.out.println(WidthBlockDivided+" sss");
//		Unit.time_max_sound_motor = 20;Unit.time_sound_motor = Unit.time_max_sound_motor;
		Unit.range_see=2000;Unit.range_see_2 = (int)(Unit.range_see*1.5);
		ContentImage = new DataImage();
		RegisterFunctionalComponent = new FunctionalComponentUnitRegister();
		FunctionalComponentBulletRegister.FunctionalComponentBulletRegisters();
		UpdateRegister.UpdateBulletRegisterCreate();
		LightSystem = new LightingMainSystem();
		LightSystem.setAmbientColor(new Color(0,0,0,1f));
		ContentSound = new DataSound();
		ParsBlock.Pars();
		SoundRegister.SoundAdd();
		FunctionalComponentBuildingRegisters();
		FireRegister.Create();
		BuildingScan.ScanGlobal();
		CorpusParser.ParsCorpus();
		EngineParser.ParsEngine();
		CannonParser.ParsCannon();
		TrackParser.ParsTrack();
//		float halfSize = 0.065f;
//		float[] vertices = {
//				-halfSize, -halfSize,
//				halfSize, -halfSize,
//				halfSize,  halfSize,
//
//				-halfSize, -halfSize,
//				halfSize,  halfSize,
//				-halfSize,  halfSize
//		};

		ParsGun.Pars();
		GunRegister.Create();
		ParserItem.Pars();
		ItemRegister.Create();
		VoidObj = new VoidObject();
		Collision = new CollisionMethodGlobal();
		inventoryMain = new InventoryInterface();
		Inventory shop = new Inventory(new Item[2][2],0);
		shopMain = new ShopInterface(shop);

		BulletRegister.BulletRegisterAdd();
		RegisterControl = new RegisterController();
        RegisterModuleTrack.Create();
		RegisterModuleEngine.Create();
		RegisterModuleCorpus.Create();
		RegisterModuleSoldat.Create();
		InventoryPack = new ArrayList<>();//new PacketInventory();
		CycleDayNight = new CycleTimeDay(10f,10f,5f,5f,0.9f,0.25f);
		PacketBuildingServer = new PacketBuildingServer();
		equipmentMain = new EquipmentInterface(new Inventory(new Item[2][2],1));
		Render = new RenderPrimitive();
//		Render.Mesh = new Mesh(
//				true,                  // статическая геометрия
//				6,                     // максимум вершин
//				0,                     // индексы не используются
//				new VertexAttribute(VertexAttributes.Usage.Position, 2, "a_position")
//		);
//		Render.Mesh.setVertices(vertices);




//		Render = new ShapeRenderer(128,LightSystem.shader);
//		Matrix4 u_projTrans = new Matrix4();
//		Render.setTransformMatrix(u_projTrans);
//		u_projTrans.setToOrtho2D(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());


		TeamGlobal.put((byte)0,0);
		TeamGlobal.put((byte)1,20);
		TeamGlobal.put((byte)2,0);
		TeamGlobal.put((byte)3,0);
		TeamGlobal.put((byte)4,0);
		RC = new RenderCenter(0,0);
		Batch = new SpriteBatch();
        WeatherMainSystem.WeatherMainSystemAdd();
        FlameShaderAdd();
        LiquidShaderAdd();
		CommandAllLoad.PlayerCount();

		font = TXTFont((int) (64*ZoomWindowX),"font/Base/BaseFont4.ttf");
		font2 = TXTFont((int) (16*ZoomWindowX),"font/Base/BaseFont.ttf");
		//font3 = TXTFont((int) (16*ZoomWindowX),"font/Base/BaseFont.ttf");
		InputWindow = new InputWindow();
		EventData = new EventRegister();
		PlayerSpawnListData.Create();
		KeyboardObj = new Keyboard();
		Keyboard.ZoomMaxMin();
		Main.Zoom = 1;
		Gdx.input.setInputProcessor(KeyboardObj);
		Option = new Option();
		Ai = new AI();
		UnitsParser.Pars();
		TransportRegister.Create();
		BuildRegister.Create();
        ObjectPars.Pars();
		//field(120, 120);
        MapSize("Map/maps/MapBase.mapt");
		spawn_object();
		ButtonList.add(new Play(100,600,400,120,"PLAY",(byte)0));
		ButtonList.add(new PlayHost(100,800,400,120,"HOST",(byte)1));
		ButtonList.add(new PlayClient(100,600,400,120,"CONNECT",(byte)1));
		ButtonList.add(new Cancel(100,400,400,120,"CANCEL",(byte)1));
		ButtonList.add(new Maps(100,400,400,120,"MAPS",(byte)0));
		ButtonList.add(new Exit(100,200,400,120,"Exit",(byte)0));
		ButtonList.add(new Cancel(100,400,400,120,"CANCEL",(byte)3));
		ButtonList.add(new Play2(100,600,400,120,"PLAYS",(byte)4));


		ButtonList.add(new ExitPlay(100,400,400,120,"ExitPlay",(byte)4));

		ButtonList.add(new Exit(100,200,400,120,"Exit",(byte)4));
		PlayerAllLoad.PlayerCount();
		ActionGameMain = com.mygdx.game.main.ActionGame.ActionMenu;
		xMap = Main.BlockList2D.get(0).size();
		yMap = Main.BlockList2D.size();
		SpawnPlayer = PlayerSpawnCannonVoid;
		//Render.begin(ShapeRenderer.ShapeType.Filled);
		//Render.setAutoShapeType(true);

		//viewport = new StretchViewport(ZoomWindowX, ZoomWindowY, camera);
		//viewport = new StretchViewport(ZoomWindowX, ZoomWindowY, camera);
		KeyboardObj.zoom_const();
        Keyboard.ZoomSpawnRippleWidth = screenWidth / ZoomMin;
        Keyboard.ZoomSpawnRippleHeight = screenHeight / ZoomMin;

		//IDList.get("Helicopter-2Z").UnitAdd(1500,1500,true,(byte)2,
				//RegisterControl.controllerHelicopter,new Inventory(new Item[4][4],1),new Inventory(new Item[4][4],1),0);
//		IDList.get("Pz-2M").UnitAdd(2000,700,true, (byte) 2,
//				RegisterControl.controllerBot,new Inventory(new Item[4][4],1),new Inventory(new Item[2][2],1),
//				0);
//		IDList.get("Pz-2M").UnitAdd(2000,800,true, (byte) 2,
//				RegisterControl.controllerBot,new Inventory(new Item[4][4],1),new Inventory(new Item[2][2],1),
//				0);
//		UnitList.get(UnitList.size()-1).hp = 20;

		//IDList.get("TrSolS1").UnitAdd(3000,900,true, (byte) 2,
		//		RegisterControl.controllerBotSupport,new Inventory(new Item[4][4],1),new Inventory(new Item[2][2],1),
		//		0);

//		IDList.get("Helicopter-2Z").UnitAdd(3000,900,true, (byte) 2,
//				RegisterControl.controllerHelicopter,new Inventory(new Item[4][4],1),new Inventory(new Item[2][2],1),
//				0);


		//IDList.get("Gb-1M").UnitAdd(2000,700,true, (byte) 2,
				//RegisterControl.controllerBot,new Inventory(new Item[4][4],1),new Inventory(new Item[2][2],1),0);
		//UnitList.get(0).crite_life = true;
		//UnitList.get(0).RotationInertion = 20;
//		IDList.get("TrRemR1").UnitAdd(1500,1500,true,(byte)2,
//				RegisterControl.controllerBotSupport,new Inventory(new Item[4][4],1),new Inventory(new Item[4][4],1));
	}
	public static BitmapFont TXTFont(int size,String fontPath){
		FreeTypeFontGenerator generator = new FreeTypeFontGenerator(Gdx.files.internal(fontPath));
		FreeTypeFontGenerator.FreeTypeFontParameter parameter = new FreeTypeFontGenerator.FreeTypeFontParameter();
		parameter.characters = FreeTypeFontGenerator.DEFAULT_CHARS;
		parameter.size = size;
		BitmapFont font = generator.generateFont(parameter);
		generator.dispose();
		return font;
	}
	@Override final
	public void render () {
        TimeGlobal+= Gdx.graphics.getDeltaTime();
        TimeGlobalBullet = TimeGlobal*50;
		//System.out.println(TeamGlobal.get((byte)1));
//		if(TimeGlobalBullet <0.1f){
//			TimeGlobalBullet = 0.3f;
//		}
		//System.out.println(Shop.Money);
        try {
            ActionGameMain.action();
        } catch (ExecutionException | InterruptedException e) {
            throw new RuntimeException(e);
        }
        TimeGlobal = 0;
		ClickEsc = false;
		//LightSystem.clearLights();
	}
	@Override final
	public void dispose () {
		ContentSound.dispose();
		DataImage.dispose();
		BlockList2D.clear();
		BuildingList.clear();
		FlameList.clear();
		FlameSpawnList.clear();
		LiquidList.clear();
		UnitList.clear();
		DebrisList.clear();
		FlameParticleList.clear();
		FlameStaticList.clear();
		ButtonList.clear();
		//KeyboardObj = null;
		//RC= null;
		Batch.dispose();
		Render.dispose();
		font.dispose();
		font2.dispose();
		if(ServerMain.Server != null) {
			ActionGameH.stopWorkers();
			try {
				ServerMain.Server.dispose();
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}
		if(ClientMain.Client != null) {
			ActionGameCl.stopWorkers();
			try {
				ClientMain.Client.dispose();
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}
        super.dispose();
		Gdx.app.exit();
		System.exit(0);
	}
}