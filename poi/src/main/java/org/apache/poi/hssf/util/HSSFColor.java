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

package org.apache.poi.hssf.util;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import org.apache.poi.ss.usermodel.Color;
import org.apache.poi.ss.usermodel.DefaultPaletteColor;
import org.apache.poi.util.Removal;


/**
 * Intends to provide support for the very evil index to triplet issue and
 * will likely replace the color constants interface for HSSF 2.0.
 * This class contains static inner class members for representing colors.
 * Each color has an index (for the standard palette in Excel (tm) ),
 * native (RGB) triplet and string triplet.  The string triplet is as the
 * color would be represented by Gnumeric.  Having (string) this here is a bit of a
 * collision of function between HSSF and the HSSFSerializer, but I think it's
 * a reasonable one in this case.
 */
public class HSSFColor implements Color {

    private static Map<Integer,HSSFColor> indexHash;
    private static Map<HSSFColorPredefined,HSSFColor> enumList;
    /** Guards {@link #indexHash} and {@link #enumList}. A private lock, so other code can't block it by locking the class */
    private static final Object LOCK = new Object();

    private final int rgb;
    private final int index;
    private final int index2;

    /**
     * Predefined HSSFColors with their given palette index (and an optional 2nd index),
     * read from the shared table {@link DefaultPaletteColor}
     *
     * @since 3.16 beta 2
     */
    public enum HSSFColorPredefined {
        BLACK                (DefaultPaletteColor.BLACK),
        BROWN                (DefaultPaletteColor.BROWN),
        OLIVE_GREEN          (DefaultPaletteColor.OLIVE_GREEN),
        DARK_GREEN           (DefaultPaletteColor.DARK_GREEN),
        DARK_TEAL            (DefaultPaletteColor.DARK_TEAL),
        DARK_BLUE            (DefaultPaletteColor.DARK_BLUE),
        INDIGO               (DefaultPaletteColor.INDIGO),
        GREY_80_PERCENT      (DefaultPaletteColor.GREY_80_PERCENT),
        ORANGE               (DefaultPaletteColor.ORANGE),
        DARK_YELLOW          (DefaultPaletteColor.DARK_YELLOW),
        GREEN                (DefaultPaletteColor.GREEN),
        TEAL                 (DefaultPaletteColor.TEAL),
        BLUE                 (DefaultPaletteColor.BLUE),
        BLUE_GREY            (DefaultPaletteColor.BLUE_GREY),
        GREY_50_PERCENT      (DefaultPaletteColor.GREY_50_PERCENT),
        RED                  (DefaultPaletteColor.RED),
        LIGHT_ORANGE         (DefaultPaletteColor.LIGHT_ORANGE),
        LIME                 (DefaultPaletteColor.LIME),
        SEA_GREEN            (DefaultPaletteColor.SEA_GREEN),
        AQUA                 (DefaultPaletteColor.AQUA),
        LIGHT_BLUE           (DefaultPaletteColor.LIGHT_BLUE),
        VIOLET               (DefaultPaletteColor.VIOLET),
        GREY_40_PERCENT      (DefaultPaletteColor.GREY_40_PERCENT),
        PINK                 (DefaultPaletteColor.PINK),
        GOLD                 (DefaultPaletteColor.GOLD),
        YELLOW               (DefaultPaletteColor.YELLOW),
        BRIGHT_GREEN         (DefaultPaletteColor.BRIGHT_GREEN),
        TURQUOISE            (DefaultPaletteColor.TURQUOISE),
        DARK_RED             (DefaultPaletteColor.DARK_RED),
        SKY_BLUE             (DefaultPaletteColor.SKY_BLUE),
        PLUM                 (DefaultPaletteColor.PLUM),
        GREY_25_PERCENT      (DefaultPaletteColor.GREY_25_PERCENT),
        ROSE                 (DefaultPaletteColor.ROSE),
        LIGHT_YELLOW         (DefaultPaletteColor.LIGHT_YELLOW),
        LIGHT_GREEN          (DefaultPaletteColor.LIGHT_GREEN),
        LIGHT_TURQUOISE      (DefaultPaletteColor.LIGHT_TURQUOISE),
        PALE_BLUE            (DefaultPaletteColor.PALE_BLUE),
        LAVENDER             (DefaultPaletteColor.LAVENDER),
        WHITE                (DefaultPaletteColor.WHITE),
        CORNFLOWER_BLUE      (DefaultPaletteColor.CORNFLOWER_BLUE),
        LEMON_CHIFFON        (DefaultPaletteColor.LEMON_CHIFFON),
        MAROON               (DefaultPaletteColor.MAROON),
        ORCHID               (DefaultPaletteColor.ORCHID),
        CORAL                (DefaultPaletteColor.CORAL),
        ROYAL_BLUE           (DefaultPaletteColor.ROYAL_BLUE),
        LIGHT_CORNFLOWER_BLUE(DefaultPaletteColor.LIGHT_CORNFLOWER_BLUE),
        TAN                  (DefaultPaletteColor.TAN),

