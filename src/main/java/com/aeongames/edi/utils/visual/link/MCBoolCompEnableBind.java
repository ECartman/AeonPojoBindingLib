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
import javax.swing.JComponent;

/**
 * Enables or disables one or more components with a property.
 *
 * @see #addComponent
 * @author Eduardo Vindas (cartman at aeongames dot com)
 */
public class MCBoolCompEnableBind extends UniDirBroadcastBind<Boolean, JComponent> {


    /**
     * Connects them. The component shows the value of the property from the
     * start. If the property is null, it takes the value of the component.
     *
     * @param component_to_Bind the component.
     * @param BindablePojo the property.
     */
    public MCBoolCompEnableBind(JComponent component_to_Bind, ListenableProperty<Boolean> BindablePojo) {
        super(component_to_Bind, BindablePojo);
        bind();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void setTheUIValue(JComponent Component, Boolean newValue) {
        Component.setEnabled(newValue);
    }

    /**
     * Does nothing, because there is no listener.
     *
     * @param Component not used.
     */
    @Override
    protected void unbindUIListener(JComponent Component) {
    }

    /**
     * Does nothing, because the changes of the component are ignored.
     *
     * @param Component not used.
     */
    @Override
    protected void bindUIListener(JComponent Component) {
    }

    /**
     * Checks if a component is enabled.
     *
     * @param component the component.
     * @return true if it is enabled.
     */
    @Override
    protected Boolean getUIValueFor(JComponent component) {
        return component.isEnabled();
    }

}
