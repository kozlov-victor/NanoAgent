package com.agent.nano.ui.control;

import com.agent.nano.ui.BaseUIElement;
import com.agent.nano.ui.font.BaseFont;
import com.agent.nano.ui.font.CharInfo;

import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.Sprite;

public class TextLabel extends BaseUIElement {

    public static final int ALIGN_LEFT = 0;
    public static final int ALIGN_CENTER = 1;
    public static final int ALIGN_RIGHT = 2;

    public static final int ALIGN_TOP = 0;
    public static final int ALIGN_MIDDLE = 1;
    public static final int ALIGN_BOTTOM = 2;

    private static final int DEFAULT_LINE_HEIGHT = 12;

    private final BaseFont font;
    private String text;
    private int ascent;
    private int lineHeight;
    private int textWrapWidth = -1;
    private int horizontalAlignment = ALIGN_LEFT;
    private int verticalAlignment = ALIGN_TOP;
    private int lineCount = 1;

    public TextLabel(BaseFont font, String text) {
        if (font == null || text == null) {
            throw new IllegalArgumentException("Font and text must not be null");
        }
        this.font = font;
        setText(text);
    }

    public void setHorizontalAlignment(int alignment) {
        if (alignment != ALIGN_LEFT && alignment != ALIGN_CENTER && alignment != ALIGN_RIGHT) {
            throw new IllegalArgumentException("Invalid horizontal alignment");
        }
        if (horizontalAlignment != alignment) {
            horizontalAlignment = alignment;
            markLayoutDirty();
        }
    }

    public void setVerticalAlignment(int alignment) {
        if (alignment != ALIGN_TOP && alignment != ALIGN_MIDDLE && alignment != ALIGN_BOTTOM) {
            throw new IllegalArgumentException("Invalid vertical alignment");
        }
        if (verticalAlignment != alignment) {
            verticalAlignment = alignment;
            markLayoutDirty();
        }
    }

    public void setText(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Text must not be null");
        }

        this.text = text;
        markLayoutDirty();
        int availableWidth = getLayoutAvailableWidth();
        if (availableWidth > 0) {
            layout(availableWidth, 0);
        } else {
            measure(-1);
        }
    }

    public void layout(int availableWidth, int availableHeight) {
        if (!needsLayout(availableWidth, availableHeight)) {
            return;
        }
        super.layout(availableWidth, availableHeight);

        int textWidth = -1;
        if (hasConstrainedWidth()) {
            textWidth = width;
            if (textWidth < 0) {
                textWidth = 0;
            }
        }

        measure(textWidth);
    }

    public String getText() {
        return text;
    }

    public void render(Graphics graphics) {
        super.render(graphics);

        int[] lineWidths = calculateLineWidths(textWrapWidth);
        int cursorX = 0;
        int line = 0;
        CharInfo info;

        int textBlockHeight = lineCount * lineHeight;
        int verticalOffset = 0;
        int extraHeight = height - textBlockHeight;
        if (extraHeight > 0) {
            if (verticalAlignment == ALIGN_MIDDLE) {
                verticalOffset = extraHeight / 2;
            } else if (verticalAlignment == ALIGN_BOTTOM) {
                verticalOffset = extraHeight;
            }
        }

        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            if (character == '\n') {
                cursorX = 0;
                line++;
                continue;
            }

            info = font.getCharInfo(character);
            if (info == null) {
                continue;
            }

            if (textWrapWidth >= 0 && cursorX > 0 && cursorX + info.advance > textWrapWidth) {
                cursorX = 0;
                line++;
            }

            int horizontalOffset = getHorizontalOffset(lineWidths[line]);
            if (info.width > 0 && info.height > 0) {
                graphics.drawRegion(
                        font.getBitmap(),
                        info.posX,
                        info.posY,
                        info.width,
                        info.height,
                        Sprite.TRANS_NONE,
                        x + marginLeft + paddingLeft + horizontalOffset + cursorX + info.offsetX,
                        y + marginTop + paddingTop + verticalOffset + line * lineHeight + ascent + info.offsetY,
                        Graphics.TOP | Graphics.LEFT
                );
            }
            cursorX += info.advance;
        }
    }

    private int getHorizontalOffset(int lineWidth) {
        int available = width - lineWidth;
        if (available < 0) {
            available = 0;
        }
        if (horizontalAlignment == ALIGN_CENTER) {
            return available / 2;
        }
        if (horizontalAlignment == ALIGN_RIGHT) {
            return available;
        }
        return 0;
    }

    private int[] calculateLineWidths(int maxTextWidth) {
        int[] widths = new int[lineCount];
        int cursorX = 0;
        int line = 0;

        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            if (character == '\n') {
                widths[line] = cursorX;
                cursorX = 0;
                line++;
                continue;
            }

            CharInfo info = font.getCharInfo(character);
            if (info == null) {
                continue;
            }

            if (maxTextWidth >= 0 && cursorX > 0 && cursorX + info.advance > maxTextWidth) {
                widths[line] = cursorX;
                cursorX = 0;
                line++;
            }

            cursorX += info.advance;
        }

        if (line < widths.length) {
            widths[line] = cursorX;
        }
        return widths;
    }

    private void measure(int maxTextWidth) {
        textWrapWidth = maxTextWidth;
        int cursorX = 0;
        int maxWidth = 0;
        int maxAscent = 0;
        int maxDescent = 0;
        int lineCount = 1;

        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            if (character == '\n') {
                if (cursorX > maxWidth) {
                    maxWidth = cursorX;
                }
                cursorX = 0;
                lineCount++;
                continue;
            }

            CharInfo info = font.getCharInfo(character);
            if (info == null) {
                continue;
            }

            if (maxTextWidth >= 0 && cursorX > 0 && cursorX + info.advance > maxTextWidth) {
                if (cursorX > maxWidth) {
                    maxWidth = cursorX;
                }
                cursorX = 0;
                lineCount++;
            }

            cursorX += info.advance;
            if (info.width > 0 && info.height > 0) {
                if (-info.offsetY > maxAscent) {
                    maxAscent = -info.offsetY;
                }
                if (info.offsetY + info.height > maxDescent) {
                    maxDescent = info.offsetY + info.height;
                }
            }
        }

        if (cursorX > maxWidth) {
            maxWidth = cursorX;
        }
        ascent = maxAscent;
        lineHeight = Math.max(DEFAULT_LINE_HEIGHT, ascent + maxDescent);
        this.lineCount = lineCount;

        if (!hasConstrainedWidth()) {
            width = maxWidth;
        }
        if (!hasConstrainedHeight()) {
            height = lineCount * lineHeight;
        }
    }
}
