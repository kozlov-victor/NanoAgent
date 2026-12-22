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
                ((BaseUIElement) en.nextElement()).layout(availableWidth, availableHeight);
            }
            cachedWidth = availableWidth;
            cachedHeight = availableHeight;
            layoutDirty = false;
        } else {
            Enumeration en = controls.elements();
            while (en.hasMoreElements()) {
                BaseUIElement control = (BaseUIElement) en.nextElement();
                if (control.needsLayoutIncludingChildren(availableWidth, availableHeight)) {
                    control.layout(availableWidth, availableHeight);
                }
            }
        }

        Enumeration en = controls.elements();
        while (en.hasMoreElements()) {
            ((BaseUIElement) en.nextElement()).render(graphics);
        }
    }

}
