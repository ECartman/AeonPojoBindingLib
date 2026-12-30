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
 * a functional Interface that will be called back when a object property changes  
 * this class differs from {@link java.beans.PropertyChangeListener} as we don't
 * want or care to serialize the events, nor we want to track or keep track of
 * "previous value". we might even remove the value as parameter as the property
 * reference holds it. but it might have been changed further. 
 * @author Eduardo Vindas (cartman at aeongames dot com)
 * @param <S> the type of the source of the change
 * @param <T> the property type that this UpdatableProperty will handle
 */
@FunctionalInterface
public interface PropertyChangeListener<T,S extends ListenableProperty<T>> {
    /**
     * called by {@link ListenableProperty} when its property has changed. 
     * the {@link ListenableProperty} does NOT require to notify if the value
     * has been changed further, meaning that the provided {@code newValue} is 
     * immediately deprecated and the code on this function might prefer to 
     * call {@link ListenableProperty#getValue()} to get an updated value.
     * @param source the {@link ListenableProperty} that trigger this change
     * @param newValue the value to which was changed when this call is made.(immediately deprecated)
     */
    void propertyChanged(S source,T newValue);
}
