package com.mygdx.game.main;
import com.badlogic.gdx.graphics.Color;
import com.esotericsoftware.kryonet.Client;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Objects;

import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import com.mygdx.game.Event.EventDeleteItemClient;
import com.mygdx.game.Event.EventTransferItemClient;
import com.mygdx.game.Event.EventUseClient;
import com.mygdx.game.Inventory.*;
import com.mygdx.game.Network.*;
import com.mygdx.game.block.Block;
import com.mygdx.game.Network.BuildPacket;
import com.mygdx.game.build.Building;
import com.mygdx.game.Network.PacketBuildingServer;
import com.mygdx.game.Network.BullPacket;
import com.mygdx.game.bull.Bullet;
import com.mygdx.game.method.CycleTimeDay;
import com.mygdx.game.Sound.SoundPlay;
import com.mygdx.game.object_map.ObjectMapAssets;
import com.mygdx.game.object_map.VoidObject;
import com.mygdx.game.unit.*;
import com.mygdx.game.unit.SpawnPlayer.*;

import static com.mygdx.game.Inventory.ItemObject.ItemList;
import static com.mygdx.game.Shader.LightingMainSystem.LightingRender;
import static com.mygdx.game.Sound.SoundRegister.SoundPack;
import static com.mygdx.game.build.BuildRegister.BuildingID;
import static com.mygdx.game.build.BuildRegister.PacketBuilding;
import static com.mygdx.game.bull.BulletRegister.IDBullet;
import static com.mygdx.game.bull.BulletRegister.PacketBull;
import static com.mygdx.game.main.Main.*;
import static com.mygdx.game.method.CycleTimeDay.lightGlobal;
import static com.mygdx.game.method.CycleTimeDay.lightTotal;
import static com.mygdx.game.method.pow2.pow2;
import static com.mygdx.game.object_map.MapObject.ObjectMapIDList;
import static com.mygdx.game.object_map.MapObject.PacketMapObjects;
import static com.mygdx.game.Inventory.Item.IDListItem;
import static com.mygdx.game.unit.TransportRegister.*;


public class ClientMain extends Listener {
    public static Client Client;
    public static String IP = "127.0.0.1";
    private int i;

    public void create() {
        System.out.println("Подключаемся к серверу");
        int writeBufferSize = 1024 * 1024;
        int objectBufferSize = 256 * 1024;
        Client = new Client(writeBufferSize, objectBufferSize);


        //Регистрируем пакет
        Client.getKryo().register(ItemPacket.class);
        Client.getKryo().register(String[][].class);
        Client.getKryo().register(String[].class);
        Client.getKryo().register(EventUseClient.class);
        Client.getKryo().register(EventDeleteItemClient.class);
        Client.getKryo().register(EventTransferItemClient.class);
        Client.getKryo().register(PacketInventory.class);
        Client.getKryo().register(PacketServer.class);
        Client.getKryo().register(Packet_client.class);
        Client.getKryo().register(TransportPacket.class);
        Client.getKryo().register(BullPacket.class);
        Client.getKryo().register(ArrayList.class);
        Client.getKryo().register(SoundPlay.class);
        Client.getKryo().register(DebrisPacket.class);
        Client.getKryo().register(UnitType.class);
//        Client.getKryo().register(Bang.class);
//        Client.getKryo().register(FlameSpawn.class);
//        Client.getKryo().register(Flame.class);
//        Client.getKryo().register(FlameParticle.class);
//        Client.getKryo().register(Acid.class);
//        Client.getKryo().register(Blood.class);
        //Client.getKryo().register(FlameStatic.class);
        Client.getKryo().register(BuildPacket.class);
        Client.getKryo().register(PacketBuildingServer.class);
        Client.getKryo().register(SoundPacket.class);



        Client.getKryo().register(PacketMapObject.class);
        Client.getKryo().register(ObjectMapAssets.class);

        Client.getKryo().register(PacketUnitUpdate.class);
        Client.getKryo().register(SpawnPlayerPack.class);
        Client.getKryo().register(ConnectPlayer.class);
        Client.getKryo().register(TowerPack.class);

        //Запускаем клиент
        Client.start();
        //Клиент начинает подключатся к серверу

        //Клиент подключается к серверу
        portConst = 0;
        SearchPort(tcpPort,udpPort);
        UnitList.clear();
        Client.addListener(Main.Main_client);
    }
    private void SearchPort(int tcpPort, int udpPort){
        System.out.println(tcpPort);
        try {
            Client.connect(5000, IP, tcpPort, udpPort);
        } catch (IOException e) {
            if(portConst>16){
                throw new RuntimeException(e);
            }
            portConst++;
            SearchPort(tcpPort+portConst, udpPort+portConst);
        }
    }

