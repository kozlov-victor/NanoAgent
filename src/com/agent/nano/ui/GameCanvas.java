package com.agent.nano.ui;

import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Graphics;

public class GameCanvas extends Canvas implements Runnable {

    private Thread gameThread;
    private boolean running;
    private BaseScene scene;

    public GameCanvas(BaseScene scene) {
        setFullScreenMode(true);
        setScene(scene);
    }

    public void setScene(BaseScene scene) {
        this.scene = scene;
    }

    public void start() {
        running = true;
        gameThread = new Thread(this);
        gameThread.start();
    }

    public void stop() {
        running = false;
    }

    public void run() {
        int targetFps = 30;
        int targetTimePerFrame = 1000 / targetFps;
        while (running) {
            long started = System.currentTimeMillis();
            update();
            repaint();
            long current = System.currentTimeMillis();
            long delta = current - started;
            long timeToSleep = targetTimePerFrame - delta;
            if (timeToSleep < 0) continue;
            try {
                Thread.sleep(timeToSleep);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    private void update() {

    }

    protected void paint(Graphics g) {
        g.setColor(20, 20, 40);
        g.fillRect(0, 0, getWidth(), getHeight());
        scene.render(g);
    }

    protected void keyPressed(int keyCode) {
        super.keyPressed(keyCode);
        int gameAction = getGameAction(keyCode);
        scene.onKeyPressed(gameAction);
    }
}