package dev.dungeonstudio.dungeonrtp.util;

import java.text.DecimalFormat;

/** Grouped number formatting for the world size labels. */
public final class Numbers {

    private static final DecimalFormat FORMAT = new DecimalFormat("#,##0.##");

    private Numbers() {
    }

    public static String plain(double value) {
        return FORMAT.format(value);
    }
}
