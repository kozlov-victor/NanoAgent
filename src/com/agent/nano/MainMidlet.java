package com.agent.nano;

import com.agent.nano.app.IntroScene;
import com.agent.nano.ui.GameCanvas;

import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.TextBox;
import javax.microedition.lcdui.TextField;
import javax.microedition.midlet.MIDlet;
import java.io.IOException;

public class MainMidlet extends MIDlet {

    private GameCanvas gameCanvas;

    protected void startApp() {

        try {
            gameCanvas = new GameCanvas(new IntroScene());
//            TextBox textBox = new TextBox("Текст","", 512, TextField.ANY);
//            Command commandOk = new Command("Готово", Command.OK, 1); // 1 — пріоритет для впорядкування команд
            Display.getDisplay(this).setCurrent(gameCanvas);
            gameCanvas.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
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
