package com.agent.nano.ui.control;

import com.agent.nano.ui.BaseUIElement;
import com.agent.nano.ui.font.BaseFont;
import com.agent.nano.ui.font.CharInfo;

import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.game.Sprite;

public class TextLabel extends BaseUIElement {

    private static final int DEFAULT_LINE_HEIGHT = 12;

    private final BaseFont font;
    private String text;
    private int ascent;
    private int lineHeight;
    private int textWrapWidth = -1;

    public TextLabel(BaseFont font, String text) {
        if (font == null || text == null) {
            throw new IllegalArgumentException("Font and text must not be null");
        }
        this.font = font;
        setText(text);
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
            textWidth = width - padding * 2;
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
        int cursorX = 0;
        int line = 0;
        CharInfo info;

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

            if (info.width > 0 && info.height > 0) {
                graphics.drawRegion(
                        font.getBitmap(),
                        info.posX,
                        info.posY,
                        info.width,
                        info.height,
                        Sprite.TRANS_NONE,
                        x + margin + padding + cursorX + info.offsetX,
                        y + margin + padding + line * lineHeight + ascent + info.offsetY,
                        Graphics.TOP | Graphics.LEFT
                );
            }
            cursorX += info.advance;
        }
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

        if (!hasConstrainedWidth()) {
            width = maxWidth;
        }
        if (!hasConstrainedHeight()) {
            height = lineCount * lineHeight;
        }
    }
}
