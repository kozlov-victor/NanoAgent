package com.agent.nano.ui;

import java.util.Enumeration;

public class FrameLayout extends BaseLayout {

    public void layout(int availableWidth, int availableHeight) {
        if (!needsLayoutIncludingChildren(availableWidth, availableHeight)) {
            return;
        }
        super.layout(availableWidth, availableHeight);

        int contentWidth = getContentWidth(availableWidth);
        int contentHeight = getContentHeight(availableHeight);
        Enumeration en = controls.elements();
        while (en.hasMoreElements()) {
            BaseUIElement control = (BaseUIElement) en.nextElement();
            control.clearLayoutOverrides();
            control.setLayoutPosition(
                    x + marginLeft + paddingLeft,
                    y + marginTop + paddingTop);
            control.layout(contentWidth, contentHeight);
        }

        if (!hasConstrainedWidth()) {
            width = getMaxChildWidth();
        }
        if (!hasConstrainedHeight()) {
            height = getMaxChildHeight();
        }
    }
}
