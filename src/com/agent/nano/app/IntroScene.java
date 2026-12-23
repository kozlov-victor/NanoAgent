package com.agent.nano.app;

import com.agent.nano.RegularFont;
import com.agent.nano.ui.BaseScene;
import com.agent.nano.ui.font.BaseFont;

import java.io.IOException;

public class IntroScene extends BaseScene {

    public IntroScene() throws IOException {
        BaseFont font = new RegularFont();
        IntroSceneLayout.populate(this, font);
        populateActiveControls();
    }

    protected void onAction(String action) {
        super.onAction(action);
        IntroSceneLayout.infoText.setText(action);
    }
}
