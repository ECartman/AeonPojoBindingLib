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
 *
 * @author Eduardo Vindas (cartman at aeongames dot com)
 */
public class MCBoolCompEnableBind extends UniDirBroadcastBind<Boolean, JComponent> {

    private static final String ENABLEDPROPERTY = "enabled";

    public MCBoolCompEnableBind(JComponent component_to_Bind, ListenableProperty<Boolean> BindablePojo) {
        super(component_to_Bind, BindablePojo);
        bound();
        /*
        for (var WrappedComponent : WrappedComponents) {
            BindUIListener(WrappedComponent);
        }
        */
    }

    @Override
    protected void setTheUIValue(JComponent Component, Boolean newValue) {
        Component.setEnabled(newValue);
    }

    @Override
    protected void UnboundUIListener(JComponent Component) {
        // Component.removePropertyChangeListener(MyPropertyListener);
    }

    @Override
    protected void BindUIListener(JComponent Component) {
        // Component.addPropertyChangeListener(EDITABLEPROPERTY, MyPropertyListener);
    }

    @Override
    protected Boolean getUIValueFor(JComponent component) {
        return component.isEnabled();
    }

}
