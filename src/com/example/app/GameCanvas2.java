
package com.example.app;

import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Graphics;

public class GameCanvas2 extends Canvas implements Runnable {

    private Thread gameThread;
    private volatile boolean running;

    private int width;
    private int height;

    private int[] pixels;

    // Таблиця синусів
    private int[] sinTable = new int[256];

    // Палітра кольорів
    private int[] palette = new int[256];

    private int time = 0;

    public GameCanvas2() {
        setFullScreenMode(true);

        width = getWidth();
        height = getHeight();

        pixels = new int[width * height];

        initTables();
    }

    private void initTables() {

        // Попередньо обчислюємо синуси
        for (int i = 0; i < 256; i++) {
            double angle = i * Math.PI * 2 / 256.0;

            sinTable[i] = (int)(
                128 + 127 * Math.sin(angle)
            );
        }

        // Створюємо кольорову палітру
        for (int i = 0; i < 256; i++) {

            int r = sinTable[i];
            int g = sinTable[(i + 85) & 255];
            int b = sinTable[(i + 170) & 255];

            palette[i] =
                0xFF000000 |
                (r << 16) |
                (g << 8) |
                b;
        }
    }

    public void start() {
        if (gameThread != null && gameThread.isAlive()) {
            return;
        }

        running = true;

        gameThread = new Thread(this);
        gameThread.start();
    }

    public void stop() {
        running = false;
    }

    public void run() {

        while (running) {

            updateEffect();

            repaint();
            serviceRepaints();

            try {
                Thread.sleep(50); // приблизно 20 FPS
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    private void updateEffect() {

        int offset = 0;

        for (int y = 0; y < height; y++) {

            int sy = (y * 3 + time) & 255;
            int sy2 = (y * 5 - time * 2) & 255;

            for (int x = 0; x < width; x++) {

                int sx = (x * 3 + time * 2) & 255;
                int sx2 = (x * 4 - time) & 255;

                // Чотири хвилі накладаються одна на одну
                int value =
                    sinTable[sx] +
                    sinTable[sy] +
                    sinTable[sx2 + sy2 & 255] +
                    sinTable[sx2 - sy2 & 255];

                // Отримуємо індекс палітри
                int colorIndex = (value >> 2) & 255;

                pixels[offset++] = palette[colorIndex];
            }
        }

        time += 2;
    }

    protected void paint(Graphics g) {

        // Виводимо весь framebuffer одним викликом
        g.drawRGB(
            pixels,
            0,
            width,
            0,
            0,
            width,
            height,
            false
        );
    }
}
