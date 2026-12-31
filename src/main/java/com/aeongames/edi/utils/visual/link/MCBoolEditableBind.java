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
import javax.swing.text.JTextComponent;

/**
 * Makes one or more text components editable or not, with a property. A
 * component that is not editable is also disabled.
 *
 * @see #addComponent
 * @author Eduardo Vindas (cartman at aeongames dot com)
 */
public class MCBoolEditableBind extends UniDirBroadcastBind<Boolean, JTextComponent> {
    /**
     * True to use the opposite value.
     */
    private final boolean negated;

    /**
     * Connects them. The component shows the value of the property from the
     * start. If the property is null, it takes the value of the component.
     *
     * @param component_to_Bind the component.
     * @param BindablePojo the property.
     */
    public MCBoolEditableBind(JTextComponent component_to_Bind, ListenableProperty<Boolean> BindablePojo) {
        super(component_to_Bind, BindablePojo);
        negated=false;
        bind();
    }
    
    /**
     * Connects them. The component shows the value of the property from the
     * start. If the property is null, it takes the value of the component.
     *
     * @param component_to_Bind the component.
     * @param BindablePojo the property.
     * @param negated true to use the opposite value: true in the property is
     * false in the component.
     */
    public MCBoolEditableBind(JTextComponent component_to_Bind, ListenableProperty<Boolean> BindablePojo, boolean negated) {
        super(component_to_Bind, BindablePojo);
        this.negated=negated;
        bind();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void setTheUIValue(JTextComponent Component, Boolean newValue) {
        Objects.requireNonNull(newValue);
        Component.setEditable(negated ? !newValue : newValue);
        Component.setEnabled(negated ? !newValue : newValue);
    }

    /**
     * Does nothing, because there is no listener.
     *
     * @param Component not used.
     */
    @Override
    protected void unbindUIListener(JTextComponent Component) {
    }

    /**
     * Does nothing, because the changes of the component are ignored.
     *
     * @param Component not used.
     */
    @Override
    protected void bindUIListener(JTextComponent Component) {
    }

    /**
     * Returns the value for the property.
     *
     * @param component the component.
     * @return true if it is editable, or the opposite if it is negated.
     */
    @Override
    protected Boolean getUIValueFor(JTextComponent component) {
        return negated ? !component.isEditable() : component.isEditable();
    }

}
