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

package org.apache.poi.ss.usermodel.helpers;

import org.apache.poi.ss.usermodel.HeaderFooter;

/**
 * Text helpers for headers and footers, shared by the binary (HSSF) and the OOXML (XSSF) formats.
 *
 * @since 6.1.0
 */
public final class HeaderFooterText {

    /**
     * The static fields (macros, page markers and on/off formatting codes), in the order they are stripped.
     */
    private static final String[] STATIC_FIELDS = {
        "&A", // sheet name
        "&D", // date
        "&F", // file name
        "&Z", // full file name
        "&P", // page number
        "&T", // time
        "&N", // number of pages
        "&G", // picture
        "&B", // bold
        "&I", // italic
        "&S", // strikethrough
        "&Y", // subscript
        "&X", // superscript
        "&U", // underline
        "&E", // double underline
    };

    private HeaderFooterText() {
    }

    /**
     * Removes any fields (eg macros, page markers etc) from the string.
     * Normally used to make some text suitable for showing to humans, and the
     * resultant text should not normally be saved back into the document!
     *
     * @param pText the text of a header or footer section, may be {@code null}
     * @return the text without fields, or {@code pText} itself when it is {@code null} or empty
     * @since 6.1.0
     */
    public static String stripFields(String pText) {
        int pos;

        // Check we really got something to work on
        if (pText == null || pText.isEmpty()) {
            return pText;
        }

        String text = pText;

        // Firstly, do the easy ones which are static
        for (String seq : STATIC_FIELDS) {
            while ((pos = text.indexOf(seq)) >= 0) {
                text = text.substring(0, pos) + text.substring(pos + seq.length());
            }
        }

        // Now do the tricky, dynamic ones
        // These are things like font sizes, font names and colours
        text = text.replaceAll("&\\d+", "");
        text = stripFontNames(text);
        text = text.replaceAll("&K[\\dA-F]{6}", "");
        text = text.replaceAll("&K[\\d]{2}[+][\\d]{3}", "");

        text = text.replaceAll("&&", "&");

        // All done
        return text;
    }

    /**
     * Returns the text of a header or footer for text extraction: its left, center and right
     * sections that are not {@code null}, separated by tabs, and a final line break when any is present.
     *
     * @param hf the header or footer
     * @return the text, or an empty string when every section is {@code null}
     * @since 6.1.0
     */
    public static String extractText(HeaderFooter hf) {
        StringBuilder text = new StringBuilder();

        if(hf.getLeft() != null) {
            text.append(hf.getLeft());
        }
        if(hf.getCenter() != null) {
            if(text.length() > 0)
                text.append("\t");
            text.append(hf.getCenter());
        }
        if(hf.getRight() != null) {
            if(text.length() > 0)
                text.append("\t");
            text.append(hf.getRight());
        }
        if(text.length() > 0)
            text.append("\n");

        return text.toString();
    }

    /**
     * Removes font name fields, giving the same result as
     * {@code text.replaceAll("&\".*?,.*?\"", "")} but in linear time:
     * that regex backtracks quadratically on, e.g., {@code &"} followed by many commas.
     */
    private static String stripFontNames(String text) {
        int start = text.indexOf("&\"");
        if (start < 0) {
            return text;
        }
        final int len = text.length();
        StringBuilder sb = new StringBuilder(len);
        int copied = 0;
        while (start >= 0) {
            // like '.' in the regex, the comma and the closing quote must be on the same line
            int i = start + 2;
            while (i < len && text.charAt(i) != ',' && !isLineTerminator(text.charAt(i))) {
                i++;
            }
            if (i < len && text.charAt(i) == ',') {
                i++;
                while (i < len && text.charAt(i) != '"' && !isLineTerminator(text.charAt(i))) {
                    i++;
                }
                if (i < len && text.charAt(i) == '"') {
                    sb.append(text, copied, start);
                    copied = ++i;
                }
            }
            // on a failed match, i is at the end of the line, and no later match can start before then
            start = text.indexOf("&\"", i);
        }
        return sb.append(text, copied, len).toString();
    }

    /** the characters that '.' does not match in a regex */
    private static boolean isLineTerminator(char c) {
        return c == '\n' || c == '\r' || c == '\u0085' || c == '\u2028' || c == '\u2029';
    }
}
