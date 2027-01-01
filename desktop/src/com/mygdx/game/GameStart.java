package com.mygdx.game;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.io.*;
import java.net.URISyntaxException;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.tools.texturepacker.TexturePacker;
import com.mygdx.game.main.Main;


// Please note that on macOS your application needs to be started with the -XstartOnFirstThread JVM argument
public class GameStart {
	public static Lwjgl3ApplicationConfiguration config;
	public static int WidthWindow,HeightWindow,Monitor;
	public static void main (String[] arg) throws URISyntaxException {
		TexturePacker.Settings s = new TexturePacker.Settings();
		s.flattenPaths = true;
		s.useIndexes = false;
		s.maxWidth = 2048;
		s.maxHeight = 2048;
		s.pot = true;
		s.paddingX = 2;
		s.paddingY = 2;
		s.filterMin = Texture.TextureFilter.Linear;
		s.filterMag = Texture.TextureFilter.Linear;
		s.duplicatePadding = true;

		File jarDir = new File(GameStart.class.getProtectionDomain()
				.getCodeSource().getLocation().toURI()).getParentFile();
		File inputDir = new File(jarDir, "assets/image");
		File outputDir = new File(jarDir, "assets/atlas");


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
