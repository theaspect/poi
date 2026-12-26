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

package org.apache.poi.util;

import java.io.IOException;
import java.io.InputStream;

/**
 * An input that can mark its position and return to it, like {@link InputStream#mark(int)}
 * and {@link InputStream#reset()}, for inputs that are not an {@link InputStream}
 * (e.g. the record input of the binary Excel format).
 *
 * @since 6.1.0
 */
@Internal
public interface MarkableInput {

    /**
     * Marks the current position.
     *
     * @param readlimit the number of bytes that can be read before the mark becomes invalid
     *
     * @see InputStream#mark(int)
     */
    void mark(int readlimit);

    /**
     * Returns to the position marked last.
     *
     * @throws IOException if the input can't return to the mark
     *
     * @see InputStream#reset()
     */
    void reset() throws IOException;
}
