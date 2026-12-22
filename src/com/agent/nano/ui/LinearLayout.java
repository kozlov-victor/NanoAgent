package com.agent.nano.ui;

import javax.microedition.lcdui.Graphics;
import java.util.Enumeration;
import java.util.Vector;

public class LinearLayout extends BaseUIElement {
    public static final int HORIZONTAL = 0;
    public static final int VERTICAL = 1;

    private final Vector controls = new Vector();
    private int orientation = HORIZONTAL;

    public LinearLayout() {
    }

    public LinearLayout(int orientation) {
        setOrientation(orientation);
    }

    public void setOrientation(int orientation) {
        if (orientation != HORIZONTAL && orientation != VERTICAL) {
            throw new IllegalArgumentException("Orientation must be HORIZONTAL or VERTICAL");
        }
        if (this.orientation != orientation) {
            this.orientation = orientation;
            markLayoutDirty();
        }
    }

    public int getOrientation() {
        return orientation;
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
        Enumeration en = controls.elements();
        while (en.hasMoreElements()) {
            BaseUIElement control = (BaseUIElement) en.nextElement();
            if (control.needsLayoutIncludingChildren(availableWidth, availableHeight)) {
                return true;
            }
        }
        return false;
    }

    public void layout(int availableWidth, int availableHeight) {
        if (!needsLayout(availableWidth, availableHeight)) {
            return;
        }
        super.layout(availableWidth, availableHeight);

        if (orientation == HORIZONTAL) {
            layoutHorizontal(availableWidth, availableHeight);
        } else {
            layoutVertical(availableWidth, availableHeight);
        }
    }

    private void layoutHorizontal(int availableWidth, int availableHeight) {
        int contentWidth = getLayoutWidth();
        boolean wrapWidth = contentWidth == SIZE_WRAP_CONTENT;
        if (wrapWidth) {
            contentWidth = availableWidth;
        }

        int fixedUsed = 0;
        int totalWeight = 0;

        Enumeration en = controls.elements();
        while (en.hasMoreElements()) {
            BaseUIElement control = (BaseUIElement) en.nextElement();
            if (control.getWeight() > 0) {
                totalWeight += control.getWeight();
            } else {
                control.clearLayoutOverrides();
                control.layout(contentWidth - fixedUsed, availableHeight);
                fixedUsed += control.margin * 2 + control.width + control.padding * 2;
            }
        }

        int remaining = contentWidth - fixedUsed;
        if (remaining < 0) {
            remaining = 0;
        }

        en = controls.elements();
        int cursor = x + margin + padding;
        int weightCursor = 0;
        while (en.hasMoreElements()) {
            BaseUIElement control = (BaseUIElement) en.nextElement();

            if (control.getWeight() > 0 && totalWeight > 0) {
                int weightEnd = weightCursor + control.getWeight();
                int allocatedEnd = remaining * weightEnd / totalWeight;
                int allocatedStart = remaining * weightCursor / totalWeight;
                int allocatedWidth = allocatedEnd - allocatedStart;
                if (allocatedWidth < 0) {
                    allocatedWidth = 0;
                }
                control.clearLayoutOverrides();
                control.setLayoutWidthOverride(allocatedWidth);
                control.layout(allocatedWidth, availableHeight);
                weightCursor = weightEnd;
            }

            control.x = cursor;
            control.y = y + margin + padding;
            cursor += control.margin * 2 + control.width + control.padding * 2;
        }

        int totalWidth = cursor - (x + margin + padding);
        if (!hasConstrainedWidth()) {
            width = totalWidth;
        }

        measureHeight(availableHeight);
    }

    private void layoutVertical(int availableWidth, int availableHeight) {
        int contentHeight = getLayoutHeight();
        boolean wrapHeight = contentHeight == SIZE_WRAP_CONTENT;
        if (wrapHeight) {
            contentHeight = availableHeight;
        }

        int fixedUsed = 0;
        int totalWeight = 0;

        Enumeration en = controls.elements();
        while (en.hasMoreElements()) {
            BaseUIElement control = (BaseUIElement) en.nextElement();
            if (control.getWeight() > 0) {
                totalWeight += control.getWeight();
            } else {
                control.clearLayoutOverrides();
                control.layout(availableWidth, contentHeight - fixedUsed);
                fixedUsed += control.margin * 2 + control.height + control.padding * 2;
            }
        }

        int remaining = contentHeight - fixedUsed;
        if (remaining < 0) {
            remaining = 0;
        }

        en = controls.elements();
        int cursor = y + margin + padding;
        int weightCursor = 0;
        while (en.hasMoreElements()) {
            BaseUIElement control = (BaseUIElement) en.nextElement();

            if (control.getWeight() > 0 && totalWeight > 0) {
                int weightEnd = weightCursor + control.getWeight();
                int allocatedEnd = remaining * weightEnd / totalWeight;
                int allocatedStart = remaining * weightCursor / totalWeight;
                int allocatedHeight = allocatedEnd - allocatedStart;
                if (allocatedHeight < 0) {
                    allocatedHeight = 0;
                }
                control.clearLayoutOverrides();
                control.setLayoutHeightOverride(allocatedHeight);
                control.layout(availableWidth, allocatedHeight);
                weightCursor = weightEnd;
            }

            control.x = x + margin + padding;
            control.y = cursor;
            cursor += control.margin * 2 + control.height + control.padding * 2;
        }

        int totalHeight = cursor - (y + margin + padding);
        if (!hasConstrainedHeight()) {
            height = totalHeight;
        }

        measureWidth(availableWidth);
    }

    private void measureHeight(int availableHeight) {
        if (hasConstrainedHeight()) {
            return;
        }
        int maxHeight = 0;
        Enumeration en = controls.elements();
        while (en.hasMoreElements()) {
            BaseUIElement control = (BaseUIElement) en.nextElement();
            int childHeight = control.margin * 2 + control.height + control.padding * 2;
            if (childHeight > maxHeight) {
                maxHeight = childHeight;
            }
        }
        height = maxHeight;
    }

    private void measureWidth(int availableWidth) {
        if (hasConstrainedWidth()) {
            return;
        }
        int maxWidth = 0;
        Enumeration en = controls.elements();
        while (en.hasMoreElements()) {
            BaseUIElement control = (BaseUIElement) en.nextElement();
            int childWidth = control.margin * 2 + control.width + control.padding * 2;
            if (childWidth > maxWidth) {
                maxWidth = childWidth;
            }
        }
        width = maxWidth;
    }

    public void render(Graphics graphics) {
        super.render(graphics);
        Enumeration en = controls.elements();
        while (en.hasMoreElements()) {
            ((BaseUIElement) en.nextElement()).render(graphics);
        }
    }
}
