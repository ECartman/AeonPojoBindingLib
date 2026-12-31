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
 * The base of the bindings that connect one property with one component, in
 * both directions. For more components, use {@link CachedUniDirectionalBind} or
 * {@link UniDirBroadcastBind}.
 * <p>
 * The subclass decides if it listens to the component. If it does not, the
 * binding works only from the property to the component.
 * <p>
 * If the property changes several times before the window is updated, the
 * component shows only the last value.
 *
 * @author Eduardo Vindas (cartman at aeongames dot com)
 * @param <T> the type of the value
 * @param <C> the type of the component
 */
public non-sealed abstract class BaseBiDirectionalBind<T, C extends JComponent> extends BaseBinder<T, C> {
    private final BindSync SyncBeanToUI;
    /**
     * Creates the binding, and connects the property. The subclass must call
     * {@link #bindUIListener()} at the end of its constructor.
     *
     * @param component_to_Bind the component.
     * @param BindablePojo the property.
     * @param syncBeantoUI which side is updated if the values are different. If
     * the property is null, it always takes the value of the component.
     */
    protected BaseBiDirectionalBind(C component_to_Bind, ListenableProperty<T> BindablePojo, BindSync syncBeantoUI) {
        super(component_to_Bind, BindablePojo);
        SyncBeanToUI=syncBeantoUI;
        bind();
    }
    
    /**
     * The same as the other constructor with {@link BindSync#SYNC_FROM_BEAN}:
     * the component shows the value of the property from the start.
     *
     * @param component_to_Bind the component.
     * @param BindablePojo the property.
     */
    protected BaseBiDirectionalBind(C component_to_Bind, ListenableProperty<T> BindablePojo) {
        this(component_to_Bind, BindablePojo, BindSync.SYNC_FROM_BEAN);
    }

    /**
     * Connects the property. If both values are different, it updates one of
     * the sides. If the property is null, it takes the value of the component.
     * If not, {@link BindSync} decides.
     */
    private void bind() {
        T POJOvalue = BoundPojo.getValue();
        final boolean usableUI = hasUsableUIValue();
        T UIvalue = usableUI ? getUIValue() : null;
        if (!Objects.equals(POJOvalue, UIvalue)) {
            if (Objects.isNull(POJOvalue)|| BindSync.SYNC_FROM_UI == SyncBeanToUI) {
                if (usableUI) {
                    BoundPojo.setValue(UIvalue);
                }
            }else if(BindSync.SYNC_FROM_BEAN == SyncBeanToUI){
                setTheUIValue(POJOvalue);
            }
        }
        BoundPojo.addPropertyListener(this);
    }
       
    /**
     * Does nothing, and the subclasses cannot change it.
     */
    @Override
    protected final void propertyUpdated(T newValue){}

    /**
     * {@inheritDoc}
     */
    @Override
    protected final void updatePojo() {
        //If this binding is changing one of the sides, the answer would never end.
        if (MutatingProperty.get() || !hasUsableUIValue()) {
            return;
        }
        var currentPojoValue = BoundPojo.getValue();
        var currentUIValue = getUIValue();
        if (Objects.equals(currentPojoValue, currentUIValue)) {
            return;
        }
        MutatingProperty.set(true);
        try {
            BoundPojo.setValue(currentUIValue);
        } finally {
            MutatingProperty.set(false);
        }
    }
    
    /**
     * Tells if the component has a value that the property can use. While it is
     * false, the property keeps its last value.
     *
     * @return true by default.
     */
    boolean hasUsableUIValue() {
        return true;
    }

    /**
     * Returns the component of this binding.
     *
     * @return the component.
     */
    public C getUIComponent() {
        return WrappedComponents.get(0);
    }

    /**
     * Returns the value of the component.
     *
     * @return the value.
     */
    protected abstract T getUIValue();

    /**
     * Starts to listen to the component. When it changes, call {@link
     * #updatePojo()}.
     */
    protected abstract void bindUIListener();


}
