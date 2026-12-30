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
 * a extension of PropertyPojo that defines 2 functions for primitive value.
 * @see PropertyPojo
 *
 * @author Eduardo Vindas (cartman at aeongames dot com)
 */
public final class IntegerPropertyPojo extends PropertyPojo<Integer> {

    /**
     * creates a new Instance of a Property POJO.and sets the Value property to
     * 0
     */
    public IntegerPropertyPojo() {
        super(0);
    }

    /**
     * gather the integer primitive Property and returns its value. if not set
     * this will throw null pointer Exception.
     *
     * @return the current value for the {@link #getValue()}
     * @throws NullPointerException
     */
    public synchronized int getValuePrimitive() {
        var result = getValue();
        if (result == null) {
            throw new NullPointerException("the Property returned null value");
        }
        return result;
    }

    /**
     * gather the integer primitive Property and returns its value.if not set
     * this will throw null pointer Exception.
     *
     * @param nullReplacementValue the value to return if the property is null
     * @return the current value for the {@link #getValue()}
     * @throws NullPointerException
     */
    public synchronized int getValuePrimitive(int nullReplacementValue) {
        var result = getValue();
        return result == null ? nullReplacementValue : result;
    }

    public synchronized final void plusplus() {
        var next = getValuePrimitive();
        setValue(++next);
    }

}
