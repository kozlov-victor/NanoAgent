package com.agent.nano.ui;

import java.util.Enumeration;

public class LinearLayout extends BaseLayout {
    public static final int HORIZONTAL = 0;
    public static final int VERTICAL = 1;

    public static final int ALIGN_LEFT = 0;
    public static final int ALIGN_CENTER = 1;
    public static final int ALIGN_RIGHT = 2;

    public static final int ALIGN_TOP = 0;
    public static final int ALIGN_CENTER_VERTICAL = 1;
    public static final int ALIGN_BOTTOM = 2;

    private int orientation = HORIZONTAL;
    private int horizontalAlign = ALIGN_LEFT;
    private int verticalAlign = ALIGN_TOP;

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

    public void setHorizontalAlign(int alignment) {
        if (alignment != ALIGN_LEFT && alignment != ALIGN_CENTER && alignment != ALIGN_RIGHT) {
            throw new IllegalArgumentException("Invalid horizontal alignment");
        }
        if (horizontalAlign != alignment) {
            horizontalAlign = alignment;
            markLayoutDirty();
        }
    }

    public void setVerticalAlign(int alignment) {
        if (alignment != ALIGN_TOP && alignment != ALIGN_CENTER_VERTICAL && alignment != ALIGN_BOTTOM) {
            throw new IllegalArgumentException("Invalid vertical alignment");
        }
        if (verticalAlign != alignment) {
            verticalAlign = alignment;
            markLayoutDirty();
        }
    }

