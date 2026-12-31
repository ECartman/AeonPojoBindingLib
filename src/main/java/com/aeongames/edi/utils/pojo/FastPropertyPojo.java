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
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Holds a value, and tells its listeners when it changes. It does not notice
 * the changes inside of an object, only when the object is replaced.
 * <p>
 * It is like {@link PropertyPojo}, but the threads wait as little as possible:
 * the value is not locked while the listeners are called. So the differences
 * are:
 * <ul>
 * <li>The value can change again while the listeners are called. Then a
 * listener can miss a value in the middle, but not the last one. Use {@link
 * #getValue()} to get the latest one.</li>
 * <li>It does not ignore a value that is equal to the current one.</li>
 * </ul>
 *
 * @author Eduardo Vindas (cartman at aeongames dot com)
 * @param <T> the type of the value
 */
public final class FastPropertyPojo<T> implements ListenableProperty<T> {

    /**
     * Protects the value.
     */
    private final ReentrantReadWriteLock PropertyLock;
    /**
     * Protects {@link #updateID}.
     */
    private final ReentrantReadWriteLock UpdateIDLock;

    /**
     * The number of the last change.
     */
    private volatile int updateID = Integer.MIN_VALUE;

    /**
     * The current value.
     */
    private T Value;
    /**
     * The listeners, with the number of the last change that each one got. They
     * can be added or removed while they are being called.
     */
    private final Map<PropertyChangeListener<T, ListenableProperty<T>>, Integer> listenersTable;

    /**
     * Creates the property with the value null.
     */
    public FastPropertyPojo() {
        PropertyLock = new ReentrantReadWriteLock(true);
        UpdateIDLock = new ReentrantReadWriteLock(true);
        listenersTable = new ConcurrentHashMap<>();
    }

    /**
     * Creates the property with a value.
     *
     * @param initialValue the first value.
     */
    public FastPropertyPojo(T initialValue) {
        this();
        Value = initialValue;
    }

    /**
     * Changes the value and calls the listeners, only if no other thread is
     * using the property now.
     *
     * @param newValue the new value.
     * @return false if another thread was using it. Then the value does not
     * change.
     */
    @Override
    public boolean tryUpdateProperty(T newValue) {
        boolean holdsValueLock = false;
        boolean holdsIDLock = false;
        try {
            holdsValueLock = PropertyLock.writeLock().tryLock(0, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            //it was not locked, so this returns false
        }
        try {
            holdsIDLock = UpdateIDLock.writeLock().tryLock(0, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            //it was not locked, so this returns false
        }
        if (holdsValueLock && holdsIDLock) {
            try {
                Value = newValue;
                updateID = updateID == Integer.MAX_VALUE ? Integer.MIN_VALUE : updateID + 1;
            } finally {
                UpdateIDLock.writeLock().unlock();
                PropertyLock.writeLock().unlock();
            }
            firePropertyChanged();
            return true;
        } else {
            if (holdsValueLock) {
                PropertyLock.writeLock().unlock();
            }
            if (holdsIDLock) {
                UpdateIDLock.writeLock().unlock();
            }
            return false;
        }
    }

    /**
     * Changes the value and calls the listeners. If another thread is using the
     * property, it waits.
     *
     * @param newValue the new value.
     */
    @Override
    public void setValue(T newValue) {
        PropertyLock.writeLock().lock();
        UpdateIDLock.writeLock().lock();
        try {
            Value = newValue;
            updateID = updateID == Integer.MAX_VALUE ? Integer.MIN_VALUE : updateID + 1;
        } finally {
            PropertyLock.writeLock().unlock();
            UpdateIDLock.writeLock().unlock();
        }
        firePropertyChanged();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public T getValue() {
        T Heldvalue;
        PropertyLock.readLock().lock();
        try {
            Heldvalue = Value;
        } finally {
            PropertyLock.readLock().unlock();
        }
        return Heldvalue;
    }

    /**
     * Returns the value, only if no other thread is changing it now.
     *
     * @return the value, or null if another thread is changing it. The value
     * can also be null.
     */
    public T tryGetValue() {
        T Heldvalue;
        //this does not wait for its turn, because only reading is needed
        var locked = PropertyLock.readLock().tryLock();
        if (!locked) {
            return null;
        }
        try {
            Heldvalue = Value;
        } finally {
            PropertyLock.readLock().unlock();
        }
        return Heldvalue;
    }

    /**
     * Calls the listeners that did not get the latest value yet. The value can
     * change again while a listener runs, so {@link #getValue()} can return a
     * newer one.
     */
    protected final void firePropertyChanged() {
        for (PropertyChangeListener<T, ListenableProperty<T>> listener : listenersTable.keySet()) {
            UpdateIDLock.readLock().lock();
            final Integer lastNotified = listenersTable.get(listener);
            if (lastNotified == null || lastNotified == updateID) {
                //null means that the listener was removed while we were calling the others.
                //If the number is the same, another thread already sent it the latest value.
                UpdateIDLock.readLock().unlock();
                continue;
            }
            final T value;
            try {
                //replace, and not put, so a listener that was just removed is not added again
                listenersTable.replace(listener, updateID);
                //Do not call getValue() here. setValue takes the lock of the value first, and
                //then the lock of the number. The opposite order can block both threads forever.
                //The value only changes while the number is locked for writing, so this is safe.
                value = Value;
            } finally {
                UpdateIDLock.readLock().unlock();
            }
            listener.propertyChanged(this, value);
        }
    }

    /**
     * Returns the listeners of this property. The set shows the later changes,
     * and it is safe to read it while listeners are added or removed.
     *
     * @return a set that cannot be changed.
     */
    public Set<PropertyChangeListener<T, ListenableProperty<T>>> getListeners() {
        return Collections.unmodifiableSet(listenersTable.keySet());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public final void addPropertyListener(PropertyChangeListener<T, ListenableProperty<T>> Listener) {
        //the map can be used from several threads, so no lock is needed
        listenersTable.put(Listener, updateID);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public final void removePropertyListener(PropertyChangeListener<T, ListenableProperty<T>> Listener) {
        //the map can be used from several threads, so no lock is needed
        listenersTable.remove(Listener);
    }

}
