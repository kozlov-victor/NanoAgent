package com.agent.nano.app;

import com.agent.nano.RegularFont;
import com.agent.nano.ui.BaseScene;
import com.agent.nano.ui.BaseUIElement;
import com.agent.nano.ui.font.BaseFont;

import java.io.IOException;

public class IntroScene extends BaseScene {

    public IntroScene() throws IOException {
        BaseFont font = new RegularFont();
        IntroSceneLayout.populate(this, font);
        populateActiveControls();
        BaseUIElement.currentActiveElement = IntroSceneLayout.dismissButton;
    }

    protected void onAction(String action) {
        super.onAction(action);
        if ("dismissTestDialog".equals(action)) {
            IntroSceneLayout.modalContainer.removeControl(IntroSceneLayout.testDialogLayer);
            populateActiveControls();
            return;
        }
        IntroSceneLayout.infoText.setText(action);
    }
}
