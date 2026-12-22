package com.agent.nano.ui.font;

import javax.microedition.lcdui.Image;

public abstract class BaseFont {

    private final static int FIELDS_PER_GLYPH = 7;
    protected final CharInfo charInfo = new CharInfo();
    private final Image bitmap;

    protected BaseFont(Image bitmap) {
        this.bitmap = bitmap;
    }

    protected CharInfo getCharInfo(char c, char[] characters, int[] data) {
        int offset = getOffsetByChar(c, characters);
        if (offset < 0) {
            return null;
        }

        charInfo.posX = data[offset];
        charInfo.posY = data[offset + 1];
        charInfo.width = data[offset + 2];
        charInfo.height = data[offset + 3];
        charInfo.advance = data[offset + 4];
        charInfo.offsetX = data[offset + 5];
        charInfo.offsetY = data[offset + 6];
        return charInfo;
    }

    public abstract CharInfo getCharInfo(char c);

    private int getOffsetByChar(char c, char[] characters) {
        int low = 0;
        int high = characters.length - 1;

        while (low <= high) {
            int middle = (low + high) / 2;
            char current = characters[middle];
            if (current == c) {
                return middle * FIELDS_PER_GLYPH;
            }
            if (current < c) {
                low = middle + 1;
            } else {
                high = middle - 1;
            }
        }

        return -1;
    }

    public Image getBitmap() {
        return bitmap;
    }
}
