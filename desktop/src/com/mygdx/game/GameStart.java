package com.mygdx.game;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.io.*;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.mygdx.game.main.Main;


// Please note that on macOS your application needs to be started with the -XstartOnFirstThread JVM argument
public class GameStart {
	public static Lwjgl3ApplicationConfiguration config;
	public static int WidthWindow,HeightWindow,Monitor;
	public static void main (String[] arg) {
        String renderer = System.getProperty("tank.renderer", "opengl");
        boolean benchmark = false;
        for (String option : arg) {
            if (option.startsWith("--renderer=")) renderer = option.substring("--renderer=".length());
            if ("--benchmark".equals(option)) benchmark = true;
        }
        boolean vulkan = "vulkan".equalsIgnoreCase(renderer);
        if (!vulkan && !"opengl".equalsIgnoreCase(renderer))
            throw new IllegalArgumentException("Expected --renderer=opengl or --renderer=vulkan");
        if (benchmark) {
            FrameBenchmark.launch(vulkan ? new VulkanDriver() : null);
            return;
        }
        config = new Lwjgl3ApplicationConfiguration();
        config.setOpenGLEmulation(Lwjgl3ApplicationConfiguration.GLEmulation.GL30, 3, 0);
		//WindowSize("WindowSize/SizeWindow.txt");

		GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
		GraphicsDevice[] devices = ge.getScreenDevices();
		WindowSize("WindowSize/NumberMonitor.txt");
		GraphicsConfiguration gc = devices[Monitor].getDefaultConfiguration();
		Rectangle bounds = gc.getBounds(); // logical pixels / user space
		AffineTransform tx = gc.getDefaultTransform(); // maps user->device
		double scaleX = tx.getScaleX();
		double scaleY = tx.getScaleY();

		WidthWindow = (int) Math.round(bounds.getWidth() * scaleX);
		HeightWindow = (int) Math.round(bounds.getHeight() * scaleY)-100;

		config.setWindowedMode(WidthWindow,HeightWindow);
		config.useVsync(true);
		config.setForegroundFPS(120);
		config.setTitle("Game");
		config.setWindowIcon("lips.png");
		new Lwjgl3Application(new GameRenderer(new Main(WidthWindow,HeightWindow,120), vulkan), config);

	}
	private static void WindowSize(String path){

		StringBuilder result = new StringBuilder();
		try (BufferedReader br = new BufferedReader(new FileReader(path))) {
			result.append(br.readLine());

		} catch (IOException e) {
			e.printStackTrace();
			bb(path);
			try {
				BufferedReader br = new BufferedReader(new FileReader(path));
				result.append(br.readLine());
			} catch (IOException ignored) {
			}
		}
		String TxT = result.toString();
		String TotalTxT = "";
		for (int i = 0; i < TxT.length(); i++) {
			char c = TxT.charAt(i);

			if(c == ';'){
				Monitor = Integer.parseInt(TotalTxT);
				return;
			}
			else if(c == ' '|| c == '\n'){

			}
			else{
				TotalTxT = TotalTxT + c;
			}


		}

	}
	public static void bb(String path){
		new File("WindowSize").mkdirs();
		File myFile = new File(path);
		try {
			myFile.createNewFile();
		} catch (IOException ignored) {
		}
		String data = "0;";
		//Path file = Paths.get(path);
		try {
			PrintWriter out = new PrintWriter(path);
			out.println(data);
			out.close();
		} catch (IOException ignored) {
		}
	}
}
