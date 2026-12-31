/* 
 *  Copyright © 2025,2026 Eduardo Vindas Cordoba.
 *  
 *  This Source Code Form is subject to the terms of the Mozilla Public
 *  License, v. 2.0. If a copy of the MPL was not distributed with this
 *  file, You can obtain one at https://mozilla.org/MPL/2.0/.
 * 
 */
package com.aeongames.edi.utils.visual.link;

import com.aeongames.edi.utils.pojo.ListenableProperty;
import java.util.LinkedList;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import javax.swing.JComponent;

/**
 * The base of the bindings that show <strong>all</strong> the values of a
 * property, also if it changes many times before the window is updated. The
 * values wait in a list, and then each component gets all of them, one by one.
 * <p>
 * It is useful for a component that adds each value to the last ones, like a
 * text area with a log. It works only from the property to the components. For
 * both directions, see {@link BaseBiDirectionalBind}.
 *
 * @author Eduardo Vindas (cartman at aeongames dot com)
 * @param <T> the type of the value
 * @param <C> the type of the component
 */
non-sealed abstract class CachedUniDirectionalBind<T, C extends JComponent> extends BaseBinder<T, C> {

    /**
     * Protects the list of values.
     */
    private final ReentrantReadWriteLock ListLock = new ReentrantReadWriteLock(true);
    /**
     * The values that are waiting to be shown.
     */
    private final LinkedList<T> CachedPendingTransferData;

    /**
     * Creates the binding, and connects the property.
     *
     * @param component_to_Bind the component.
     * @param BindablePojo the property.
     */
    protected CachedUniDirectionalBind(C component_to_Bind, ListenableProperty<T> BindablePojo) {
        super(component_to_Bind, BindablePojo);
        CachedPendingTransferData = new LinkedList<>();
        bind();
    }

    /**
     * Connects the property. If it is null, it takes the value of the
     * component. If not, the component does not change, also if the values are
     * different.
     */
    private void bind() {
        T POJOvalue = BoundPojo.getValue();
        T UIvalue = getUIValue();
        if (!Objects.equals(POJOvalue, UIvalue)) {
            if (Objects.isNull(POJOvalue)) {
                BoundPojo.setValue(UIvalue);
            }
        }
        BoundPojo.addPropertyListener(this);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public final void unbindUIListener() {
        for (C WrappedComponent : WrappedComponents) {
            unbindUIListener(WrappedComponent);
        }
    }

    /**
     * Returns the value of the first component.
     *
     * @return the value.
     */
    public T getUIValue() {
        return getUIValueFor(WrappedComponents.get(0));
    }

    /**
     * Adds the value to the list.
     *
     * @param newValue the value to show later.
     */
    @Override
    protected final void propertyUpdated(T newValue) {
        ListLock.writeLock().lock();
        try {
            CachedPendingTransferData.add(newValue);
        } finally {
            ListLock.writeLock().unlock();
        }
    }

    /**
     * Returns the value of one component.
     *
     * @param index the position of the component, from 0.
     * @return the value.
     */
    public T getUIValueFor(int index) {
        return getUIValueFor(WrappedComponents.get(index));
    }

    /**
     * Shows all the values that are waiting, one by one.
     *
     * @param newValue not used, because the value is already in the list.
     */
    @Override
    protected void setTheUIValue(T newValue) {
        //The list must not be locked while the window is updated. The window can change the
        //property again, and that needs the lock.
        T val;
        while ((val = pollCached()) != null) {
            for (C WrappedComponent : WrappedComponents) {
                setTheUIValue(WrappedComponent, val);
            }
        }
    }

    /**
     * Takes the oldest value out of the list.
     *
     * @return the value, or null if there are no more.
     */
    private T pollCached() {
        ListLock.writeLock().lock();
        try {
            return CachedPendingTransferData.poll();
        } finally {
            ListLock.writeLock().unlock();
        }
    }

    /**
     * Always true, because there can be values in the list also if the property
     * is null now.
     */
    @Override
    final boolean shouldUpdateUI(T current) {
        return true;
    }

    /**
     * Does nothing, because the changes of the component do not go to the
     * property.
     */
    @Override
    protected void updatePojo() {
    }

    /**
     * Starts to listen to a component.
     *
     * @param Component the component.
     */
    protected abstract void bindUIListener(C Component);

    /**
     * Stops listening to a component.
     *
     * @param Component the component.
     */
    protected abstract void unbindUIListener(C Component);

    /**
     * Returns the value of a component.
     *
     * @param component the component.
     * @return the value.
     */
    protected abstract T getUIValueFor(C component);

    /**
     * Shows a value in a component.
     *
     * @param Component the component.
     * @param newValue the value to show.
     */
    protected abstract void setTheUIValue(C Component, T newValue);
}
