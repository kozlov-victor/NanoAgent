package com.example.app;

import javax.microedition.lcdui.Display;
import javax.microedition.midlet.MIDlet;

public class MainMIDlet extends MIDlet {

    private GameCanvas gameCanvas;

    protected void startApp() {

        float f = 1f;
        System.out.println("---------------------------");
        System.out.println("---------------------------");
        System.out.println("---------------------------");
        System.out.println("---------------------------");
        System.out.println("---------------------------");
        System.out.println("startApp()" + f);

        gameCanvas = new GameCanvas();
        Display.getDisplay(this).setCurrent(gameCanvas);
        gameCanvas.start();
        HttpTest.start();
    }

    protected void pauseApp() {
        if (gameCanvas != null) {
            gameCanvas.stop();
        }
    }

    protected void destroyApp(boolean unconditional) {
        if (gameCanvas != null) {
            gameCanvas.stop();
        }
    }

}
