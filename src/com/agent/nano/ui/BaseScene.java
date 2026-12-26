package com.agent.nano.ui;

import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import java.util.Enumeration;
import java.util.Vector;

public abstract class BaseScene {

    private BaseLayout root;
    private final Vector activeControls = new Vector();
    private int cachedWidth = -1;
    private int cachedHeight = -1;

    public BaseScene() {
        FrameLayout root = new FrameLayout();
        root.setWidth(BaseUIElement.SIZE_MATCH_PARENT, BaseUIElement.UNITS_PX);
        root.setWidth(BaseUIElement.SIZE_MATCH_PARENT, BaseUIElement.UNITS_PX);
        this.root = root;
    }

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
                if (BaseUIElement.currentActiveControl != null) {
                    onAction(BaseUIElement.currentActiveControl.getAction());
                }
                break;
        }
    }

    private void moveActiveControl(int direction) {
        if (activeControls.isEmpty()) {
            return;
        }
        int indexOf = activeControls.indexOf(BaseUIElement.currentActiveControl);
        int indexOfNextTarget = indexOf + direction;
        if (indexOfNextTarget < 0) indexOfNextTarget = activeControls.size() - 1;
        else if (indexOfNextTarget == activeControls.size()) {
            indexOfNextTarget = 0;
        }
        BaseUIElement.currentActiveControl = (BaseUIElement) activeControls.elementAt(indexOfNextTarget);
    }

    protected void onAction(String action) {}

    public static Image createSolidBitmap(int width, int height, int red, int green, int blue, int alpha) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Bitmap dimensions must be positive");
        }
        if (red < 0 || red > 255 || green < 0 || green > 255
                || blue < 0 || blue > 255 || alpha < 0 || alpha > 255) {
            throw new IllegalArgumentException("Color and alpha values must be between 0 and 255");
        }
        if ((long) width * height > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Bitmap is too large");
        }

        int[] pixels = new int[width * height];
        int color = (alpha << 24) | (red << 16) | (green << 8) | blue;
        for (int i = 0; i < pixels.length; i++) {
            pixels[i] = color;
        }
        return Image.createRGBImage(pixels, width, height, true);
    }

    public void addControl(BaseUIElement control) {
        if (control == null) {
            throw new IllegalArgumentException("Control must not be null");
        }
        root.addControl(control);
    }

    protected void setRoot(BaseLayout layout) {
        this.root = layout;
        layout.markLayoutDirty();
    }

    protected void clearActiveControls() {
        activeControls.removeAllElements();
    }

    protected void populateActiveControls() {
        clearActiveControls();
        BaseUIElement.currentActiveControl = null;
        populateActiveControls(root);
        if (!activeControls.isEmpty()) {
            BaseUIElement.currentActiveControl = (BaseUIElement) activeControls.elements().nextElement();
        }
    }

    protected void populateActiveControls(BaseUIElement parent) {
        if (parent.getAction()!=null) activeControls.addElement(parent);
        if (parent instanceof BaseLayout) {
            BaseLayout layout = (BaseLayout) parent;
            Enumeration en = layout.getControls().elements();
            while (en.hasMoreElements()) {
                BaseUIElement control = (BaseUIElement) en.nextElement();
                populateActiveControls(control);
            }
        }
    }

    protected BaseUIElement getFirstActiveControl() {
        if (activeControls.isEmpty()) return null;
        return (BaseUIElement) activeControls.elementAt(0);
    }

    public void render(Graphics graphics) {
        int availableWidth = graphics.getClipWidth();
        int availableHeight = graphics.getClipHeight();

        boolean canvasChanged = cachedWidth != availableWidth || cachedHeight != availableHeight;
        if (canvasChanged || root.needsLayoutIncludingChildren(availableWidth, availableHeight)) {
            if (canvasChanged) {
                root.markLayoutDirty();
            }
            root.layout(availableWidth, availableHeight);
            cachedWidth = availableWidth;
            cachedHeight = availableHeight;
        }
        root.render(graphics);
    }

}
