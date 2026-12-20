package com.example.app;

import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Graphics;

public class GameCanvas extends Canvas implements Runnable {

    private Thread gameThread;
    private boolean running;

    private int x = 0;

    public GameCanvas() {
        setFullScreenMode(true);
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
        while (running) {
            update();
            repaint();

            try {
                Thread.sleep(33); // приблизно 30 FPS
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    private void update() {
        x++;

        if (x > getWidth()) {
            x = -getWidth();
        }
    }

    protected void paint(Graphics g) {
        g.setColor(20, 20, 40);
        g.fillRect(0, 0, getWidth(), getHeight());

        g.setColor(0, 255, 100);
        g.fillRect(x, 40, 50, 50);

        g.setColor(255, 255, 255);
        g.drawString(
                "Hello from Java 8",
                5, 5,
                Graphics.TOP | Graphics.LEFT
        );
    }
}