    @Override
    public void received(Connection c, Object p) {
        IDClient = c.getID();
        if (p instanceof PacketServer) {
            lightTotal = ((PacketServer) p).TotalLight;
            lightGlobal = (lightTotal-CycleTimeDay.lightFlame);
            CycleTimeDay.lightRealGlobal = lightGlobal*1.5f;
            CycleTimeDay.lightColorGlobal = lightGlobal*8f;

            LightSystem.setAmbientColor(new Color(0,0,0,lightTotal));
            LightSystem.setMinLightness(lightTotal);

            ArrayList<Integer> Money = ((PacketServer) p).Money;
            for (int i = 0;i < Money.size();i++) {
                TeamGlobal.replace((byte) i, Money.get(i));
            }

            PacketUnit = ((PacketServer) p).player;
            i = 0;
            if(UnitList.size()==PacketUnit.size()) {
                for (int i = 0; i < UnitList.size(); i++) {
                    Unit unit = UnitList.get(i);
                    TransportPacket packet = PacketUnit.get(i);

                    if (Objects.equals(packet.ID, unit.ID)) {
                        player_data(unit,packet);
                    }
                }
            }
//

            //}
            //else {
                //UnitCreate();
            //}

//            ItemPackList = ((PackerServer) p).item;
//            i = 0;
//            if(ItemPackList!= null){
//                ItemCreate();
//            }
//            if(ItemPackList.size()== ItemList.size()) {
//                for (ItemObject item : ItemList) {
//                    item_data(item);
//                    i++;
//                }
//            }
//            else {
//                ItemCreate();
//            }

//            ArrayList<PacketInventory> InventoryPack = ((PackerServer) p).inventory;
//            ArrayList<PacketInventory> InventoryPack2 = ((PackerServer) p).equipment;
//            for(i = 0;i<UnitList.size();i++) {
//                Unit unit = UnitList.get(i);
//                ItemSynchronization(unit.inventory,InventoryPack);
//                ItemSynchronization(unit.equipment,InventoryPack2);
//            }

            PacketDebris = ((PacketServer) p).debris;
            i = 0;

            if(DebrisList.size() == PacketDebris.size()) {
                for (int i = 0;i<DebrisList.size();i++) {
                    DebrisPacket packet = PacketDebris.get(i);
                    Unit debris = DebrisList.get(i);
                    if (Objects.equals(packet.UnitID, debris.ID)) {
                        debris_data(debris);
                        i++;
                    }
                    else {
                        DebrisList.clear();
                        for (int i2 = 0;i2<PacketDebris.size();i2++) {
                            DebrisPacket packetDebris = PacketDebris.get(i2);
                            Main_client.debris_create(packetDebris);
                            Main_client.debris_data_add(packetDebris);
                        }
                        KeyboardObj.ZoomConstTransport();
                        PacketServer.debrisConf = false;
                    }
                }
            }
            else {
                DebrisList.clear();
                for (int i = 0;i<PacketDebris.size();i++) {
                    DebrisPacket packetDebris = PacketDebris.get(i);
                    Main_client.debris_create(packetDebris);
                    Main_client.debris_data_add(packetDebris);
                }
                KeyboardObj.ZoomConstTransport();
                PacketServer.debrisConf = false;
            }
            SoundPack.addAll(((PacketServer) p).sound);


            //ItemPackList.clear();
            //PacketMapObjects.clear();
            //PacketUnit.clear();
            //PacketDebris.clear();
        } else if (p instanceof PacketBuildingServer) {
            PacketBuilding = ((PacketBuildingServer) p).BuildPack;
            BuildingList.clear();


            //LightSystem.lightsRender.clear();
            for (int i = 0; i < PacketBuilding.size(); i++) {
                Building_create(i, PacketBuilding.get(i).x - width_block,
                        PacketBuilding.get(i).y - Main.width_block,PacketBuilding.get(i).rotation);
            }
            ArrayList<ArrayList<PacketMapObject>> objMapList;
            objMapList = ((PacketBuildingServer) p).ObjectMapPack;
            for (int iy = 0; iy < objMapList.size(); iy++) {
                for (int ix = 0; ix < objMapList.get(iy).size(); ix++) {
                    //System.out.println(ix+" "+iy);
                    object_create(ix, iy, objMapList.get(iy).get(ix).objectAssets, objMapList.get(iy).get(ix).x,
                            objMapList.get(iy).get(ix).y);
                }
            }
            Block.passability_detected();
            ConnectPlayer connect = new ConnectPlayer();
            connect.IDPlayerConnect = IDClient;
            connect.conf = true;
            Client.sendTCP(connect);

        }
        else if (p instanceof PacketUnitUpdate) {
            PacketBull = ((PacketUnitUpdate) p).bull;
            if(PacketBull != null) {
                for (BullPacket pack : PacketBull) {
                    for (Object[] obj : IDBullet) {
                        if (pack.ID == (int) obj[1]) {
                            Bullet bullet = (Bullet) obj[0];
                            bullet.BulletAddClient(pack.x, pack.y, pack.rotation,
                                    pack.team, pack.height,  pack.speed,  pack.time);
                        }
                    }
                }
                return;
            }
            packetUnitUpdate = (PacketUnitUpdate)p;
            if(packetUnitUpdate.ConfMapObject){
                PacketMapObjects = packetUnitUpdate.packServer.mapObject;
                for (PacketMapObject packetMapObject : PacketMapObjects) {
                    LightSystem.lights.removeIf(light -> BlockList2D.get(packetMapObject.iy).get(packetMapObject.ix).objMap.light == light);

                    BlockList2D.get(packetMapObject.iy).get(packetMapObject.ix).objMap
                            = new VoidObject();
                    //KeyboardObj.zoom_const();
                }
                LightingRender();

            }
            //int idClient = ((PacketUnitUpdate) p).IDClient;


            R_LOCK.lock();
            try {
                ArrayList<String[][]> inventoryClient = ((PacketUnitUpdate) p).inventory;
                ArrayList<String[][]> equipmentClient = ((PacketUnitUpdate) p).equipment;
                if ((packetUnitUpdate.ConfUnit)
                && packetUnitUpdate.packServer != null) {
//                R_LOCK.lock();
//                try {
//                    Main_client.UnitCreate(packetUnitUpdate.packServer.player);
//                }
//                finally {
//                    R_LOCK.unlock();
//                }

                    InventoryClientAdd = inventoryClient;
                    EquipmentClientAdd = equipmentClient;
                    ClientClearUnitConf = true;
                    ClientAddUnitList = packetUnitUpdate.packServer.player;
                    //ClientAddDebrisList = packetUnitUpdate.packServer.debris;
                }
//            if(packetUnitUpdate.ConfDebris){
//                DebrisList.clear();
//                for (DebrisPacket packetDebris : PacketDebris) {
//                    Main_client.debris_create(packetDebris);
//                    Main_client.debris_data_add(packetDebris);
//                }
//                KeyboardObj.ZoomConstTransport();
//                PacketServer.debrisConf = false;
//                return;
//            }
            }
            finally {
                R_LOCK.unlock();
            }
            //System.out.println(packetUnitUpdate.ItemPack.size()+" "+packetUnitUpdate.ItemPack.get(0).ID);
            if(packetUnitUpdate.ConfItem) {
                //z++;
                //System.out.println("pack.ID"+z);
                //System.out.println(packetUnitUpdate.ItemPack.size()+" "+packetUnitUpdate.ItemPack.get(0).ID);
                ItemList.clear();
                for (ItemPacket pack : packetUnitUpdate.ItemPack) {
                    ItemList.add(new ItemObject(IDListItem.get(pack.ID), pack.x, pack.y));
                }
                if (IDClient == packetUnitUpdate.IDClient) {
                    //System.out.println("packhhtht");
                    RC.MainUnit.inventory
                            = new Inventory(packetUnitUpdate.inventoryClient);
                    //inventoryMain.inventory.inventoryStr = packetUnitUpdate.inventoryClient;
                    inventoryMain.inventory = RC.MainUnit.inventory;
                    inventoryMain.SlotGenerationClient();
                    //equipmentMain.SlotGenerationClient();
                }
            }
        }
    }
    private Inventory ItemSynchronization(Inventory inventory,String[][] pack,boolean inventoryConf){

         if (inventory == null) {
             inventory = new Inventory(new Item[pack.length][pack[0].length],1);
             //inventory.ItemClear();
         }
         inventory.inventoryStr = pack;
         for (int ix = 0; ix < pack.length; ix++) {
             for (int iy = 0; iy < pack[ix].length; iy++) {
                 if (pack[ix][iy] != null) {
                     inventory.ItemAdd(ix, iy, IDListItem.get(pack[ix][iy]));
                     if(inventoryConf){
                         inventoryMain.SlotInventory[ix][iy].item = inventory.InventorySlots[ix][iy];
                     }
                     else{
                         equipmentMain.SlotInventory[ix][iy].item = inventory.InventorySlots[ix][iy];
                     }


                 } else {
                     inventory.InventorySlots[ix]
                             [iy] = null;
                     if(inventoryConf){
                         inventoryMain.SlotInventory[ix][iy].item = null;
                     }
                     else{
                         equipmentMain.SlotInventory[ix][iy].item = null;
                     }
                 }
             }
         }

        return inventory;

    }
    //public static int si = 0;

