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
import javax.swing.JProgressBar;

/**
 *
 * @author Eduardo Vindas (cartman at aeongames dot com)
 */
public class MCBoolProbarIndeterminate extends UniDirBroadcastBind<Boolean, JProgressBar> {

    private static final String ENABLEDPROPERTY = "indeterminate";
    private final boolean negated;

    public MCBoolProbarIndeterminate(JProgressBar component_to_Bind, ListenableProperty<Boolean> BindablePojo, boolean negated) {
        super(component_to_Bind, BindablePojo);
        this.negated = negated;
        bound();
        /*
        for (var WrappedComponent : WrappedComponents) {
            BindUIListener(WrappedComponent);
        }
         */
    }

    public MCBoolProbarIndeterminate(JProgressBar component_to_Bind, ListenableProperty<Boolean> BindablePojo) {
        super(component_to_Bind, BindablePojo);
        this.negated = false;
        bound();
        /*
        for (var WrappedComponent : WrappedComponents) {
            BindUIListener(WrappedComponent);
        }
         */
    }

    @Override
    protected void setTheUIValue(JProgressBar Component, Boolean newValue) {
        if (newValue != null) {
            Component.setIndeterminate(negated ? !newValue : newValue);
        }
    }

    @Override
    protected void UnboundUIListener(JProgressBar Component) {
        // Component.removePropertyChangeListener(MyPropertyListener);
    }

    @Override
    protected void BindUIListener(JProgressBar Component) {
        // Component.addPropertyChangeListener(EDITABLEPROPERTY, MyPropertyListener);
    }

    @Override
    protected Boolean getUIValueFor(JProgressBar component) {
        return negated ? !component.isIndeterminate() : component.isIndeterminate();
    }

}