        /**
         * Special Default/Normal/Automatic color.<p>
         * <i>Note:</i> This class is NOT in the default Map returned by HSSFColor.
         * The index is a special case which is interpreted in the various setXXXColor calls.
         */
        AUTOMATIC            (DefaultPaletteColor.AUTOMATIC);

        private final HSSFColor color;

        HSSFColorPredefined(DefaultPaletteColor palette) {
            this.color = new HSSFColor(palette.getIndex(), palette.getIndex2(), palette.getRGB());
        }

        /**
         * @see HSSFColor#getIndex()
         */
        public short getIndex() {
            return color.getIndex();
        }

        /**
         * @see HSSFColor#getIndex2()
         */
        public short getIndex2() {
            return color.getIndex2();
        }

        /**
         * @see HSSFColor#getTriplet()
         */
        public short [] getTriplet() {
            return color.getTriplet();
        }

        /**
         * @see HSSFColor#getHexString()
         */
        public String getHexString() {
            return color.getHexString();
        }

        /**
         * @return (a copy of) the HSSFColor assigned to the enum
         */
        public HSSFColor getColor() {
            return new HSSFColor(getIndex(), getIndex2(), color.rgb);
        }
    }


    /** Creates a new instance of HSSFColor */
    public HSSFColor() {
        // automatic index
        this(0x40, -1, 0x000000);
    }

    /** Constructs new instance of {@code HSSFColor} by
     * extracting RGB from {@link java.awt.Color}. The code is equivalent
     * to calling:
     * <pre>
     * new HSSFColor(index, index2, color.getRGB());
     * </pre>
     * or specifying {@link #HSSFColor(int, int, int) RGB directly}.
     *
     * @param index Index to the standard color palette
     * @param index2 Index to the alternate color palette
     * @param color color to extract RGB from
     * @deprecated use {@link #HSSFColor(int, int, int)} instead
     */
    @Deprecated
    @Removal(version = "7.0.0")
    public HSSFColor(int index, int index2, java.awt.Color color) {
        this(index, index2, color.getRGB());
    }

    /** Constructs new instance of {@code HSSFColor} by
     * specifying RGB as an {@code int} value. Given {@code blue}, {@code green} and
     * {@code blue} being byte values between {@code 0x00 to 0xFF}, then
     * {@code rgb = blue + (green >> 8) + (red >> 16)}.
     * @param index Index to the standard color palette
     * @param index2 Index to the alternate color palette
     * @param rgb combined value of RGB
     * @since 5.5.0
     */
    public HSSFColor(int index, int index2, int rgb) {
        this.index = index;
        this.index2 = index2;
        this.rgb = 0xFF000000 | rgb;
    }

    /**
     * This function returns all the colours in an unmodifiable Map.
     * The map is cached on first use.
     *
     * @return a Map containing all colours keyed by {@code Integer} excel-style palette indexes
     */
    public static Map<Integer,HSSFColor> getIndexHash() {
        synchronized (LOCK) {
            if (indexHash == null) {
                indexHash = Collections.unmodifiableMap(createColorsByIndexMap());
            }
            return indexHash;
        }
    }
    /**
     * This function returns all the Colours, stored in a Map that
     *  can be edited. No caching is performed. If you don't need to edit
     *  the table, then call {@link #getIndexHash()} which returns a
     *  statically cached immutable map of colours.
     */
    public static Map<Integer,HSSFColor> getMutableIndexHash() {
       return createColorsByIndexMap();
    }