    public void object_create(int ix, int iy, String assets, int x, int y) {
        try {
             if(!Objects.equals(assets, "")) {
                 ObjectMapIDList.get(assets).MapObjectAdd(ix, iy,(byte)0);
             }
             else {
                BlockList2D.get(iy).get(ix).objMap = VoidObj;
            }
        } catch (IndexOutOfBoundsException e) {
            e.printStackTrace();
        }
    }
    public void item_data(ItemObject item) {
        ItemPacket packet = ItemPackList.get(i);;
        item.x = packet.x;
        item.y = packet.y;
        //item.ID

    }


    public void player_data(Unit unit,TransportPacket packet) {
        unit.TypeUnit = packet.name;
        unit.x = packet.x;
        unit.y = packet.y;
        unit.rotation_corpus = packet.rotation_corpus;
        unit.hp = packet.hp;
        unit.max_hp = packet.max_hp;
        unit.team = packet.team;
        unit.speed = packet.speed;
        unit.press_a = packet.PressA;
        unit.press_d = packet.PressD;
        unit.host = packet.host;
        unit.nConnect = packet.IDClient;
        for (int i2 = 0; i2 < unit.TowerUnitList.size(); i2++) {
            Unit tower = unit.TowerUnitList.get(i2);
            //System.out.println(packet.rotation_tower_2.get(i2)+ " "+i2);
            tower.rotation_tower=packet.TowerList1.get(i2).rotationTower;
            tower.green_len_reload=packet.TowerList1.get(i2).reloadTower;

            //System.out.println(tower.reload);

            towerInit(packet.TowerList1.get(i2).TowerList1,
                    packet.TowerList1.get(i2).TowerList2,tower);
        }
        for(Unit Track : unit.TrackUnitList){
            Track.speed = packet.speed;
            if(unit.press_a) {
                switch (Track.Side){
                    case 0:
                        Track.speed +=unit.speedTrack;
                        break;
                    case 1:
                        Track.speed -= unit.speedTrack;
                        break;
                }
            }
            if(unit.press_d){
                switch (Track.Side){
                    case 0:
                        Track.speed -=unit.speedTrack;
                        break;
                    case 1:
                        Track.speed += unit.speedTrack;
                        break;
                }
            }
        }

    }
    private void towerInit(ArrayList<TowerPack> pack1, ArrayList<TowerPack> pack2, Unit transport){
        for(int i2 = 0; i2 < transport.TowerUnitList.size(); i2++){
            Unit tower = transport.TowerUnitList.get(i2);
            tower.rotation_tower=pack1.get(i2).rotationTower;
            tower.green_len_reload=pack1.get(i2).reloadTower;
            towerInit(pack1.get(i2).TowerList1,pack1.get(i2).TowerList2,tower);
        }
        for(int i2 = 0; i2 < transport.TrackUnitList.size(); i2++){
            Unit tower = transport.TrackUnitList.get(i2);
            tower.rotation_tower=pack2.get(i2).rotationTower;
            tower.green_len_reload=pack2.get(i2).reloadTower;
            towerInit(pack2.get(i2).TowerList1,pack2.get(i2).TowerList2,tower);
        }

    }

