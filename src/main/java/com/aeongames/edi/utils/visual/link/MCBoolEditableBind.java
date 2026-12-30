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
 *
 * @author Eduardo Vindas (cartman at aeongames dot com)
 */
public class MCBoolEditableBind extends UniDirBroadcastBind<Boolean, JTextComponent> {
    private final boolean negated;
    private static final String EDITABLEPROPERTY = "editable";

    public MCBoolEditableBind(JTextComponent component_to_Bind, ListenableProperty<Boolean> BindablePojo) {
        super(component_to_Bind, BindablePojo);
        negated=false;
        bound();
        /**
         *
         * for (var WrappedComponent : WrappedComponents) {
         * BindUIListener(WrappedComponent); }
         */
    }
    
    public MCBoolEditableBind(JTextComponent component_to_Bind, ListenableProperty<Boolean> BindablePojo, boolean negated) {
        super(component_to_Bind, BindablePojo);
        this.negated=negated;
        bound();
        /**
         *
         * for (var WrappedComponent : WrappedComponents) {
         * BindUIListener(WrappedComponent); }
         */
    }

    @Override
    protected void setTheUIValue(JTextComponent Component, Boolean newValue) {
        Objects.requireNonNull(newValue);
        Component.setEditable(negated ? !newValue : newValue);
        Component.setEnabled(negated ? !newValue : newValue);
    }

    @Override
    protected void UnboundUIListener(JTextComponent Component) {
        // Component.removePropertyChangeListener(MyPropertyListener);
    }

    @Override
    protected void BindUIListener(JTextComponent Component) {
        // Component.addPropertyChangeListener(EDITABLEPROPERTY, MyPropertyListener);
    }

    @Override
    protected Boolean getUIValueFor(JTextComponent component) {
        return negated ? !component.isEditable() : component.isEditable();
    }

}
