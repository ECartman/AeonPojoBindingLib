/* 
 *  Copyright © 2025,2026 Eduardo Vindas Cordoba.
 *  
 *  This Source Code Form is subject to the terms of the Mozilla Public
 *  License, v. 2.0. If a copy of the MPL was not distributed with this
 *  file, You can obtain one at https://mozilla.org/MPL/2.0/.
 * 
 * 
 */
package com.aeongames.edi.utils.pojo;

/**
 * Listens to the changes of a {@link ListenableProperty}. It is simpler than
 * {@link java.beans.PropertyChangeListener}: there is no event object, and no
 * old value.
 *
 * @author Eduardo Vindas (cartman at aeongames dot com)
 * @param <S> the type of the property
 * @param <T> the type of the value
 */
@FunctionalInterface
public interface PropertyChangeListener<T,S extends ListenableProperty<T>> {
    /**
     * Called when the value changes. The value can change again at any moment,
     * so use {@link ListenableProperty#getValue()} if you need the latest one.
     *
     * @param source the property that changed.
     * @param newValue the value when the listener was called.
     */
    void propertyChanged(S source,T newValue);
}
