package com.agent.nano.ui;

import javax.microedition.lcdui.Graphics;

public abstract class BaseUIElement {
    public static final int SIZE_WRAP_CONTENT = -1;
    public static final int SIZE_MATCH_PARENT = -2;

    public static final int MEASURE_PX = -3;
    public static final int MEASURE_PERCENT = -4;

    public int x;
    public int y;
    public int width;
    public int height;
    public int margin;
    public int padding;
    public Color borderColor;
    public Color bgColor;

    private int widthMode = SIZE_WRAP_CONTENT;
    private int explicitWidth = SIZE_WRAP_CONTENT;
    private int widthPercent = -1;
    private int heightMode = SIZE_WRAP_CONTENT;
    private int explicitHeight = SIZE_WRAP_CONTENT;
    private int heightPercent = -1;
    private int layoutAvailableWidth;
    private int layoutAvailableHeight;
    private int layoutWidthOverride = -1;
    private int layoutHeightOverride = -1;
    private int weight;
    private boolean layoutDirty = true;
    private int cachedAvailableWidth = -1;
    private int cachedAvailableHeight = -1;

    public void setWidth(int width, int measure) {
        if (width == SIZE_WRAP_CONTENT) {
            setWrapContentWidth();
            return;
        }
        if (width == SIZE_MATCH_PARENT) {
            setMatchParentWidth();
            return;
        }
        if (width < 0) {
            throw new IllegalArgumentException("Width must be non-negative");
        }
        if (measure == MEASURE_PERCENT) {
            setWidthPercent(width);
            return;
        }
        widthMode = width;
        explicitWidth = width;
        widthPercent = -1;
        this.width = width;
        markLayoutDirty();
    }

    private void setWrapContentWidth() {
        widthMode = SIZE_WRAP_CONTENT;
        explicitWidth = SIZE_WRAP_CONTENT;
        widthPercent = -1;
        markLayoutDirty();
    }

