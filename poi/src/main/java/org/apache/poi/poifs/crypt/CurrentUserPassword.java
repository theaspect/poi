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
package org.apache.poi.poifs.crypt;

import org.apache.poi.util.Internal;
import org.apache.poi.util.ThreadLocalUtil;

/**
 * Holds the encryption/decryption password of the current thread for the binary (OLE2) formats
 * whose APIs take no password parameter: the BIFF8 (.xls) records, the HSLF and HWPF documents and
 * the extractor factories.
 * <p>
 *     Users set it through {@link org.apache.poi.hssf.record.crypto.Biff8EncryptionKey#setCurrentUserPassword(String)},
 *     which stores it here, so every reader sees the same value.
 * </p>
 *
 * @since 6.1.0
 */
@Internal
public final class CurrentUserPassword {
    /**
     * The password of the current thread.  This has been done using a {@link ThreadLocal} in order to
     * avoid further overloading the various public APIs that need this functionality.
     */
    private static final ThreadLocal<String> USER_PASSWORD = new ThreadLocal<>();
    static {
        // allow to clear all thread-locals via ThreadLocalUtil
        ThreadLocalUtil.registerCleaner(USER_PASSWORD::remove);
    }

    private CurrentUserPassword() {
    }

    /**
     * Sets the encryption/decryption password for the current thread.
     *
     * @param password pass <code>null</code> to clear user password (and use default)
     *
     * @see org.apache.poi.hssf.record.crypto.Biff8EncryptionKey#setCurrentUserPassword(String)
     */
    public static void set(String password) {
        if (password == null) {
            USER_PASSWORD.remove();
        } else {
            USER_PASSWORD.set(password);
        }
    }

    /**
     * @return the encryption/decryption password for the current thread.
     * <code>null</code> if it is currently unset.
     */
    public static String get() {
        return USER_PASSWORD.get();
    }
}
