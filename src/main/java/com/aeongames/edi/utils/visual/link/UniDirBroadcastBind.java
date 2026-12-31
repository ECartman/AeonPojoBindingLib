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
import java.util.Objects;
import javax.swing.JComponent;

/**
 * The base of the bindings that show the value of one property in one or more
 * components. It works only from the property to the components.
 *
 * @author Eduardo Vindas (cartman at aeongames dot com)
 * @param <T> the type of the value
 * @param <C> the type of the component
 */
non-sealed abstract class UniDirBroadcastBind<T, C extends JComponent> extends BaseBinder<T, C> {

    /**
     * Creates the binding. The subclass <strong>must</strong> call {@link
     * #bind()} at the end of its constructor, after it sets its own fields.
     *
     * @param component_to_Bind the component.
     * @param BindablePojo the property.
     */
    protected UniDirBroadcastBind(C component_to_Bind, ListenableProperty<T> BindablePojo) {
        super(component_to_Bind, BindablePojo);
    }

    /**
     * Connects the property. If it is null, it takes the value of the
     * component. If not, the component shows the value of the property.
     */
    final void bind() {
        T POJOvalue = BoundPojo.getValue();
        T UIvalue = getUIValue();
        if (!Objects.equals(POJOvalue, UIvalue)) {
            if (Objects.isNull(POJOvalue)) {
                BoundPojo.setValue(UIvalue);
            } else {
                setTheUIValue(POJOvalue);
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
     * @return the value, or null if all the components were removed.
     */
    public final T getUIValue() {
        return WrappedComponents.isEmpty() ? null : getUIValueFor(WrappedComponents.get(0));
    }

    /**
     * Does nothing, and the subclasses cannot change it.
     */
    @Override
    protected final void propertyUpdated(T newValue){}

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
     * {@inheritDoc}
     */
    @Override
    protected void setTheUIValue(T newValue) {
        for (C WrappedComponent : WrappedComponents) {
            setTheUIValue(WrappedComponent, newValue);
        }
    }

    /**
     * Does nothing, because the changes of the component do not go to the
     * property.
     */
    @Override
    protected void updatePojo() {
    }

    /**
     * Adds a component. It shows the current value of the property from the
     * start, unless the value is null.
     *
     * @param Component the component to add.
     * @return true if the component was added.
     */
    public synchronized final boolean addComponent(C Component) {
        var result = WrappedComponents.add(Component);
        if (result) {
            T current = BoundPojo.getValue();
            if (current != null) {
                setTheUIValue(Component, current);
            }
            bindUIListener(Component);
        }
        return result;
    }

    /**
     * Removes a component. The changes of the property do not update it
     * anymore.
     *
     * @param Component the component to remove.
     */
    public synchronized final void removeComponent(C Component) {
        WrappedComponents.remove(Component);
        unbindUIListener(Component);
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
