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

module org.apache.poi.metafile {
    requires transitive org.apache.poi.poi;
    requires java.desktop;
    requires commons.math3;
    requires org.apache.commons.io;
    requires org.apache.logging.log4j;

    provides org.apache.poi.sl.draw.ImageRenderer with org.apache.poi.hwmf.draw.HwmfImageRenderer, org.apache.poi.hemf.draw.HemfImageRenderer;

    exports org.apache.poi.hwmf.record;
    exports org.apache.poi.hwmf.draw;
    exports org.apache.poi.hwmf.usermodel;
    exports org.apache.poi.hemf.record.emf;
    exports org.apache.poi.hemf.record.emfplus;
    exports org.apache.poi.hemf.draw;
    exports org.apache.poi.hemf.usermodel;


    // test specific exports
    requires org.junit.jupiter.api;
    requires org.junit.jupiter.params;

    exports org.apache.poi.hemf.hemfplus.extractor to org.junit.platform.commons;
    exports org.apache.poi.hwmf to org.junit.platform.commons;

    opens org.apache.poi.hwmf to org.junit.platform.commons;
    opens org.apache.poi.hwmf.record to org.junit.platform.commons;
    opens org.apache.poi.hwmf.draw to org.junit.platform.commons;
    opens org.apache.poi.hwmf.usermodel to org.junit.platform.commons;
    opens org.apache.poi.hemf.record.emf to org.junit.platform.commons;
    opens org.apache.poi.hemf.record.emfplus to org.junit.platform.commons;
    opens org.apache.poi.hemf.hemfplus.extractor to org.junit.platform.commons;
    opens org.apache.poi.hemf.draw to org.junit.platform.commons;
    opens org.apache.poi.hemf.usermodel to org.junit.platform.commons;
}