    public void UnitDataCreate(TransportPacket pack, Unit transport) {
        transport.TypeUnit = pack.name;
        transport.x = pack.x;
        transport.y = pack.y;
        transport.rotation_corpus = pack.rotation_corpus;
        transport.hp = pack.hp;
        transport.team = pack.team;
        transport.speed = pack.speed;
        transport.press_a = pack.PressA;
        transport.press_d = pack.PressD;
        transport.host = pack.host;
        transport.nConnect = pack.IDClient;
        for(int i2 = 0; i2 < transport.TowerUnitList.size(); i2++){
            Unit tower = transport.TowerUnitList.get(i2);
            tower.rotation_tower=pack.TowerList1.get(i2).rotationTower;
            tower.green_len_reload=pack.TowerList1.get(i2).reloadTower;
            towerInitAdd(pack.TowerList1.get(i2).TowerList1
                    ,pack.TowerList1.get(i2).TowerList2,tower);
        }
//        for(int i2 = 0; i2 < transport.TrackUnitList.size(); i2++){
//            transport.TrackUnitList.get(i2).rotation_tower=pack.TowerList1.get(i2).rotationTower;
//            transport.TrackUnitList.get(i2).reload=pack.TowerList1.get(i2).reloadTower;
//        }


//        for (int i2 = 0; i2 < transport.TowerUnitList.size(); i2++) {
//            transport.TowerUnitList.get(i2).rotation_tower=pack.rotation_tower_2.get(i2);
//            transport.TowerUnitList.get(i2).reload=pack.reloadTower.get(i2);
//        }

    }
    private void towerInitAdd(ArrayList<TowerPack> pack1, ArrayList<TowerPack> pack2, Unit transport){
        TowerPack pack;
        Unit tower;
        for(int i2 = 0; i2 < transport.TowerUnitList.size(); i2++){
            tower = transport.TowerUnitList.get(i2);
            pack = pack1.get(i2);
            tower.rotation_tower=pack.rotationTower;
            tower.green_len_reload=pack.reloadTower;
            towerInitAdd(pack.TowerList1,pack.TowerList2,tower);
        }
        for(int i2 = 0; i2 < transport.TrackUnitList.size(); i2++){
            tower = transport.TrackUnitList.get(i2);
            pack = pack2.get(i2);
            tower.rotation_tower=pack.rotationTower;
            tower.green_len_reload=pack.reloadTower;
            towerInitAdd(pack.TowerList1,pack.TowerList2,tower);
        }

    }
    public void debris_data(Unit debris) {
        DebrisPacket pack = PacketDebris.get(i);
        debris.ID = pack.UnitID;
        debris.x = pack.x;
        debris.y = pack.y;
        debris.rotation_corpus = pack.rotation;

    }

