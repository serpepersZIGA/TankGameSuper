package com.mygdx.game.Parsing;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.mygdx.game.unit.ClassUnit;
import com.mygdx.game.unit.UnitPattern;

import java.io.*;
import java.util.ArrayList;

public class UnitsParser {
    public static String Engine, Corpus, Soldat;
    public static ArrayList<String> Cannon;
    public static ArrayList<String> Track;
    public static int [][] TowerXY,TrackXY;
    public static int []Side;
    public static ClassUnit ClassUnit;
    public static int[] RotateBase;
    public static int height;
    public static int HillHp,Mass;

    public static void Pars() {
        FileHandle[] files = Gdx.files.internal("ContentGlobal/Unit").list();
        if (files.length == 0) {
            AddBuilding();
            files = Gdx.files.internal("ContentGlobal/Unit").list();
        }
        for (FileHandle file : files) {
            //System.out.println(file.path());
            try {
                JSON(file.path());

            } catch (IOException e) {
                throw new RuntimeException(e);
            }

            new UnitPattern(file.name().replace(".json", ""),
                    Corpus, Engine, Cannon,RotateBase, TowerXY,Track,TrackXY,Side,
                    ClassUnit, HillHp,height,Mass);


        }


    }


    public static void JSON(String JSON) throws IOException {
        FileHandle file = Gdx.files.internal(JSON);
        String TxT = file.readString();
        // Чтение JSON-файла и создание объекта Person
        ObjectMapper objectMapper = new ObjectMapper();

        buff obj = objectMapper.readValue(TxT, buff.class);
        Cannon = new ArrayList<>();
        Cannon.addAll(obj.Cannon);
        Track = new ArrayList<>();
        Track.addAll(obj.Track);
        Engine = obj.Engine;
        Corpus = obj.Corpus;
        RotateBase = obj.RotateBase;

        TrackXY = obj.TrackXY;
        TowerXY = obj.TowerXY;
        Side = obj.Side;
        Mass = obj.Mass;
        HillHp = obj.MedicConf;
        height = obj.Height;
        ClassUnit = Parser.ClassUnitParsing(obj.ClassUnit);
    }
    public static void AddBuilding(){
        new File("ContentGlobal").mkdirs();
        new File("ContentGlobal/Unit").mkdirs();
        File Pz2A = new File("ContentGlobal/Unit/Pz-2A.json");
        File Pz2AC = new File("ContentGlobal/Unit/Pz-2AC.json");
        File Pz2F = new File("ContentGlobal/Unit/Pz-2F.json");
        File Pz2M = new File("ContentGlobal/Unit/Pz-2M.json");
        File Helicopter2Z = new File("ContentGlobal/Unit/Helicopter-2Z.json");
        File Gb1M = new File("ContentGlobal/Unit/Gb-1M.json");
        File M1 = new File("ContentGlobal/Unit/M1.json");
        File TrackRemount = new File("ContentGlobal/Unit/TrRemR1.json");
        File TrackSoldat = new File("ContentGlobal/Unit/TrSolS1.json");
        String data = "{\n" +
                "  \"Engine\": \"V2A\",\n" +
                "  \"Corpus\": \"HelicopterCorpus1\",\n" +
                "  \"Cannon\": [\"Blade\",\"DP-27\",\"DP-27\"],\n" +
                "  \"TowerXY\": [[0,50],[25,50],[-25,50]],\n" +
                "\n" +
                "  \"Track\": [],\n" +
                "  \"Side\": [],\n" +
                "  \"RotateBase\": [0,0,0],\n" +
                "  \"TrackXY\": [],\n" +
                "  \"MedicConf\": 0,\n" +
                "  \"Height\": 2,\n" +
                "  \"Mass\": 50,\n" +
                "  \"ClassUnit\": \"Transport\"\n" +
                "}";

        Create(Helicopter2Z,data);

        data = "{\n" +
                "  \"Engine\": \"U1M\",\n" +
                "  \"Corpus\": \"CorpusM1\",\n" +
                "  \"Cannon\": [\"Kwk12ML\"],\n" +
                "  \"TowerXY\": [[0,8]],\n" +
                "\n" +
                "  \"Track\": [\"TrackM1\",\"TrackM1\"],\n" +
                "  \"Side\": [0,1],\n" +
                "  \"RotateBase\": [0],\n" +
                "  \"TrackXY\": [[-9,0],[9,0]],\n" +
                "  \"MedicConf\": 0,\n" +
                "  \"Height\": 1,\n" +
                "  \"Mass\": 12,\n" +
                "  \"ClassUnit\": \"Transport\"\n" +
                "}";

        Create(M1,data);

        data = "{\n" +
                "  \"Engine\": \"V2A\",\n" +
                "  \"Corpus\": \"At2E\",\n" +
                "  \"Cannon\": [\"Cabine\"],\n" +
                "  \"TowerXY\": [[0,-12]],\n" +
                "  \"RotateBase\": [90],\n" +
                "\n" +
                "  \"Track\": [\"TrackPz2\",\"TrackPz2\"],\n" +
                "  \"TrackXY\": [[-22,0],[22,0]],\n" +
                "  \"Side\": [0,1],\n" +
                "  \"MedicConf\": 0,\n" +
                "  \"Height\": 1,\n" +
                "  \"Mass\": 80,\n" +
                "  \"ClassUnit\": \"Transport\"\n" +
                "}";

        Create(Gb1M,data);
        data = "{\n" +
                "  \"Engine\": \"V2A\",\n" +
                "  \"Corpus\": \"Panzer1\",\n" +
                "  \"Cannon\": [\"Kwk12ML\",\"Flk4CL\",\"Kwk12M\"],\n" +
                "  \"TowerXY\": [[-10,50],[10,50],[1,18]],\n" +
                "  \"RotateBase\": [0,0,0],\n" +
                "\n" +
                "  \"Track\": [\"TrackPz2\",\"TrackPz2\"],\n" +
                "  \"Side\": [0,1],\n" +
                "  \"TrackXY\": [[-22,0],[22,0]],\n" +
                "  \"MedicConf\": 0,\n" +
                "  \"Height\": 1,\n" +
                "  \"Mass\": 50,\n" +
                "  \"ClassUnit\": \"Transport\"\n" +
                "}";

        Create(Pz2A,data);
        data = "{\n" +
                "  \"Engine\": \"V2A\",\n" +
                "  \"Corpus\": \"Panzer1\",\n" +
                "  \"Cannon\": [\"Ack2A\"],\n" +
                "  \"TowerXY\": [[1,18]],\n" +
                "  \"RotateBase\": [0],\n" +
                "\n" +
                "  \"Track\": [\"TrackPz2\",\"TrackPz2\"],\n" +
                "  \"Side\": [0,1],\n" +
                "  \"TrackXY\": [[-22,0],[22,0]],\n" +
                "  \"MedicConf\": 0,\n" +
                "  \"Height\": 1,\n" +
                "  \"Mass\": 50,\n" +
                "  \"ClassUnit\": \"Transport\"\n" +
                "}";
        Create(Pz2AC,data);
        data = "{\n" +
                "  \"Engine\": \"V2A\",\n" +
                "  \"Corpus\": \"Panzer1\",\n" +
                "  \"Cannon\": [\"Flk4CL\",\"Flk4CL\",\"Flk4C\"],\n" +
                "  \"TowerXY\": [[-10,50],[10,50],[1,18]],\n" +
                "  \"RotateBase\": [0,0,90],\n" +
                "\n" +
                "  \"Track\": [\"TrackPz2\",\"TrackPz2\"],\n" +
                "  \"Side\": [0,1],\n" +
                "  \"TrackXY\": [[-22,0],[22,0]],\n" +
                "  \"MedicConf\": 0,\n" +
                "  \"Height\": 1,\n" +
                "  \"Mass\": 50,\n" +
                "  \"ClassUnit\": \"Transport\"\n" +
                "}";
        Create(Pz2F,data);
        data = "{\n" +
                "  \"Engine\": \"V2A\",\n" +
                "  \"Corpus\": \"Panzer1\",\n" +
                "  \"Cannon\": [\"Kwk12M\"],\n" +
                "  \"TowerXY\": [[1,18]],\n" +
                "\n" +
                "  \"Track\": [\"TrackPz2\",\"TrackPz2\"],\n" +
                "  \"Side\": [0,1],\n" +
                "  \"RotateBase\": [0],\n" +
                "  \"TrackXY\": [[-22,0],[22,0]],\n" +
                "  \"MedicConf\": 0,\n" +
                "  \"Height\": 1,\n" +
                "  \"Mass\": 50,\n" +
                "  \"ClassUnit\": \"Transport\"\n" +
                "}";
        Create(Pz2M,data);



        data = "{\n" +
                "  \"Engine\": \"V2A\",\n" +
                "  \"Corpus\": \"CorpusRemountTrackR1\",\n" +
                "  \"Cannon\": [],\n" +
                "  \"TowerXY\": [],\n" +
                "\n" +
                "  \"Track\": [],\n" +
                "  \"Side\": [],\n" +
                "  \"RotateBase\": [],\n" +
                "  \"TrackXY\": [],\n" +
                "  \"MedicConf\": 3,\n" +
                "  \"Height\": 1,\n" +
                "  \"Mass\": 10,\n" +
                "  \"ClassUnit\": \"SupportTransport\"\n" +
                "}";
        Create(TrackRemount,data);
        data = "{\n" +
                "  \"Engine\": \"V2A\",\n" +
                "  \"Corpus\": \"CorpusSoldatTrackS1\",\n" +
                "  \"Cannon\": [],\n" +
                "  \"TowerXY\": [],\n" +
                "\n" +
                "  \"Track\": [],\n" +
                "  \"Side\": [],\n" +
                "  \"RotateBase\": [],\n" +
                "  \"TrackXY\": [],\n" +
                "  \"MedicConf\": 0,\n" +
                "  \"Height\": 1,\n" +
                "  \"Mass\": 10,\n" +
                "  \"ClassUnit\": \"Transport\"\n" +
                "}";
        Create(TrackSoldat,data);


    }
    private static void Create(File file, String str){
        try {
            file.createNewFile();
        } catch (IOException ignored) {
        }
        try {
            PrintWriter out = new PrintWriter(file);
            out.println(str);
            out.close();
        } catch (IOException ignored) {
        }

    }


}
