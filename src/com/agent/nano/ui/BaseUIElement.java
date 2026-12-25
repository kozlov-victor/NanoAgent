package com.agent.nano.ui;

import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import javax.microedition.lcdui.game.Sprite;

public abstract class BaseUIElement {
    public static final int SIZE_WRAP_CONTENT = -1;
    public static final int SIZE_MATCH_PARENT = -2;

    public static final int UNITS_PX = -3;
    public static final int UNITS_PERCENT = -4;

    public static final int STROKE_STYLE_NORMAL = 1;
    public static final int STROKE_STYLE_BOLD = 2;

    protected int x;
    protected int y;
    protected int width;
    protected int height;
    protected int marginTop;
    protected int marginRight;
    protected int marginBottom;
    protected int marginLeft;
    protected int paddingTop;
    protected int paddingRight;
    protected int paddingBottom;
    protected int paddingLeft;
    protected Color borderColor;
    protected Color bgColor;
    protected int strokeStyle = STROKE_STYLE_NORMAL;
    private Image backgroundPattern;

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
    private String action;

    public static BaseUIElement currentActiveControl;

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
        if (measure == UNITS_PERCENT) {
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
        if (measure == UNITS_PERCENT) {
            setHeightPercent(height);
            return;
        }
        heightMode = height;
        explicitHeight = height;
        heightPercent = -1;
        this.height = height;
        markLayoutDirty();
    }

    public void setStrokeStyle(int strokeStyle) {
        this.strokeStyle = strokeStyle;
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

    public void setMargin(int top, int right, int bottom, int left) {
        this.marginTop = top;
        this.marginRight = right;
        this.marginBottom = bottom;
        this.marginLeft = left;
        markLayoutDirty();
    }

    public void setPadding(int top, int right, int bottom, int left) {
        this.paddingTop = top;
        this.paddingRight = right;
        this.paddingBottom = bottom;
        this.paddingLeft = left;
        markLayoutDirty();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
    }

    public void setBgColor(Color bgColor) {
        this.bgColor = bgColor;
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

    public void setLayoutPosition(int x, int y) {
        if (this.x != x || this.y != y) {
            this.x = x;
            this.y = y;
            markLayoutDirty();
        }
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

    public boolean needsLayout(int availableWidth, int availableHeight) {
        return layoutDirty
                || cachedAvailableWidth != availableWidth
                || cachedAvailableHeight != availableHeight;
    }

    public void setBackgroundPattern(Image backgroundPattern) {
        this.backgroundPattern = backgroundPattern;
    }

    protected boolean needsLayoutIncludingChildren(int availableWidth, int availableHeight) {
        return needsLayout(availableWidth, availableHeight);
    }

    public boolean isLayoutDirty() {
        return layoutDirty;
    }

    protected boolean hasDirtyLayoutTree() {
        return layoutDirty;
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
            width = outerWidth - marginLeft - marginRight - paddingLeft - paddingRight;
            if (width < 0) {
                width = 0;
            }
        } else if (widthMode == SIZE_MATCH_PARENT) {
            width = availableWidth - marginLeft - marginRight - paddingLeft - paddingRight;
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
            height = outerHeight - marginTop - marginBottom - paddingTop - paddingBottom;
            if (height < 0) {
                height = 0;
            }
        } else if (heightMode == SIZE_MATCH_PARENT) {
            height = availableHeight - marginTop - marginBottom - paddingTop - paddingBottom;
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
        if (widthPercent >= 0) {
            return width;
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
        if (heightPercent >= 0) {
            return height;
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

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public void render(Graphics graphics) {
        int outerWidth = width + paddingLeft + paddingRight;
        int outerHeight = height + paddingTop + paddingBottom;

        if (bgColor!=null) {
            graphics.setColor(bgColor.getIntColor());
            graphics.fillRect(x + marginLeft, y + marginTop, outerWidth, outerHeight);
        }
        if (backgroundPattern != null && outerWidth > 0 && outerHeight > 0) {
            int clipX = graphics.getClipX();
            int clipY = graphics.getClipY();
            int clipWidth = graphics.getClipWidth();
            int clipHeight = graphics.getClipHeight();

            int patternX = x + marginLeft;
            int patternY = y + marginTop;
            int patternWidth = backgroundPattern.getWidth();
            int patternHeight = backgroundPattern.getHeight();

            graphics.clipRect(patternX, patternY, outerWidth, outerHeight);
            for (int tileY = patternY; tileY < patternY + outerHeight; tileY += patternHeight) {
                for (int tileX = patternX; tileX < patternX + outerWidth; tileX += patternWidth) {
                    graphics.drawRegion(
                            backgroundPattern,
                            0 ,0,
                            patternWidth,
                            patternHeight,
                            Sprite.TRANS_NONE,
                            tileX,
                            tileY,
                            Graphics.TOP | Graphics.LEFT
                    );
                }
            }
            graphics.setClip(clipX, clipY, clipWidth, clipHeight);
        }
        if (borderColor!=null) {
            graphics.setColor(borderColor.getIntColor());
            graphics.drawRect(x + marginLeft, y + marginTop, outerWidth - 1, outerHeight - 1);
            if (strokeStyle==STROKE_STYLE_BOLD || BaseUIElement.currentActiveControl ==this) {
                graphics.drawRect(x + marginLeft + 1, y + marginTop + 1, outerWidth - 3, outerHeight - 3);
            }
        }
    }
}
