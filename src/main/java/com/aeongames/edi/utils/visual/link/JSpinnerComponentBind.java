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
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.JSpinner;
import javax.swing.event.ChangeListener;

/**
 * Connects a property with a {@link JSpinner} of whole numbers, in both
 * directions.
 * <p>
 * If the model of the spinner is replaced (see {@link
 * JSpinner#setModel(javax.swing.SpinnerModel)}), the binding follows the new
 * one, and the property takes its value.
 * <p>
 * The property gets only {@link Integer} values. While the spinner has
 * something else, for example 2.5, the property keeps its last value.
 *
 * @author Eduardo Vindas (cartman at aeongames dot com)
 */
public class JSpinnerComponentBind extends BaseBiDirectionalBind<Integer, JSpinner> {

    private static final String MODELPROPERTY = "model";

    private final ChangeListener SpinnerchangeListener = (var e) -> {
        updatePojo();
    };

    /**
     * Updates the property if the model of the spinner is replaced, because the
     * new one can have another value.
     */
    private final PropertyChangeListener ModelReplacedListener = (PropertyChangeEvent evt) -> {
        updatePojo();
    };

    /**
     * Connects them. The component shows the value of the property from the
     * start. If the property is null, it takes the value of the component.
     *
     * @param component the spinner.
     * @param pojo the property.
     */
    public JSpinnerComponentBind(JSpinner component, ListenableProperty<Integer> pojo) {
        super(component, pojo);              
        bindUIListener();
    }

    /**
     * Connects them, and lets you choose which side is updated if the values
     * are different.
     *
     * @param component the spinner.
     * @param pojo the property.
     * @param howBindSync the side to update.
     */
    public JSpinnerComponentBind(JSpinner component, ListenableProperty<Integer> pojo, BindSync howBindSync) {
        super(component, pojo, howBindSync);
        bindUIListener();
    }

    /**
     * Checks if the spinner has a whole number.
     *
     * @return false if it has another type of value.
     */
    @Override
    final boolean hasUsableUIValue() {
        return getUIValue() != null;
    }

    /**
     * Returns the value of the spinner.
     *
     * @return the value, or null if it is not an {@link Integer}.
     */
    @Override
    public Integer getUIValue() {
        var currentUIValue = WrappedComponents.get(0).getModel().getValue();
        if (currentUIValue instanceof Integer number) {
            return number;
        }
        return null;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void setTheUIValue(Integer newValue) {
        getUIComponent().getModel().setValue(newValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected final void bindUIListener() {
        //listen to the spinner, not to its model, because the spinner follows a new model
        getUIComponent().addChangeListener(SpinnerchangeListener);
        getUIComponent().addPropertyChangeListener(MODELPROPERTY, ModelReplacedListener);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected void unbindUIListener() {
        getUIComponent().removePropertyChangeListener(MODELPROPERTY, ModelReplacedListener);
        getUIComponent().removeChangeListener(SpinnerchangeListener);
    }

}
