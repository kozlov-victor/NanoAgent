package com.agent.nano;

import com.agent.nano.ui.BaseScene;
import com.agent.nano.ui.BaseUIElement;
import com.agent.nano.ui.control.Button;
import com.agent.nano.ui.LinearLayout;
import com.agent.nano.ui.control.TextLabel;
import com.agent.nano.ui.font.BaseFont;

import java.io.IOException;

public class IntroScene extends BaseScene {

    public IntroScene() throws IOException {

        BaseFont font = new RegularFont();

        LinearLayout layout = new LinearLayout(LinearLayout.VERTICAL);
        layout.setWidth(BaseUIElement.SIZE_MATCH_PARENT, BaseUIElement.MEASURE_PX);

        TextLabel title = new TextLabel(font, "Заголовок");
        title.setMargin(5);
        title.setHorizontalAlignment(TextLabel.ALIGN_CENTER);
        title.setVerticalAlignment(TextLabel.ALIGN_MIDDLE);
        title.setWidth(BaseUIElement.SIZE_MATCH_PARENT, BaseUIElement.MEASURE_PX);

        Button button = new Button(font, "Кнопка");
        button.setHorizontalAlignment(TextLabel.ALIGN_CENTER);
        button.setWidth(BaseUIElement.SIZE_MATCH_PARENT, BaseUIElement.MEASURE_PX);
        button.setMargin(5);

        layout.addControl(title);
        layout.addControl(button);
        addControl(layout);
    }
}
