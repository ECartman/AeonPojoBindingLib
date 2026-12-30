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
 *
 * this class allows and foster setting a POJO to notify in a
 * 1(ListenableProperty):N(UI elements) updates an Implementer Might provide a
 * 1:N support in two ways. but this class as it stands only support on way
 * Broadcast.
 *
 * @author Eduardo Vindas (cartman at aeongames dot com)
 */
non-sealed abstract class UniDirBroadcastBind<T, C extends JComponent> extends BaseBinder<T, C> {

    /**
     * Creates a new instance of this UniDirBroadcastBind class. the subclass
     * <strong>must</strong> call {@link #bind()} at the end of its constructor,
     * once its own fields are set.
     *
     * @param component_to_Bind the Component to Bind
     * @param BindablePojo the POJO To bind
     */
    protected UniDirBroadcastBind(C component_to_Bind, ListenableProperty<T> BindablePojo) {
        super(component_to_Bind, BindablePojo);
    }

    /**
     * binds what it can at this point and call the function so Implements can
     * bind their specific UI properties.
     * <br>
     * if the POJO value is null it takes the value from the UI. otherwise the UI
     * shows the value of the POJO.
     */
    final void bind() {
        //before binding. we should check if both have the same value. 
        T POJOvalue = BoundPojo.getValue();
        T UIvalue = getUIValue();
        if (!Objects.equals(POJOvalue, UIvalue)) {
            if (Objects.isNull(POJOvalue)) {
                //if the Pojo is null we Sync it to the UI value. 
                BoundPojo.setValue(UIvalue);
            } else {
                setTheUIValue(POJOvalue);
            }
        }
        BoundPojo.addPropertyListener(this);
    }

    @Override
    public final void unbindUIListener() {
        for (C WrappedComponent : WrappedComponents) {
            unbindUIListener(WrappedComponent);
        }
    }

    /**
     * the value of the first component
     *
     * @return the value, or null if all the components were removed
     */
    public final T getUIValue() {
        return WrappedComponents.isEmpty() ? null : getUIValueFor(WrappedComponents.get(0));
    }

    /**
     * we don't consume this nor we want subclasses to consume it. 
     */
    @Override
    protected final void propertyUpdated(T newValue){}

    public T getUIValueFor(int index) {
        return getUIValueFor(WrappedComponents.get(index));
    }

    @Override
    protected void setTheUIValue(T newValue) {
        for (C WrappedComponent : WrappedComponents) {
            setTheUIValue(WrappedComponent, newValue);
        }
    }

    /**
     * you COULD override this to enable Bidirectional changes. but personally
     * do not recommend.
     */
    @Override
    protected void updatePojo() {
        //do do Unicast. thus we dont update the POJO
    }

    /**
     * adds additional Components to listen for updates from the POJO. the
     * component shows the current value of the POJO right away, unless it is
     * null.
     *
     * @param Component the component to add
     * @return true if the component was added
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
     * Removes Components that will be notified for updates from the POJO
     *
     * @param Component
     */
    public synchronized final void removeComponent(C Component) {
        WrappedComponents.remove(Component);
        unbindUIListener(Component);
    }

    /**
     * Runs the code that is necessary to bound the Specific UI class to this
     * class to listen or trigger when a change is made on the UI. this is
     * highly relative on the component or desired Property to Listen
     */
    protected abstract void bindUIListener(C Component);

    /**
     * this function is called to unbind the Listener of the UI to this class.
     * this is done when the class is not longer required to listen or trigger
     * data.
     */
    protected abstract void unbindUIListener(C Component);

    /**
     * returns the value of type {@code T} from the provided component.
     * @param component the component to get the property of interest
     * @return the value of the property that is currently tracked.
     */
    protected abstract T getUIValueFor(C component);

    /**
     * sets the value of the {@code Component} to {newValue}
     * @param Component the component to modify.
     * @param newValue the new value.
     */
    protected abstract void setTheUIValue(C Component, T newValue);

}
