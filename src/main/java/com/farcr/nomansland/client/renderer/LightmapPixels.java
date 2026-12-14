package com.farcr.nomansland.client.renderer;

public class LightmapPixels {
    public static float luminance(int color) {
        return ((color & 0xFF) * 0.2126f + (color >> 8 & 0xFF) * 0.7152f + (color >> 16 & 0xFF) * 0.0722f) / 255;
    }

    public static int scale(int color, float factor) {
        int scaled = 0xFF000000;

        for (int shift = 0; shift < 24; shift += 8) {
            scaled |= Math.min(255, Math.round((color >> shift & 0xFF) * factor)) << shift;
        }

        return scaled;
    }
}