    private void setWidthPercent(int percent) {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Width percent must be between 0 and 100");
        }
        widthMode = SIZE_WRAP_CONTENT;
        explicitWidth = SIZE_WRAP_CONTENT;
        widthPercent = percent;
        markLayoutDirty();
    }

    private void setMatchParentWidth() {
        widthMode = SIZE_MATCH_PARENT;
        explicitWidth = SIZE_MATCH_PARENT;
        widthPercent = -1;
        markLayoutDirty();
    }

    public void setHeight(int height, int measure) {
        if (height == SIZE_WRAP_CONTENT) {
            setWrapContentHeight();
            return;
        }
        if (height == SIZE_MATCH_PARENT) {
            setMatchParentHeight();
            return;
        }
        if (height < 0) {
            throw new IllegalArgumentException("Height must be non-negative");
        }
        if (measure == MEASURE_PERCENT) {
            setHeightPercent(height);
            return;
        }
        heightMode = height;
        explicitHeight = height;
        heightPercent = -1;
        this.height = height;
        markLayoutDirty();
    }

    private void setWrapContentHeight() {
        heightMode = SIZE_WRAP_CONTENT;
        explicitHeight = SIZE_WRAP_CONTENT;
        heightPercent = -1;
        markLayoutDirty();
    }

    private void setHeightPercent(int percent) {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Height percent must be between 0 and 100");
        }
        heightMode = SIZE_WRAP_CONTENT;
        explicitHeight = SIZE_WRAP_CONTENT;
        heightPercent = percent;
        markLayoutDirty();
    }

    private void setMatchParentHeight() {
        heightMode = SIZE_MATCH_PARENT;
        explicitHeight = SIZE_MATCH_PARENT;
        heightPercent = -1;
        markLayoutDirty();
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
        markLayoutDirty();
    }

    public void setMargin(int margin) {
        this.margin = margin;
        markLayoutDirty();
    }

    public void setPadding(int padding) {
        this.padding = padding;
        markLayoutDirty();
    }

    public void setWeight(int weight) {
        if (weight < 0) {
            throw new IllegalArgumentException("Weight must be non-negative");
        }
        if (this.weight != weight) {
            this.weight = weight;
            markLayoutDirty();
        }
    }

    public int getWeight() {
        return weight;
    }

    public void setLayoutWidthOverride(int width) {
        if (width < 0) {
            width = 0;
        }
        layoutWidthOverride = width;
        markLayoutDirty();
    }

    public void setLayoutHeightOverride(int height) {
        if (height < 0) {
            height = 0;
        }
        layoutHeightOverride = height;
        markLayoutDirty();
    }

    public void clearLayoutOverrides() {
        if (layoutWidthOverride != -1 || layoutHeightOverride != -1) {
            layoutWidthOverride = -1;
            layoutHeightOverride = -1;
            markLayoutDirty();
        }
    }

    public boolean isLayoutDirty() {
        return layoutDirty;
    }

    public boolean needsLayout(int availableWidth, int availableHeight) {
        return layoutDirty
                || cachedAvailableWidth != availableWidth
                || cachedAvailableHeight != availableHeight;
    }

    protected boolean needsLayoutIncludingChildren(int availableWidth, int availableHeight) {
        return needsLayout(availableWidth, availableHeight);
    }

    protected void markLayoutDirty() {
        layoutDirty = true;
    }

    public void layout(int availableWidth, int availableHeight) {
        if (!needsLayout(availableWidth, availableHeight)) {
            return;
        }

        layoutAvailableWidth = availableWidth;
        layoutAvailableHeight = availableHeight;

        if (layoutWidthOverride >= 0) {
            width = layoutWidthOverride;
        } else if (widthPercent >= 0) {
            int outerWidth = availableWidth * widthPercent / 100;
            width = outerWidth - margin * 2 - padding * 2;
            if (width < 0) {
                width = 0;
            }
        } else if (widthMode == SIZE_MATCH_PARENT) {
            width = availableWidth - x - margin * 2 - padding * 2;
            if (width < 0) {
                width = 0;
            }
        } else if (explicitWidth >= 0) {
            width = explicitWidth;
        }

        if (layoutHeightOverride >= 0) {
            height = layoutHeightOverride;
        } else if (heightPercent >= 0) {
            int outerHeight = availableHeight * heightPercent / 100;
            height = outerHeight - margin * 2 - padding * 2;
            if (height < 0) {
                height = 0;
            }
        } else if (heightMode == SIZE_MATCH_PARENT) {
            height = availableHeight - y - margin * 2 - padding * 2;
            if (height < 0) {
                height = 0;
            }
        } else if (explicitHeight >= 0) {
            height = explicitHeight;
        }

        cachedAvailableWidth = availableWidth;
        cachedAvailableHeight = availableHeight;
        layoutDirty = false;
    }

    protected int getLayoutAvailableWidth() {
        return layoutAvailableWidth;
    }

    protected int getLayoutAvailableHeight() {
        return layoutAvailableHeight;
    }

    public int getLayoutWidth() {
        if (layoutWidthOverride >= 0) {
            return layoutWidthOverride;
        }
        if (widthMode == SIZE_WRAP_CONTENT) {
            return SIZE_WRAP_CONTENT;
        }
        return width;
    }

    public int getLayoutHeight() {
        if (layoutHeightOverride >= 0) {
            return layoutHeightOverride;
        }
        if (heightMode == SIZE_WRAP_CONTENT) {
            return SIZE_WRAP_CONTENT;
        }
        return height;
    }

    protected boolean hasConstrainedWidth() {
        return layoutWidthOverride >= 0 || widthPercent >= 0 || widthMode == SIZE_MATCH_PARENT || explicitWidth >= 0;
    }

    protected boolean hasConstrainedHeight() {
        return layoutHeightOverride >= 0 || heightPercent >= 0 || heightMode == SIZE_MATCH_PARENT || explicitHeight >= 0;
    }

    public void render(Graphics graphics) {
        int outerWidth = width + padding * 2;
        int outerHeight = height + padding * 2;

        if (bgColor!=null) {
            graphics.setColor(bgColor.getIntColor());
            graphics.fillRect(x + margin, y + margin, outerWidth, outerHeight);
        }
        if (borderColor!=null) {
            graphics.setColor(borderColor.getIntColor());
            graphics.drawRect(x + margin, y + margin, outerWidth - 1, outerHeight - 1);
        }
    }
}
