package com.mygdx.game.Inventory;

import Data.DataImage;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.mygdx.game.Event.EventGame;
import com.mygdx.game.method.RenderMethod;
import com.mygdx.game.unit.Unit;

import static Data.DataImage.TextureAtl;
import static com.mygdx.game.Inventory.Item.IDListItem;
import static com.mygdx.game.main.Main.*;
import static com.mygdx.game.method.Keyboard.MouseX;
import static com.mygdx.game.method.Keyboard.MouseY;

public class InventoryInterface {
    public boolean InventoryType = false;
    public boolean InventoryConf = false;
    public boolean InventoryConfMoving = false;
    public int XCol,YCol,XColUs,YColUs,XCol2,YCol2;
    public int XInterface,YInterface,WidthWindow,HeightWindow,x,y;
    public static int XSlots = 85,YSlots = 85,Table = 50;
    public static String frame = "frameSlot";
    public String TableTxT = "frameSlot";
    public int XTable,YTable;
    public static String frameInventory = "InventoryBackground";
    public Slot[][]SlotInventory;
    public static SlotBuffer SlotBuffer;
    public static Slot slotBuf;
    public static Sprite frameImage,frameInventoryImage;
    public Inventory inventory;
    public static byte Team;
    public static WindowName WindowName = new WindowName();
    public InventoryInterface(Inventory inventory){
        InventoryType = false;
        XInterface = inventory.InventorySlots.length;
        YInterface = inventory.InventorySlots[0].length;
        this.inventory = inventory;
        SlotInventory = new Slot[XInterface][YInterface];
        frameImage = DataImage.getSprite(frame);
        frameInventoryImage = DataImage.getSprite(frameInventory);
        this.x = 200;this.y = 200;
        TableTxT = "Inventory";
        //XSlots = 60;
        //YSlots = 60;
        WidthWindow = XSlots*XInterface;
        HeightWindow = YSlots*YInterface+Table;
        TableSize();



        //if(XSlots>YSlots){XSlots=YSlots;}
        //else if(XSlots<YSlots){YSlots = XSlots;}
        SlotGeneration();
    }
    protected void TableSize(){
        XTable = (int) (WidthWindow*0.5f-TableTxT.length()*6);
        YTable = (int) (HeightWindow - Table*0.5f)+5;
    }
    public void InventoryRefactor(Inventory inventory){
        XInterface = inventory.InventorySlots.length;
        YInterface = inventory.InventorySlots[0].length;
        this.inventory = inventory;
        SlotInventory = new Slot[XInterface][YInterface];
        this.x = 200;this.y = 500;
        WidthWindow = 600;
        HeightWindow = 350;
        XSlots = 600/XInterface;
        YSlots = 350/YInterface;
        if(XSlots>YSlots){XSlots=YSlots;}
        else if(XSlots<YSlots){YSlots = XSlots;}
    }
    public InventoryInterface(){
        SlotInventory = new Slot[0][0];
        this.x = 200;this.y = 1000;
        WidthWindow = 600;
        HeightWindow = 350;
    }
    public void SlotGeneration(){
        for(int ix = 0;ix<inventory.InventorySlots.length;ix++){
            for(int iy = 0;iy<inventory.InventorySlots[ix].length;iy++){
                SlotInventory[ix][iy] = new Slot(XSlots*ix,YSlots*iy,XSlots,YSlots,ix,iy);
                Slot slot = SlotInventory[ix][iy];
                slot.item = inventory.InventorySlots[ix][iy];
            }
        }
    }
    public void SlotGenerationClient(){
        SlotInventory = new Slot[inventory.inventoryStr.length][inventory.inventoryStr[0].length];
        for(int ix = 0;ix<inventory.inventoryStr.length;ix++){
            for(int iy = 0;iy<inventory.inventoryStr[ix].length;iy++){
                SlotInventory[ix][iy] = new Slot(XSlots*ix,YSlots*iy,XSlots,YSlots,ix,iy);
                Slot slot = SlotInventory[ix][iy];
                slot.item = IDListItem.get(inventory.inventoryStr[ix][iy]);
            }
        }
    }
    public void InventoryIteration(){
        if(InventoryConf & RC.MainUnit != null) {
            int ix = 0;
            int iy = 0;
            RenderMethod.transorm_img(this.x, this.y, this.WidthWindow, this.HeightWindow,
                    frameInventoryImage);
            for (Slot[] slotX : SlotInventory) {
                for (Slot slot : slotX) {
                    RenderMethod.transorm_img(slot.x+x, slot.y+y, slot.width,
                            slot.height, frameImage);
                    if(inventory.InventorySlots[ix][iy] != null & slotBuf !=slot) {
                        RenderMethod.transorm_img(slot.x + x, slot.y + y, slot.width, slot.height,
                                inventory.InventorySlots[ix][iy].ImageItem);
                    }
                    if(slot.item != null) {
                        WindowName.MouseCursorHover(slot.x + this.x, slot.y + this.y, slot);
                    }
                    iy++;
                }
                ix++;
                iy = 0;
            }
            if(InventoryConfMoving){
                x = MouseX-XCol;
                y = MouseY-YCol;
            }
            if(WindowName.conf){
                WindowName.RenderWindow();
            }
            WindowName.conf = false;
            RenderTable();
        }
    }
    public void RenderTable(){
        font2.setColor(0.8f,0.7f,0.15f,1f);
        font2.draw(Batch,this.TableTxT,this.x+XTable,this.y+YTable);
    }
    public void InventoryIterationClient(){
        if(InventoryConf & RC.MainUnit != null) {
            int ix = 0;
            int iy = 0;
            RenderMethod.transorm_img(this.x, this.y, this.WidthWindow,
                    this.HeightWindow,frameInventoryImage);
            for (Slot[] slotX : SlotInventory) {
                for (Slot slot : slotX) {
                    RenderMethod.transorm_img(slot.x+x, slot.y+y, slot.width, slot.height,
                            frameImage);
                    if(inventory.InventorySlots[ix][iy] != null & slotBuf !=slot) {
                        RenderMethod.transorm_img(slot.x + x, slot.y + y,
                                slot.width, slot.height,inventory.InventorySlots[ix][iy].ImageItem);
                    }
                    if(slot.item != null) {
                        WindowName.MouseCursorHover(slot.x + this.x, slot.y + this.y, slot);
                    }

                    iy++;
                }
                ix++;
                iy = 0;
            }
            if(InventoryConfMoving){
                x = MouseX-XCol;
                y = MouseY-YCol;
            }
            if(WindowName.conf){
                WindowName.RenderWindow();
            }
            WindowName.conf = false;
            RenderTable();
        }
    }
    public boolean CollisionMouseInvert(){
        XCol = MouseX-this.x;
        YCol = MouseY-this.y;
        return YCol < HeightWindow & YCol > 0 & XCol<WidthWindow &XCol> 0;
        //return false;
    }
    public void CollisionMouseItem(){
        int ix = 0;
        int iy = 0;
        for(Slot[] SlotLine : SlotInventory){
            for(Slot Slot : SlotLine) {
                XCol2 = MouseX-(Slot.x+this.x);
                YCol2 = MouseY-(Slot.y+this.y);
                if(YCol2 < Slot.height & YCol2 > 0 & XCol2<Slot.width &XCol2> 0){
                    if(SlotInventory[ix][iy].item!= null) {
                        Slot.item = SlotInventory[ix][iy].item;
                        slotBuf = Slot;
                        SlotBuffer = new SlotBuffer(Slot, XCol2, YCol2, Slot.width, Slot.height, ix, iy,this);
                    }
                    return;
                }
                iy++;
            }
            ix++;
            iy = 0;

        }
    }
    public void InventoryUs(Unit unit){
        int ix = 0;
        int iy = 0;
        for (Slot[] slots : SlotInventory) {
            for (Slot slot : slots) {

                XColUs = MouseX - (this.x + slot.x);
                YColUs = MouseY - (this.y + slot.y);
                if (YColUs < slot.height & YColUs > 0 & XColUs < slot.width & XColUs > 0) {
                    if (slot.item != null) {
                        if(slot.item.Use(unit)){
                            inventory.InventorySlots[ix][iy]= null;
                            SlotInventory[ix][iy].item= null;
                        }
                    }
                    return;
                }
                iy++;
                //return false;
            }
            iy = 0;
            ix++;
        }
    }
    public void InventoryUsClient(Unit unit){
        int ix = 0;
        int iy = 0;
        for (Slot[] slots : SlotInventory) {
            for (Slot slot : slots) {
                XColUs = MouseX - (this.x + slot.x);
                YColUs = MouseY - (this.y + slot.y);
                if (YColUs < slot.height & YColUs > 0 & XColUs < slot.width & XColUs > 0) {
                    if (slot.item != null) {
                        for (int i = 0; i < UnitList.size(); i++) {
                            if(unit == UnitList.get(i)) {
                                EventGame.EventGameClient(slot.item.ID, i, ix, iy, this.InventoryType);
                                if(slot.item.Use(unit)) {
                                    unit.inventory.InventorySlots[ix][iy]= null;
                                    unit.inventory.inventoryStr[ix][iy] = null;

                                    inventory.InventorySlots[ix][iy]= null;
                                    inventory.inventoryStr[ix][iy] = null;
                                    SlotInventory[ix][iy].item = null;
                                }
                                return;
                            }
                            //System.out.println(ix+" "+iy);
                       }
                    }
                    return;
                }
                iy++;
                //return false;
            }
            iy = 0;
            ix++;
        }

    }
}