    private static Map<Integer,HSSFColor> createColorsByIndexMap() {
        Map<HSSFColorPredefined,HSSFColor> eList = mapEnumToColorClass();
        Map<Integer,HSSFColor> result = new HashMap<>(eList.size() * 3 / 2);

        for (Map.Entry<HSSFColorPredefined,HSSFColor> colorRef : eList.entrySet()) {
            Integer index1 = (int) colorRef.getKey().getIndex();
            if (!result.containsKey(index1)) {
                result.put(index1, colorRef.getValue());
            }
            Integer index2 = (int) colorRef.getKey().getIndex2();
            if (index2 != -1 && !result.containsKey(index2)) {
                result.put(index2, colorRef.getValue());
            }
        }
        return result;
    }

    /**
     * This function returns all colors in a map.  It's not implemented as a
     * static member/statically initialized because that would be dirty in a
     * server environment as it is intended.  This means you'll eat the time
     * it takes to create it once per request but you will not hold onto it
     * if you have none of those requests.
     *
     * @return a Map containing all colors keyed by String gnumeric-like triplets
     */
    public static Map<String,HSSFColor> getTripletHash()
    {
        return createColorsByHexStringMap();
    }

    private static Map<String,HSSFColor> createColorsByHexStringMap() {
        Map<HSSFColorPredefined,HSSFColor> eList = mapEnumToColorClass();
        Map<String,HSSFColor> result = new HashMap<>(eList.size());

        for (Map.Entry<HSSFColorPredefined,HSSFColor> colorRef : eList.entrySet()) {
            String hexString = colorRef.getKey().getHexString();
            if (!result.containsKey(hexString)) {
                result.put(hexString, colorRef.getValue());
            }
        }
        return result;
    }

    /**
     * Maps the Enums to the HSSFColor, in cases of user code evaluating the classname
     */
    private static Map<HSSFColorPredefined,HSSFColor> mapEnumToColorClass() {
        synchronized (LOCK) {
            if (enumList == null) {
                enumList = new EnumMap<>(HSSFColorPredefined.class);
                // AUTOMATIC is not added to list
                addHSSFColorPredefined(HSSFColorPredefined.BLACK);
                addHSSFColorPredefined(HSSFColorPredefined.BROWN);
                addHSSFColorPredefined(HSSFColorPredefined.OLIVE_GREEN);
                addHSSFColorPredefined(HSSFColorPredefined.DARK_GREEN);
                addHSSFColorPredefined(HSSFColorPredefined.DARK_TEAL);
                addHSSFColorPredefined(HSSFColorPredefined.DARK_BLUE);
                addHSSFColorPredefined(HSSFColorPredefined.INDIGO);
                addHSSFColorPredefined(HSSFColorPredefined.GREY_80_PERCENT);
                addHSSFColorPredefined(HSSFColorPredefined.ORANGE);
                addHSSFColorPredefined(HSSFColorPredefined.DARK_YELLOW);
                addHSSFColorPredefined(HSSFColorPredefined.GREEN);
                addHSSFColorPredefined(HSSFColorPredefined.TEAL);
                addHSSFColorPredefined(HSSFColorPredefined.BLUE);
                addHSSFColorPredefined(HSSFColorPredefined.BLUE_GREY);
                addHSSFColorPredefined(HSSFColorPredefined.GREY_50_PERCENT);
                addHSSFColorPredefined(HSSFColorPredefined.RED);
                addHSSFColorPredefined(HSSFColorPredefined.LIGHT_ORANGE);
                addHSSFColorPredefined(HSSFColorPredefined.LIME);
                addHSSFColorPredefined(HSSFColorPredefined.SEA_GREEN);
                addHSSFColorPredefined(HSSFColorPredefined.AQUA);
                addHSSFColorPredefined(HSSFColorPredefined.LIGHT_BLUE);
                addHSSFColorPredefined(HSSFColorPredefined.VIOLET);
                addHSSFColorPredefined(HSSFColorPredefined.GREY_40_PERCENT);
                addHSSFColorPredefined(HSSFColorPredefined.PINK);
                addHSSFColorPredefined(HSSFColorPredefined.GOLD);
                addHSSFColorPredefined(HSSFColorPredefined.YELLOW);
                addHSSFColorPredefined(HSSFColorPredefined.BRIGHT_GREEN);
                addHSSFColorPredefined(HSSFColorPredefined.TURQUOISE);
                addHSSFColorPredefined(HSSFColorPredefined.DARK_RED);
                addHSSFColorPredefined(HSSFColorPredefined.SKY_BLUE);
                addHSSFColorPredefined(HSSFColorPredefined.PLUM);
                addHSSFColorPredefined(HSSFColorPredefined.GREY_25_PERCENT);
                addHSSFColorPredefined(HSSFColorPredefined.ROSE);
                addHSSFColorPredefined(HSSFColorPredefined.LIGHT_YELLOW);
                addHSSFColorPredefined(HSSFColorPredefined.LIGHT_GREEN);
                addHSSFColorPredefined(HSSFColorPredefined.LIGHT_TURQUOISE);
                addHSSFColorPredefined(HSSFColorPredefined.PALE_BLUE);
                addHSSFColorPredefined(HSSFColorPredefined.LAVENDER);
                addHSSFColorPredefined(HSSFColorPredefined.WHITE);
                addHSSFColorPredefined(HSSFColorPredefined.CORNFLOWER_BLUE);
                addHSSFColorPredefined(HSSFColorPredefined.LEMON_CHIFFON);
                addHSSFColorPredefined(HSSFColorPredefined.MAROON);
                addHSSFColorPredefined(HSSFColorPredefined.ORCHID);
                addHSSFColorPredefined(HSSFColorPredefined.CORAL);
                addHSSFColorPredefined(HSSFColorPredefined.ROYAL_BLUE);
                addHSSFColorPredefined(HSSFColorPredefined.LIGHT_CORNFLOWER_BLUE);
                addHSSFColorPredefined(HSSFColorPredefined.TAN);
            }
            return enumList;
        }
    }

