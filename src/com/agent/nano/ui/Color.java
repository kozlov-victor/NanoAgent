package com.agent.nano.ui;

public class Color {
    private int r;
    private int g;
    private int b;
    private boolean dirty = true;
    private int intColor;

    public Color setRGB(int r, int g, int b) {
        setR(r);
        setG(g);
        setB(b);
        return this;
    }

    public void setR(int r) {
        this.r = r;
        this.dirty = true;
    }

    public void setG(int g) {
        this.g = g;
        this.dirty = true;
    }

    public void setB(int b) {
        this.b = b;
        this.dirty = true;
    }

    public int getR() {
        return r;
    }

    public int getG() {
        return g;
    }

    public int getB() {
        return b;
    }

    public int getIntColor() {
        if (dirty) {
            intColor = (r << 16) | (g << 8) | b;
            dirty = false;
        }
        return intColor;
    }

}
