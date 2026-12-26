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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.Map;

import org.apache.poi.hssf.util.HSSFColor;
import org.apache.poi.hssf.util.HSSFColor.HSSFColorPredefined;
import org.junit.jupiter.api.Test;

final class TestDefaultPaletteColor {

    @Test
    void sameColoursAsHSSFColorPredefined() {
        HSSFColorPredefined[] hssf = HSSFColorPredefined.values();
        DefaultPaletteColor[] shared = DefaultPaletteColor.values();
        assertEquals(hssf.length, shared.length);
        for (int i = 0; i < hssf.length; i++) {
            assertEquals(hssf[i].name(), shared[i].name());
            assertEquals(hssf[i].getIndex(), shared[i].getIndex());
            assertEquals(hssf[i].getIndex2(), shared[i].getIndex2());
            assertArrayEquals(hssf[i].getTriplet(), shared[i].getTriplet());
        }
    }

    @Test
    void lookupByIndexMatchesHSSFColorIndexHash() {
        Map<Integer, HSSFColor> indexHash = HSSFColor.getIndexHash();
        for (int index = -1; index < 256; index++) {
            HSSFColor expected = indexHash.get(index);
            DefaultPaletteColor actual = DefaultPaletteColor.getByIndex(index);
            if (expected == null) {
                assertNull(actual, "index " + index);
                continue;
            }
            assertNotNull(actual, "index " + index);
            assertEquals(expected.getIndex(), actual.getIndex(), "index " + index);
            assertEquals(expected.getIndex2(), actual.getIndex2(), "index " + index);
            assertArrayEquals(expected.getTriplet(), actual.getTriplet(), "index " + index);
        }
    }

    @Test
    void firstDeclaredWinsAndAutomaticIsLeftOut() {
        // 0x19 is PLUM's second index and MAROON's first: the first declared, PLUM, wins
        assertSame(DefaultPaletteColor.PLUM, DefaultPaletteColor.getByIndex(0x19));
        assertNull(DefaultPaletteColor.getByIndex(DefaultPaletteColor.AUTOMATIC.getIndex()));
        // the second indices 0x20 to 0x27, which IndexedColors lacks
        for (int index = 0x20; index <= 0x27; index++) {
            assertNotNull(DefaultPaletteColor.getByIndex(index), "index " + index);
        }
        assertArrayEquals(new short[]{0x99, 0x33, 0x66}, DefaultPaletteColor.PLUM.getTriplet());
        assertEquals(0x7F0000, DefaultPaletteColor.MAROON.getRGB());
    }
}
