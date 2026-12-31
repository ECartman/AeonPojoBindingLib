/* 
 *  Copyright © 2025,2026 Eduardo Vindas Cordoba.
 *  
 *  This Source Code Form is subject to the terms of the Mozilla Public
 *  License, v. 2.0. If a copy of the MPL was not distributed with this
 *  file, You can obtain one at https://mozilla.org/MPL/2.0/.
 * 
 */
package com.aeongames.edi.utils.pojo;

/**
 * A property with a {@link Boolean}. Its first value is null.
 *
 * @see PropertyPojo
 * @author Eduardo Vindas (cartman at aeongames dot com)
 */
public final class BooleanPropertyPojo extends PropertyPojo<Boolean> {

    /**
     * Returns the value as a primitive boolean.
     *
     * @return the value.
     * @throws NullPointerException if the value is null.
     * @see #getValue()
     */
    public boolean getValuePrimitive() {
        var result = getValue();
        if (result == null) {
            throw new NullPointerException("The value of the property is null");
        }
        return result;
    }

    /**
     * Returns the value as a primitive boolean, or another value if it is null.
     *
     * @param nullReplacementValue the value to return if the property is null.
     * @return the value, or nullReplacementValue.
     * @see #getValue()
     */
    public boolean getValuePrimitive(boolean nullReplacementValue) {
        var result = getValue();
        return result == null ? nullReplacementValue : result;
    }
}
