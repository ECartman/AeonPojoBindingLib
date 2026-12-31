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
import com.aeongames.edi.utils.pojo.PropertyChangeListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;

/**
 * The base of the bindings, which connect a {@link ListenableProperty} with one
 * or more components of the window. When the property changes, the binding
 * updates the components in the thread of the window (EDT).
 * <p>
 * The subclass decides if the changes of the component also go to the property,
 * and how many components it can have.
 * <p>
 * TODO: a listener for the errors of a component. For example, a {@link
 * javax.swing.JSpinner} can reject a value, and the property does not know it.
 *
 * @author Eduardo Vindas (cartman at aeongames dot com)
 * @param <T> the type of the value
 * @param <C> the type of the component
 */
public abstract sealed class BaseBinder<T, C extends JComponent> implements PropertyChangeListener<T, ListenableProperty<T>>
        permits BaseBiDirectionalBind, CachedUniDirectionalBind, UniDirBroadcastBind {
    /**
     * Which side is updated if both have different values when they are
     * connected.
     */
    public enum BindSync {
        /**
         * Both sides keep their value until one of them changes.
         */
        DONT_SYNC,
        /**
         * The component takes the value of the property. This is the default.
         */
        SYNC_FROM_BEAN,
        /**
         * The property takes the value of the component.
         */
        SYNC_FROM_UI,
    }
    /**
     * The property of this binding.
     */
    protected final ListenableProperty<T> BoundPojo;
    /**
     * True while this binding changes one of the sides. The change calls the
     * binding again, and it must not answer with another change, because that
     * would never end.
     */
    protected final AtomicBoolean MutatingProperty = new AtomicBoolean(false);
    /**
     * True if an update is already waiting for the thread of the window (EDT).
     */
    protected final AtomicBoolean PendingUpdate = new AtomicBoolean(false);
    /**
     * True after {@link #unbind()}. The updates that were still waiting are
     * discarded.
     */
    private volatile boolean IsUnbound = false;
    /**
     * The components of this binding. Some bindings accept only one.
     */
    protected final ArrayList<C> WrappedComponents;

    /**
     * Creates the binding, but does not connect it yet.
     *
     * @param component_to_Bind the component.
     * @param BindablePojo the property.
     */
    protected BaseBinder(C component_to_Bind, ListenableProperty<T> BindablePojo) {
        Objects.requireNonNull(component_to_Bind, "The component cannot be null");
        Objects.requireNonNull(BindablePojo, "The property cannot be null");
        WrappedComponents = new ArrayList<>();
        WrappedComponents.add(component_to_Bind);
        BoundPojo = BindablePojo;
    }

    /**
     * Called when the property changes. In the thread of the window (EDT) it
     * updates the components now. In another thread it updates them later, with
     * the value that the property has at that time.
     * <p>
     * After {@link #unbind()}, the changes are ignored.
     *
     * @param source the property that changed.
     * @param newValue the new value.
     * @throws IllegalStateException if it is not the property of this binding.
     */
    @Override
    public final void propertyChanged(ListenableProperty<T> source, T newValue) {
        if (source != BoundPojo) {
            throw new IllegalStateException("The source is not the property of this binding");
        }
        if (IsUnbound) {
            return;
        }
        newValue = swapNull(newValue);
        if (Objects.isNull(newValue) && !allowNullUpdate()) {
            return;
        }
        propertyUpdated(newValue);
        if (SwingUtilities.isEventDispatchThread()) {
            setUIProperty(newValue);
        } else {
            //one update is enough, because it reads the latest value
            if (PendingUpdate.get()) {
                return;
            }
            PendingUpdate.set(true);
            SwingUtilities.invokeLater(() -> {
                setUIPropertyDelayed(source);
            });
        }
    }

    /**
     * Updates the components now, unless this binding is already changing one
     * of the sides.
     *
     * @param newValue the value to show.
     * @return true if the components were updated.
     */
    private boolean setUIProperty(T newValue) {
        if (!SwingUtilities.isEventDispatchThread()) {
            throw new IllegalThreadStateException("This function can only be called from the EDT");
        }
        if (MutatingProperty.get()) {
            return false;
        }
        MutatingProperty.set(true);
        try {
            setTheUIValue(newValue);
        } finally {
            PendingUpdate.set(false);
            MutatingProperty.set(false);
        }
        return true;
    }

    /**
     * Updates the components with the current value of the property.
     *
     * @param source the property that changed.
     */
    private void setUIPropertyDelayed(ListenableProperty<T> source) {
        if (!SwingUtilities.isEventDispatchThread()) {
            throw new IllegalThreadStateException("This function can only be called from the EDT");
        }
        if (!Objects.equals(BoundPojo, source)) {
            return;
        }
        synchronized (BoundPojo) {
            if (IsUnbound) {
                return;
            }
            MutatingProperty.set(true);
            try {
                //Clear it before reading the value. A change that arrives after that asks for
                //a new update, so it is not lost.
                PendingUpdate.set(false);
                final T current = swapNull(BoundPojo.getValue());
                if (shouldUpdateUI(current)) {
                    setTheUIValue(current);
                }
            } finally {
                MutatingProperty.set(false);
            }
        }
    }

    /**
     * Checks if a delayed update needs to call {@link #setTheUIValue(Object)}.
     *
     * @param current the current value of the property, after {@link
     * #swapNull(Object)}.
     * @return false if it is null and {@link #allowNullUpdate()} is false.
     */
    boolean shouldUpdateUI(T current) {
        return current != null || allowNullUpdate();
    }

    /**
     * Disconnects the property and the components. The updates that are still
     * waiting are discarded.
     */
    public final void unbind() {
        IsUnbound = true;
        BoundPojo.removePropertyListener(this);
        unbindUIListener();
    }

    /**
     * Returns the components of this binding.
     *
     * @return a list that cannot be changed.
     */
    public final List<C> getLinkedComponents() {
        return Collections.unmodifiableList(WrappedComponents);
    }

    /**
     * Tells if the component can get the value null. Override it if your
     * component can use it.
     *
     * @return false by default, so null is ignored.
     */
    protected boolean allowNullUpdate() {
        return false;
    }

    /**
     * Replaces null with {@link #nullReplacement()}.
     *
     * @param newValue the value to check.
     * @return the same value, or the replacement if it is null. The replacement
     * can also be null.
     */
    protected final T swapNull(final T newValue) {
        return Objects.isNull(newValue) ? nullReplacement() : newValue;
    }

    /**
     * Returns the value to show if the property is null.
     *
     * @return null by default.
     */
    protected T nullReplacement() {
        return null;
    }

    /**
     * Called in the thread that changed the property, before the components are
     * updated. A subclass can use it, for example to keep the value.
     *
     * @param newValue the new value.
     */
    protected void propertyUpdated(T newValue) {
    }

    /**
     * Removes the listeners of the components.
     */
    protected abstract void unbindUIListener();

    /**
     * Shows a value in the components.
     *
     * @param newValue the value to show.
     */
    protected abstract void setTheUIValue(T newValue);

    /**
     * Sends the value of the component to the property, if they are different
     * and this binding is not changing one of the sides. Some bindings do
     * nothing here.
     */
    protected abstract void updatePojo();
}
