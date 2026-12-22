package com.agent.nano.ui.control;

import com.agent.nano.ui.Color;
import com.agent.nano.ui.font.BaseFont;

public class Button extends TextLabel {

    public Button(BaseFont font, String text) {
        super(font, text);
        setPadding(3);
        bgColor = new Color().setRGB(244,0,0);
        borderColor = new Color().setRGB(30, 244, 0);
    }
}
