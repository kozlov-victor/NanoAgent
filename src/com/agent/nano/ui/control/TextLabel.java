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
    private int[] lineStarts = new int[1];
    private int[] lineEnds = new int[1];
    private int[] lineWidths = new int[1];
    private int[] lineOffsets = new int[1];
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

        for (int line = 0; line < lineCount; line++) {
            int cursorX = 0;
            int horizontalOffset = getHorizontalOffset(lineWidths[line]);
            for (int i = lineStarts[line]; i < lineEnds[line]; i++) {
                CharInfo info = font.getCharInfo(text.charAt(i));
                if (info == null) {
                    continue;
                }

                if (info.width > 0 && info.height > 0) {
                    graphics.drawRegion(
                            font.getBitmap(),
                            info.posX,
                            info.posY,
                            info.width,
                            info.height,
                            Sprite.TRANS_NONE,
                            x + marginLeft + paddingLeft + horizontalOffset
                                    + lineOffsets[line] + cursorX + info.offsetX,
                            y + marginTop + paddingTop + verticalOffset
                                    + line * lineHeight + ascent + info.offsetY,
                            Graphics.TOP | Graphics.LEFT
                    );
                }
                cursorX += info.advance;
            }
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

    private void addLine(int start, int end) {
        int lineIndex = lineCount++;
        lineStarts[lineIndex] = start;
        lineEnds[lineIndex] = end;

        int cursorX = 0;
        int minX = 0;
        int maxX = 0;
        for (int i = start; i < end; i++) {
            CharInfo info = font.getCharInfo(text.charAt(i));
            if (info == null) {
                continue;
            }
            if (info.width > 0 && info.height > 0) {
                int glyphLeft = cursorX + info.offsetX;
                int glyphRight = glyphLeft + info.width;
                if (glyphLeft < minX) {
                    minX = glyphLeft;
                }
                if (glyphRight > maxX) {
                    maxX = glyphRight;
                }
            }
            cursorX += info.advance;
        }
        if (cursorX > maxX) {
            maxX = cursorX;
        }
        lineOffsets[lineIndex] = -minX;
        lineWidths[lineIndex] = maxX - minX;
    }

    private int getTextWidth(int start, int end) {
        int cursorX = 0;
        int minX = 0;
        int maxX = 0;
        for (int i = start; i < end; i++) {
            CharInfo info = font.getCharInfo(text.charAt(i));
            if (info == null) {
                continue;
            }
            if (info.width > 0 && info.height > 0) {
                int glyphLeft = cursorX + info.offsetX;
                int glyphRight = glyphLeft + info.width;
                if (glyphLeft < minX) {
                    minX = glyphLeft;
                }
                if (glyphRight > maxX) {
                    maxX = glyphRight;
                }
            }
            cursorX += info.advance;
        }
        if (cursorX > maxX) {
            maxX = cursorX;
        }
        return maxX - minX;
    }

    private boolean isWrapWhitespace(char character) {
        return character == ' ' || character == '\t' || character == '\r' || character == '\f';
    }

    private int splitLongWord(int start, int end, int maxTextWidth) {
        int segmentStart = start;
        for (int i = start + 1; i <= end; i++) {
            if (getTextWidth(segmentStart, i) > maxTextWidth && i - segmentStart > 1) {
                addLine(segmentStart, i - 1);
                segmentStart = i - 1;
            }
        }
        return segmentStart;
    }

    private void layoutLines(int maxTextWidth) {
        int capacity = text.length() + 1;
        lineStarts = new int[capacity];
        lineEnds = new int[capacity];
        lineWidths = new int[capacity];
        lineOffsets = new int[capacity];
        lineCount = 0;

        int lineStart = 0;
        int index = 0;
        boolean lineHasWord = false;
        while (index < text.length()) {
            char character = text.charAt(index);
            if (character == '\n') {
                addLine(lineStart, index);
                lineStart = ++index;
                lineHasWord = false;
                continue;
            }

            int whitespaceStart = index;
            while (index < text.length() && isWrapWhitespace(text.charAt(index))) {
                index++;
            }
            int wordStart = index;
            while (index < text.length()
                    && text.charAt(index) != '\n'
                    && !isWrapWhitespace(text.charAt(index))) {
                index++;
            }
            int wordEnd = index;

            if (wordStart == wordEnd) {
                continue;
            }

            if (maxTextWidth >= 0 && lineHasWord
                    && getTextWidth(lineStart, wordEnd) > maxTextWidth) {
                addLine(lineStart, whitespaceStart);
                lineStart = wordStart;
                index = wordStart;
                lineHasWord = false;
                continue;
            }

            if (maxTextWidth >= 0 && !lineHasWord
                    && getTextWidth(wordStart, wordEnd) > maxTextWidth) {
                lineStart = splitLongWord(wordStart, wordEnd, maxTextWidth);
                lineHasWord = true;
                index = wordEnd;
                continue;
            }
            lineHasWord = true;
        }

        addLine(lineStart, text.length());
    }

    private void measure(int maxTextWidth) {
        layoutLines(maxTextWidth);
        int maxWidth = 0;
        int maxAscent = 0;
        int maxDescent = 0;

        for (int i = 0; i < text.length(); i++) {
            char character = text.charAt(i);
            if (character == '\n') {
                continue;
            }

            CharInfo info = font.getCharInfo(character);
            if (info == null) {
                continue;
            }
            if (info.width > 0 && info.height > 0) {
                if (-info.offsetY > maxAscent) {
                    maxAscent = -info.offsetY;
                }
                if (info.offsetY + info.height > maxDescent) {
                    maxDescent = info.offsetY + info.height;
                }
            }
        }

        for (int i = 0; i < lineCount; i++) {
            if (lineWidths[i] > maxWidth) {
                maxWidth = lineWidths[i];
            }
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