    public void debris_data_add(DebrisPacket packet) {
       // Unit unit = Unit.IDList.get(packet.UnitID);
        Unit debris = DebrisList.get(DebrisList.size()- 1);
        debris.ID = packet.UnitID;
        debris.x = packet.x;
        debris.y = packet.y;
        debris.rotation_corpus = packet.rotation;
    }


    public void Building_create(int i, int x, int y,int rotation) {
        if (PacketBuilding.get(i).ID != null) {
            for(Object[] obj :BuildingID){
                if(Objects.equals(obj[1], PacketBuilding.get(i).ID)){
                    Building build = (Building)obj[0];
//                    build.x = x;
//                    build.y = y;
                    switch (rotation){
                        case 0:
                            BuildingList.add(build.BuildingCreate(x,y,0));
                            break;
                            case 90:
                            BuildingList.add(build.BuildingCreate(x,y,1));
                            break;
                            case 180:
                            BuildingList.add(build.BuildingCreate(x,y,2));
                            break;
                            case 270:
                            BuildingList.add(build.BuildingCreate(x,y,3));
                    }
                }
            }
        }
    }

    public void debris_create(DebrisPacket debris){
        Unit unit = Unit.IDList.get(debris.UnitID);
        DebrisList.add(new UnitPattern(unit.CorpusUnit, debris.UnitID,debris.x,debris.y,debris.rotation,
                0,1,0,0,0,0));
    }

