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
 * A value that tells its listeners when it changes. It can be used from several
 * threads at the same time.
 *
 * @author Eduardo Vindas (cartman at aeongames dot com)
 * @param <T> the type of the value
 */
public sealed interface ListenableProperty<T> 
        permits PropertyPojo,FastPropertyPojo{
    /**
     * Changes the value and tells the listeners, if the value is accepted.
     *
     * @param newValue the new value.
     * @return false if the value was not accepted, or if it could not be
     * changed now.
     */
    boolean tryUpdateProperty(T newValue);
    /**
     * Changes the value and tells the listeners. A property with rules can
     * ignore the value, or throw an exception.
     *
     * @param newValue the new value.
     * @see #tryUpdateProperty(java.lang.Object)
     */
    void setValue(T newValue);

    /**
     * Returns the current value.
     *
     * @return the value. It can be null.
     */
    T getValue();
    
    /**
     * Adds a listener that is called when the value changes.
     *
     * @param Listener the listener to add.
     */
    void addPropertyListener(PropertyChangeListener<T,ListenableProperty<T>> Listener);
    
    /**
     * Removes a listener.
     *
     * @param Listener the listener to remove.
     */
    void removePropertyListener(PropertyChangeListener<T,ListenableProperty<T>> Listener);
}
