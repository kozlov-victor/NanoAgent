package com.agent.nano.ui;

import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Graphics;
import java.util.Enumeration;
import java.util.Vector;

public abstract class BaseScene {

    private final Vector controls = new Vector();
    private final Vector activeControls = new Vector();
    private boolean layoutDirty = true;
    private int cachedWidth = -1;
    private int cachedHeight = -1;

    protected void onKeyPressed(int gameAction) {
        switch (gameAction) {
            case Canvas.UP:
                moveActiveControl(-1);
                break;
            case Canvas.DOWN:
                moveActiveControl(1);
                break;
            case Canvas.LEFT:
                moveActiveControl(-1);
                break;
            case Canvas.RIGHT:
                moveActiveControl(1);
                break;
            case Canvas.FIRE:
                if (BaseUIElement.currentActiveElement != null) {
                    onAction(BaseUIElement.currentActiveElement.getAction());
                }
                break;
        }
    }

    private void moveActiveControl(int direction) {
        if (activeControls.isEmpty()) {
            return;
        }
        int indexOf = activeControls.indexOf(BaseUIElement.currentActiveElement);
        int indexOfNextTarget = indexOf + direction;
        if (indexOfNextTarget < 0) indexOfNextTarget = activeControls.size() - 1;
        else if (indexOfNextTarget == activeControls.size()) {
            indexOfNextTarget = 0;
        }
        BaseUIElement.currentActiveElement = (BaseUIElement) activeControls.elementAt(indexOfNextTarget);
    }

    protected void onAction(String action) {}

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
        activeControls.removeElement(control);
    }

    public void markLayoutDirty() {
        layoutDirty = true;
    }

    protected void populateActiveControls() {
        activeControls.removeAllElements();
        BaseUIElement.currentActiveElement = null;
        populateActiveControls(controls.elements());
        if (!activeControls.isEmpty()) {
            BaseUIElement.currentActiveElement = (BaseUIElement) activeControls.elements().nextElement();
        }
    }

    private void populateActiveControls(Enumeration en) {
        while (en.hasMoreElements()) {
            BaseUIElement control = (BaseUIElement) en.nextElement();
            if (control.getAction()!=null) activeControls.addElement(control);
            if (control instanceof LinearLayout) {
                LinearLayout ll = (LinearLayout) control;
                Enumeration llEnum = ll.getControlsIterator();
                populateActiveControls(llEnum);
            }
        }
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