    public void UnitCreate(ArrayList<TransportPacket>PacketUnit) {
        UnitList.clear();
        Unit unitBuf;
        for (TransportPacket pack : PacketUnit) {
            unitBuf = Unit.IDList.get(pack.ID).UnitAdd(0,0,pack.host,pack.team);
            //R_LOCK.lock();
            //try {
                UnitList.add(unitBuf);
            //}
            //finally {
               // R_LOCK.unlock();
            //}
            unitBuf.control = RegisterControl.controllerBot;
            UnitDataCreate(pack,unitBuf);
//            if(){
//
//            }



            if (pack.PlayerConf) {
                unitBuf.control = RegisterControl.controllerPlayer;
                unitBuf.nConnect = pack.IDClient;
                if(unitBuf.nConnect == IDClient){
//                    if (unitBuf.inventory == null) {
//                        unitBuf.inventory = new Inventory(new Item[pack.inventory.length][pack.inventory[0].length],1);
//                        //inventory.ItemClear();
//                    }
//                    if (unitBuf.equipment == null) {
//                        unitBuf.equipment = new Inventory(new Item[pack.equipment.length][pack.equipment[0].length],1);
//                        //inventory.ItemClear();
//                    }
//                    inventoryMain.InventoryRefactor(unitBuf.inventory);
//                    equipmentMain.InventoryRefactor(unitBuf.equipment);
//                    inventoryMain.SlotGenerationClient();
//                    equipmentMain.SlotGenerationClient();
//
//                    unitBuf.inventory = ItemSynchronization(unitBuf.inventory, PacketUnit.get(i).inventory,true);
//                    unitBuf.equipment = ItemSynchronization(unitBuf.equipment, PacketUnit.get(i).equipment,false);

                    RC.MainUnit = unitBuf;
                }
//                if (pack.IDClient == IDClient){
//                    equipmentMain = new EquipmentInterface(UnitList.get(UnitList.size() - 1).equipment);
//                }
            }
            //i++;
        }
        KeyboardObj.ZoomConstTransport();
    }
    public void ItemCreate() {
        ItemList.clear();
        for (int i = 0;i< ItemPackList.size();i++) {
            ItemPacket pack = ItemPackList.get(i);
            ItemList.add(new ItemObject(IDListItem.get(pack.ID),pack.x,pack.y));
        }
        KeyboardObj.ZoomConstTransport();
    }

}

