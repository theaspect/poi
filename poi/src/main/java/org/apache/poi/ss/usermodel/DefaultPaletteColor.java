/* ====================================================================
   Licensed to the Apache Software Foundation (ASF) under one or more
   contributor license agreements.  See the NOTICE file distributed with
   this work for additional information regarding copyright ownership.
   The ASF licenses this file to You under the Apache License, Version 2.0
   (the "License"); you may not use this file except in compliance with
   the License.  You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.
==================================================================== */

package org.apache.poi.ss.usermodel;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * The default colour palette of Excel's binary format, with each colour's palette index,
 * its optional second index and its RGB value: the table behind
 * {@code org.apache.poi.hssf.util.HSSFColor.HSSFColorPredefined}, shared with the OOXML format,
 * which looks up indexed colours in it.
 * <p>
 * Unlike {@link IndexedColors}, it holds the RGB values and the second indices (0x19 to 0x27).
 * Where two colours share an index, the one declared first wins: index 0x19 is {@link #PLUM}'s
 * second index, so {@link #getByIndex(int)} returns {@link #PLUM} for it, not {@link #MAROON}.
 *
 * @since 6.1.0
 */
public enum DefaultPaletteColor {
    BLACK                (0x08,   -1, 0x000000),
    BROWN                (0x3C,   -1, 0x993300),
    OLIVE_GREEN          (0x3B,   -1, 0x333300),
    DARK_GREEN           (0x3A,   -1, 0x003300),
    DARK_TEAL            (0x38,   -1, 0x003366),
    DARK_BLUE            (0x12, 0x20, 0x000080),
    INDIGO               (0x3E,   -1, 0x333399),
    GREY_80_PERCENT      (0x3F,   -1, 0x333333),
    ORANGE               (0x35,   -1, 0xFF6600),
    DARK_YELLOW          (0x13,   -1, 0x808000),
    GREEN                (0x11,   -1, 0x008000),
    TEAL                 (0x15, 0x26, 0x008080),
    BLUE                 (0x0C, 0x27, 0x0000FF),
    BLUE_GREY            (0x36,   -1, 0x666699),
    GREY_50_PERCENT      (0x17,   -1, 0x808080),
    RED                  (0x0A,   -1, 0xFF0000),
    LIGHT_ORANGE         (0x34,   -1, 0xFF9900),
    LIME                 (0x32,   -1, 0x99CC00),
    SEA_GREEN            (0x39,   -1, 0x339966),
    AQUA                 (0x31,   -1, 0x33CCCC),
    LIGHT_BLUE           (0x30,   -1, 0x3366FF),
    VIOLET               (0x14, 0x24, 0x800080),
    GREY_40_PERCENT      (0x37,   -1, 0x969696),
    PINK                 (0x0E, 0x21, 0xFF00FF),
    GOLD                 (0x33,   -1, 0xFFCC00),
    YELLOW               (0x0D, 0x22, 0xFFFF00),
    BRIGHT_GREEN         (0x0B,   -1, 0x00FF00),
    TURQUOISE            (0x0F, 0x23, 0x00FFFF),
    DARK_RED             (0x10, 0x25, 0x800000),
    SKY_BLUE             (0x28,   -1, 0x00CCFF),
    PLUM                 (0x3D, 0x19, 0x993366),
    GREY_25_PERCENT      (0x16,   -1, 0xC0C0C0),
    ROSE                 (0x2D,   -1, 0xFF99CC),
    LIGHT_YELLOW         (0x2B,   -1, 0xFFFF99),
    LIGHT_GREEN          (0x2A,   -1, 0xCCFFCC),
    LIGHT_TURQUOISE      (0x29, 0x1B, 0xCCFFFF),
    PALE_BLUE            (0x2C,   -1, 0x99CCFF),
    LAVENDER             (0x2E,   -1, 0xCC99FF),
    WHITE                (0x09,   -1, 0xFFFFFF),
    CORNFLOWER_BLUE      (0x18,   -1, 0x9999FF),
    LEMON_CHIFFON        (0x1A,   -1, 0xFFFFCC),
    MAROON               (0x19,   -1, 0x7F0000),
    ORCHID               (0x1C,   -1, 0x660066),
    CORAL                (0x1D,   -1, 0xFF8080),
    ROYAL_BLUE           (0x1E,   -1, 0x0066CC),
    LIGHT_CORNFLOWER_BLUE(0x1F,   -1, 0xCCCCFF),
    TAN                  (0x2F,   -1, 0xFFCC99),

    /**
     * Special Default/Normal/Automatic color.<p>
     * <i>Note:</i> {@link #getByIndex(int)} does not return it.
     * The index is a special case which is interpreted in the various setXXXColor calls.
     */
    AUTOMATIC            (0x40,   -1, 0x000000);

    /** The colours by index, the first declared winning; without {@link #AUTOMATIC} */
    private static final Map<Integer, DefaultPaletteColor> BY_INDEX = createByIndexMap();

    private final int index;
    private final int index2;
    private final int rgb;

    DefaultPaletteColor(int index, int index2, int rgb) {
        this.index = index;
        this.index2 = index2;
        this.rgb = rgb;
    }

    private static Map<Integer, DefaultPaletteColor> createByIndexMap() {
        Map<Integer, DefaultPaletteColor> result = new HashMap<>();
        for (DefaultPaletteColor color : values()) {
            if (color == AUTOMATIC) {
                continue;
            }
            result.putIfAbsent(color.index, color);
            if (color.index2 != -1) {
                result.putIfAbsent(color.index2, color);
            }
        }
        return Collections.unmodifiableMap(result);
    }

    /**
     * Returns the colour at a palette index: the first declared where two colours share it.
     *
     * @param index the palette index
     * @return the colour, or {@code null} if the palette has none at the index
     *         (also for {@link #AUTOMATIC}'s index 0x40)
     */
    public static DefaultPaletteColor getByIndex(int index) {
        return BY_INDEX.get(index);
    }

    /**
     * @return the index to the standard palette
     */
    public short getIndex() {
        return (short) index;
    }

    /**
     * @return the alternative index to the standard palette, or -1 if it is not defined
     */
    public short getIndex2() {
        return (short) index2;
    }

    /**
     * @return the RGB value, {@code 0xRRGGBB}
     */
    public int getRGB() {
        return rgb;
    }

    /**
     * @return the RGB triplet, each component from 0 to 255
     */
    public short[] getTriplet() {
        return new short[] {
            (short) ((rgb >> 16) & 0xFF), (short) ((rgb >> 8) & 0xFF), (short) (rgb & 0xFF)
        };
    }
}
