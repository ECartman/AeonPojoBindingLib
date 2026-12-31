/* 
 *  Copyright © 2025,2026 Eduardo Vindas Cordoba.
 *  
 *  This Source Code Form is subject to the terms of the Mozilla Public
 *  License, v. 2.0. If a copy of the MPL was not distributed with this
 *  file, You can obtain one at https://mozilla.org/MPL/2.0/.
 * 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/module-info.java to edit this template
 */

/**
 * Properties that tell when their value changes, and bindings that connect them
 * with the components of a Swing window.
 */
module com.aeongames.edi.utils.pojo {
    requires java.base;
    requires transitive java.desktop;
    exports com.aeongames.edi.utils.pojo;
    exports com.aeongames.edi.utils.visual.link;
}