    public void layout(int availableWidth, int availableHeight) {
        if (!needsLayout(availableWidth, availableHeight) && !hasDirtyChildren()) {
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
        int contentWidth = getContentWidth(availableWidth);
        int contentHeight = getContentHeight(availableHeight);

        int fixedUsed = 0;
        int totalWeight = 0;

        Enumeration en = controls.elements();
        while (en.hasMoreElements()) {
            BaseUIElement control = (BaseUIElement) en.nextElement();
            if (control.getWeight() > 0) {
                totalWeight += control.getWeight();
            } else {
                control.clearLayoutOverrides();
                control.setLayoutPosition(
                        x + marginLeft + paddingLeft + fixedUsed,
                        y + marginTop + paddingTop);
                control.layout(contentWidth - fixedUsed, contentHeight);
                fixedUsed += control.marginLeft + control.marginRight
                        + control.width + control.paddingLeft + control.paddingRight;
            }
        }

        int remaining = contentWidth - fixedUsed;
        if (remaining < 0) {
            remaining = 0;
        }

        en = controls.elements();
        int mainAxisOffset = 0;
        if (totalWeight == 0) {
            if (horizontalAlign == ALIGN_CENTER) {
                mainAxisOffset = remaining / 2;
            } else if (horizontalAlign == ALIGN_RIGHT) {
                mainAxisOffset = remaining;
            }
        }
        int cursor = x + marginLeft + paddingLeft + mainAxisOffset;
        int weightCursor = 0;
        int fixedCursor = 0;
        while (en.hasMoreElements()) {
            BaseUIElement control = (BaseUIElement) en.nextElement();
            control.setLayoutPosition(cursor, y + marginTop + paddingTop);

            int childAvailableWidth;
            if (control.getWeight() > 0 && totalWeight > 0) {
                int weightEnd = weightCursor + control.getWeight();
                int allocatedEnd = remaining * weightEnd / totalWeight;
                int allocatedStart = remaining * weightCursor / totalWeight;
                int allocatedWidth = allocatedEnd - allocatedStart;
                if (allocatedWidth < 0) {
                    allocatedWidth = 0;
                }
                int childWidth = allocatedWidth
                        - control.marginLeft - control.marginRight
                        - control.paddingLeft - control.paddingRight;
                if (childWidth < 0) {
                    childWidth = 0;
                }
                control.clearLayoutOverrides();
                control.setLayoutWidthOverride(childWidth);
                childAvailableWidth = allocatedWidth;
                control.layout(allocatedWidth, contentHeight);
                weightCursor = weightEnd;
            } else {
                childAvailableWidth = contentWidth - fixedCursor;
                control.layout(childAvailableWidth, contentHeight);
            }
            int childHeight = control.marginTop + control.height
                    + control.paddingTop + control.paddingBottom + control.marginBottom;
            int availableHeightForChild = contentHeight - childHeight;
            if (availableHeightForChild < 0) {
                availableHeightForChild = 0;
            }
            int childY = y + marginTop + paddingTop;
            if (verticalAlign == ALIGN_CENTER_VERTICAL) {
                childY += availableHeightForChild / 2;
            } else if (verticalAlign == ALIGN_BOTTOM) {
                childY += availableHeightForChild;
            }
            control.setLayoutPosition(cursor, childY);
            control.layout(childAvailableWidth, contentHeight);

            cursor += control.marginLeft + control.marginRight
                    + control.width + control.paddingLeft + control.paddingRight;
            if (control.getWeight() == 0) {
                fixedCursor += control.marginLeft + control.marginRight
                        + control.width + control.paddingLeft + control.paddingRight;
            }
        }

        int totalWidth = cursor - (x + marginLeft + paddingLeft);
        if (!hasConstrainedWidth()) {
            width = totalWidth;
        }

        measureHeight(availableHeight);
    }

    private void layoutVertical(int availableWidth, int availableHeight) {
        int contentHeight = getContentHeight(availableHeight);
        int contentWidth = getContentWidth(availableWidth);

        int fixedUsed = 0;
        int totalWeight = 0;

        Enumeration en = controls.elements();
        while (en.hasMoreElements()) {
            BaseUIElement control = (BaseUIElement) en.nextElement();
            if (control.getWeight() > 0) {
                totalWeight += control.getWeight();
            } else {
                control.clearLayoutOverrides();
                control.setLayoutPosition(
                        x + marginLeft + paddingLeft,
                        y + marginTop + paddingTop + fixedUsed);
                control.layout(contentWidth, contentHeight - fixedUsed);
                fixedUsed += control.marginTop + control.marginBottom
                        + control.height + control.paddingTop + control.paddingBottom;
            }
        }

        int remaining = contentHeight - fixedUsed;
        if (remaining < 0) {
            remaining = 0;
        }

        en = controls.elements();
        int mainAxisOffset = 0;
        if (totalWeight == 0) {
            if (verticalAlign == ALIGN_CENTER_VERTICAL) {
                mainAxisOffset = remaining / 2;
            } else if (verticalAlign == ALIGN_BOTTOM) {
                mainAxisOffset = remaining;
            }
        }
        int cursor = y + marginTop + paddingTop + mainAxisOffset;
        int weightCursor = 0;
        int fixedCursor = 0;
        while (en.hasMoreElements()) {
            BaseUIElement control = (BaseUIElement) en.nextElement();
            control.setLayoutPosition(x + marginLeft + paddingLeft, cursor);

            int childAvailableHeight;
            if (control.getWeight() > 0 && totalWeight > 0) {
                int weightEnd = weightCursor + control.getWeight();
                int allocatedEnd = remaining * weightEnd / totalWeight;
                int allocatedStart = remaining * weightCursor / totalWeight;
                int allocatedHeight = allocatedEnd - allocatedStart;
                if (allocatedHeight < 0) {
                    allocatedHeight = 0;
                }
                int childHeight = allocatedHeight
                        - control.marginTop - control.marginBottom
                        - control.paddingTop - control.paddingBottom;
                if (childHeight < 0) {
                    childHeight = 0;
                }
                control.clearLayoutOverrides();
                control.setLayoutHeightOverride(childHeight);
                childAvailableHeight = allocatedHeight;
                control.layout(contentWidth, allocatedHeight);
                weightCursor = weightEnd;
            } else {
                childAvailableHeight = contentHeight - fixedCursor;
                control.layout(contentWidth, childAvailableHeight);
            }
            int childWidth = control.marginLeft + control.width
                    + control.paddingLeft + control.paddingRight + control.marginRight;
            int availableWidthForChild = contentWidth - childWidth;
            if (availableWidthForChild < 0) {
                availableWidthForChild = 0;
            }
            int childX = x + marginLeft + paddingLeft;
            if (horizontalAlign == ALIGN_CENTER) {
                childX += availableWidthForChild / 2;
            } else if (horizontalAlign == ALIGN_RIGHT) {
                childX += availableWidthForChild;
            }
            control.setLayoutPosition(childX, cursor);
            control.layout(contentWidth, childAvailableHeight);

            if (control.getWeight() == 0) {
                fixedCursor += control.marginTop + control.marginBottom
                        + control.height + control.paddingTop + control.paddingBottom;
            }
            cursor += control.marginTop + control.marginBottom
                    + control.height + control.paddingTop + control.paddingBottom;
        }

        int totalHeight = cursor - (y + marginTop + paddingTop);
        if (!hasConstrainedHeight()) {
            height = totalHeight;
        }

        measureWidth(availableWidth);
    }

    private void measureHeight(int availableHeight) {
        if (hasConstrainedHeight()) {
            return;
        }
        height = getMaxChildHeight();
    }

    private void measureWidth(int availableWidth) {
        if (hasConstrainedWidth()) {
            return;
        }
        width = getMaxChildWidth();
    }

}
