/* 
 *  Copyright © 2025,2026 Eduardo Vindas Cordoba.
 *  
 *  This Source Code Form is subject to the terms of the Mozilla Public
 *  License, v. 2.0. If a copy of the MPL was not distributed with this
 *  file, You can obtain one at https://mozilla.org/MPL/2.0/.
 * 
 */
package com.aeongames.edi.utils.pojo;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Holds a value, and tells its listeners when it changes. It does not notice
 * the changes inside of an object, only when the object is replaced.
 * <p>
 * <strong>Repeated values are ignored.</strong> If the new value is equal to
 * the current one (see {@link Objects#equals(Object, Object)}), nothing changes
 * and the listeners are not called. For example, if you set A, A, B and A in a
 * property that holds an empty text, the listeners get A, B and A.
 * <p>
 * It can be used from several threads. The listeners are called before the
 * change ends, and other threads wait until then. If that is too slow, see
 * {@link FastPropertyPojo}.
 *
 * @author Eduardo Vindas (cartman at aeongames dot com)
 * @param <T> the type of the value
 */
public sealed class PropertyPojo<T> implements ListenableProperty<T>
        permits BooleanPropertyPojo,
        IntegerPropertyPojo,
        PathPropertyPojo {

    /**
     * Creates a property with an empty text.
     *
     * @return the new property.
     */
    public final static PropertyPojo<String> newStringPojo() {
        return new PropertyPojo<>("");
    }

    /**
     * Creates a property for any object, with the value null.
     *
     * @return the new property.
     */
    public final static PropertyPojo<Object> newObjectPojo() {
        return new PropertyPojo<>();
    }

    /**
     * The current value.
     */
    private T Value;
    /**
     * The listeners. They can be added or removed while they are being called,
     * and it takes effect on the next change.
     */
    private final List<PropertyChangeListener<T, ListenableProperty<T>>> listeners;

    /**
     * Creates the property with the value null.
     */
    public PropertyPojo() {
        listeners = new CopyOnWriteArrayList<>();
    }

    /**
     * Creates the property with a value.
     *
     * @param initialValue the first value.
     */
    public PropertyPojo(T initialValue) {
        this();
        Value = initialValue;
    }

    /**
     * Calls all the listeners with the current value.
     */
    protected final void firePropertyChanged() {
        for (PropertyChangeListener<T, ListenableProperty<T>> listener : listeners) {
            listener.propertyChanged(this, getValue());
        }
    }

    /**
     * Returns the listeners of this property.
     *
     * @return a list that cannot be changed.
     */
    public List<PropertyChangeListener<T, ListenableProperty<T>>> getListeners() {
        return Collections.unmodifiableList(listeners);
    }

    /**
     * {@inheritDoc}
     * <p>
     * If the new value is equal to the current one, nothing changes and the
     * listeners are not called.
     *
     * @param newValue the new value.
     * @return true if the property holds the new value after the call, also if
     * it was already equal to it. False if a subclass rejects the value.
     */
    @Override
    public synchronized boolean tryUpdateProperty(T newValue) {
        if (!Objects.equals(Value, newValue)) {
            Value = newValue;
            firePropertyChanged();
        }
        return true;
    }

    /**
     * {@inheritDoc}
     * <p>
     * If the new value is equal to the current one, nothing changes and the
     * listeners are not called.
     */
    @Override
    public synchronized void setValue(T newValue) {
        if (!Objects.equals(Value, newValue)) {
            Value = newValue;
            firePropertyChanged();
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized T getValue() {
        return Value;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized final void addPropertyListener(PropertyChangeListener<T, ListenableProperty<T>> Listener) {
        listeners.add(Listener);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public synchronized final void removePropertyListener(PropertyChangeListener<T, ListenableProperty<T>> Listener) {
        listeners.remove(Listener);
    }
}
