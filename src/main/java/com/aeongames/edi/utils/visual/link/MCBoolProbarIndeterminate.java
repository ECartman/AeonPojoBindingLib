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
 * Tells one or more progress bars, with a property, that the end is not known.
 * Then the progress bar shows only that there is work.
 *
 * @see #addComponent
 * @author Eduardo Vindas (cartman at aeongames dot com)
 */
public class MCBoolProbarIndeterminate extends UniDirBroadcastBind<Boolean, JProgressBar> {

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
     * @param negated true to use the opposite value: true in the property is
     * false in the component.
     */
    public MCBoolProbarIndeterminate(JProgressBar component_to_Bind, ListenableProperty<Boolean> BindablePojo, boolean negated) {
        super(component_to_Bind, BindablePojo);
        this.negated = negated;
        bind();
    }

    /**
     * Connects them. The component shows the value of the property from the
     * start. If the property is null, it takes the value of the component.
     *
     * @param component_to_Bind the component.
     * @param BindablePojo the property.
     */
    public MCBoolProbarIndeterminate(JProgressBar component_to_Bind, ListenableProperty<Boolean> BindablePojo) {
        super(component_to_Bind, BindablePojo);
        this.negated = false;
        bind();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void setTheUIValue(JProgressBar Component, Boolean newValue) {
        if (newValue != null) {
            Component.setIndeterminate(negated ? !newValue : newValue);
        }
    }

    /**
     * Does nothing, because there is no listener.
     *
     * @param Component not used.
     */
    @Override
    protected void unbindUIListener(JProgressBar Component) {
    }

    /**
     * Does nothing, because the changes of the component are ignored.
     *
     * @param Component not used.
     */
    @Override
    protected void bindUIListener(JProgressBar Component) {
    }

    /**
     * Returns the value for the property.
     *
     * @param component the component.
     * @return true if its end is not known, or the opposite if it is negated.
     */
    @Override
    protected Boolean getUIValueFor(JProgressBar component) {
        return negated ? !component.isIndeterminate() : component.isIndeterminate();
    }

}
