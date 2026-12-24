package com.agent.nano.ui;

import javax.microedition.lcdui.Graphics;
import java.util.Enumeration;
import java.util.Vector;

public class BaseLayout extends BaseUIElement {

    protected final Vector controls = new Vector();

    public Enumeration getControlsIterator() {
        return controls.elements();
    }

    public void addControl(BaseUIElement control) {
        if (control == null) {
            throw new IllegalArgumentException("Control must not be null");
        }
        controls.addElement(control);
        markLayoutDirty();
    }

    public void removeControl(BaseUIElement control) {
        if (controls.removeElement(control)) {
            markLayoutDirty();
        }
    }

    public boolean needsLayoutIncludingChildren(int availableWidth, int availableHeight) {
        if (needsLayout(availableWidth, availableHeight)) {
            return true;
        }
        return hasDirtyChildren();
    }

    protected boolean hasDirtyLayoutTree() {
        return isLayoutDirty() || hasDirtyChildren();
    }

    protected boolean hasDirtyChildren() {
        Enumeration en = controls.elements();
        while (en.hasMoreElements()) {
            BaseUIElement control = (BaseUIElement) en.nextElement();
            if (control.hasDirtyLayoutTree()) {
                return true;
            }
        }
        return false;
    }

    protected int getContentWidth(int availableWidth) {
        int contentWidth = getLayoutWidth();
        if (contentWidth == SIZE_WRAP_CONTENT) {
            contentWidth = availableWidth
                    - marginLeft - marginRight - paddingLeft - paddingRight;
            if (contentWidth < 0) {
                contentWidth = 0;
            }
        }
        return contentWidth;
    }

    protected int getContentHeight(int availableHeight) {
        int contentHeight = getLayoutHeight();
        if (contentHeight == SIZE_WRAP_CONTENT) {
            contentHeight = availableHeight
                    - marginTop - marginBottom - paddingTop - paddingBottom;
            if (contentHeight < 0) {
                contentHeight = 0;
            }
        }
        return contentHeight;
    }

    protected int getMaxChildWidth() {
        int maxWidth = 0;
        Enumeration en = controls.elements();
        while (en.hasMoreElements()) {
            BaseUIElement control = (BaseUIElement) en.nextElement();
            int childWidth = control.marginLeft + control.width
                    + control.paddingLeft + control.paddingRight + control.marginRight;
            if (childWidth > maxWidth) {
                maxWidth = childWidth;
            }
        }
        return maxWidth;
    }

    protected int getMaxChildHeight() {
        int maxHeight = 0;
        Enumeration en = controls.elements();
        while (en.hasMoreElements()) {
            BaseUIElement control = (BaseUIElement) en.nextElement();
            int childHeight = control.marginTop + control.height
                    + control.paddingTop + control.paddingBottom + control.marginBottom;
            if (childHeight > maxHeight) {
                maxHeight = childHeight;
            }
        }
        return maxHeight;
    }

    public void render(Graphics graphics) {
        super.render(graphics);
        Enumeration en = controls.elements();
        while (en.hasMoreElements()) {
            ((BaseUIElement) en.nextElement()).render(graphics);
        }
    }

}
