package com.agent.nano.ui;

import javax.microedition.lcdui.Graphics;
import java.util.Enumeration;
import java.util.Vector;

public abstract class BaseScene {

    private final Vector controls = new Vector();
    private boolean layoutDirty = true;
    private int cachedWidth = -1;
    private int cachedHeight = -1;

    public void addControl(BaseUIElement control) {
        if (control == null) {
            throw new IllegalArgumentException("Control must not be null");
        }
        controls.addElement(control);
        layoutDirty = true;
    }

    public void removeControl(BaseUIElement control) {
        if (controls.removeElement(control)) {
            layoutDirty = true;
        }
    }

    public void markLayoutDirty() {
        layoutDirty = true;
    }

    public void render(Graphics graphics) {
        int availableWidth = graphics.getClipWidth();
        int availableHeight = graphics.getClipHeight();

        boolean canvasChanged = cachedWidth != availableWidth || cachedHeight != availableHeight;
        if (layoutDirty || canvasChanged) {
            Enumeration en = controls.elements();
            while (en.hasMoreElements()) {
                BaseUIElement control = (BaseUIElement) en.nextElement();
                control.layout(availableWidth - control.x, availableHeight - control.y);
            }
            cachedWidth = availableWidth;
            cachedHeight = availableHeight;
            layoutDirty = false;
        } else {
            Enumeration en = controls.elements();
            while (en.hasMoreElements()) {
                BaseUIElement control = (BaseUIElement) en.nextElement();
                int controlAvailableWidth = availableWidth - control.x;
                int controlAvailableHeight = availableHeight - control.y;
                if (control.needsLayoutIncludingChildren(controlAvailableWidth, controlAvailableHeight)) {
                    control.layout(controlAvailableWidth, controlAvailableHeight);
                }
            }
        }

        Enumeration en = controls.elements();
        while (en.hasMoreElements()) {
            ((BaseUIElement) en.nextElement()).render(graphics);
        }
    }

}
