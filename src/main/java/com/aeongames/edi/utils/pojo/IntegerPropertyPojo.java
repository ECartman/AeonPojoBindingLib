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
 * A property with an {@link Integer}.
 *
 * @see PropertyPojo
 * @author Eduardo Vindas (cartman at aeongames dot com)
 */
public final class IntegerPropertyPojo extends PropertyPojo<Integer> {

    /**
     * Creates the property with the value 0.
     */
    public IntegerPropertyPojo() {
        super(0);
    }

    /**
     * Returns the value as a primitive int.
     *
     * @return the value.
     * @throws NullPointerException if the value is null.
     * @see #getValue()
     */
    public synchronized int getValuePrimitive() {
        var result = getValue();
        if (result == null) {
            throw new NullPointerException("The value of the property is null");
        }
        return result;
    }

    /**
     * Returns the value as a primitive int, or another value if it is null.
     *
     * @param nullReplacementValue the value to return if the property is null.
     * @return the value, or nullReplacementValue.
     * @see #getValue()
     */
    public synchronized int getValuePrimitive(int nullReplacementValue) {
        var result = getValue();
        return result == null ? nullReplacementValue : result;
    }

    /**
     * Adds 1 to the value.
     *
     * @throws NullPointerException if the value is null.
     */
    public synchronized final void plusplus() {
        var next = getValuePrimitive();
        setValue(++next);
    }

}