    private static void addHSSFColorPredefined(HSSFColorPredefined color) {
        enumList.put(color, color.getColor());
    }

    /**
     * returns color standard palette index
     * @return index to the standard palette
     */

    public short getIndex() {
        return (short)index;
    }

    /**
     * returns alternative color standard palette index
     * @return alternative index to the standard palette, if -1 this index is not defined
     */

    public short getIndex2() {
        return (short)index2;
    }

    /**
     * returns  RGB triplet (0, 0, 0)
     * @return  triplet representation like that in Excel
     */

    public short [] getTriplet() {
        return new short[] { getRed(), getGreen(), getBlue() };
    }

    /**
     * returns colon-delimited hex string "0:0:0"
     * @return a hex string exactly like a gnumeric triplet
     */

    public String getHexString() {
        return (Integer.toHexString(getRed()*0x101) + ":" +
               Integer.toHexString(getGreen()*0x101) + ":" +
               Integer.toHexString(getBlue()*0x101)).toUpperCase(Locale.ROOT);
    }

    private short getBlue() {
        return (short) (rgb & 0xFF);
    }
    private short getGreen() {
        return (short) ((rgb >> 8) & 0xFF);
    }
    private short getRed() {
        return (short) ((rgb >> 16) & 0xFF);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        HSSFColor hssfColor = (HSSFColor) o;

        if (index != hssfColor.index) return false;
        if (index2 != hssfColor.index2) return false;
        return Objects.equals(rgb, hssfColor.rgb);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rgb, index, index2);
    }

    /**
     * Checked type cast {@code color} to an HSSFColor.
     *
     * @param color the color to type cast
     * @return the type casted color
     * @throws IllegalArgumentException if color is null or is not an instance of HSSFColor
     */
    public static HSSFColor toHSSFColor(Color color) {
        // FIXME: this method would be more useful if it could convert any Color to an HSSFColor
        // Currently the only benefit of this method is to throw an IllegalArgumentException
        // instead of a ClassCastException.
        if (color != null && !(color instanceof HSSFColor)) {
            throw new IllegalArgumentException("Only HSSFColor objects are supported, but had " + color.getClass());
        }
        return (HSSFColor)color;
    }
}
