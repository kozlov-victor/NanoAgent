package com.agent.nano.app;

import com.agent.nano.RegularFont;
import com.agent.nano.ui.BaseScene;
import com.agent.nano.ui.BaseUIElement;
import com.agent.nano.ui.font.BaseFont;

import java.io.IOException;

public class IntroScene extends BaseScene {

    private BaseUIElement currentActiveControl;

    public IntroScene() throws IOException {
        BaseFont font = new RegularFont();
        IntroSceneLayout.populate(this, font);
        IntroSceneLayout.modalContainer.removeControl(IntroSceneLayout.modalDialogConfirm);
        populateActiveControls();
    }

    protected void onAction(String action) {
        super.onAction(action);
        if ("dismissDialog".equals(action)) {
            IntroSceneLayout.modalContainer.removeControl(IntroSceneLayout.modalDialogConfirm);
            populateActiveControls();
            BaseUIElement.currentActiveControl = currentActiveControl;
            currentActiveControl = null;
            return;
        }
        if ("action1".equals(action)) {
            showConfirmDialog();
            return;
        }
        IntroSceneLayout.infoText.setText(action);
    }

    private void showConfirmDialog() {
        currentActiveControl = BaseUIElement.currentActiveControl;
        IntroSceneLayout.modalContainer.addControl(IntroSceneLayout.modalDialogConfirm);
        clearActiveControls();
        populateActiveControls(IntroSceneLayout.modalContainer);
        BaseUIElement.currentActiveControl = getFirstActiveControl();
    }

}
