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
 * this class Binds a {@link ListenableProperty} of {@link Integer} to a
 * {@link JSpinner} in a 2 way bind.
 * <br>
 * if the Model of the spinner is replaced while bound (see
 * {@link JSpinner#setModel(javax.swing.SpinnerModel)}) this binding follows the
 * new Model and the POJO is updated right away with its value.
 * <br>
 * only {@link Integer} values are sent to the POJO. while the spinner holds
 * something else, for example 2.5, the POJO keeps its last value.
 *
 * @author Eduardo Vindas (cartman at aeongames dot com)
 */
public class JSpinnerComponentBind extends BaseBiDirectionalBind<Integer, JSpinner> {

    private static final String MODELPROPERTY = "model";

    private final ChangeListener SpinnerchangeListener = (var e) -> {
        updatePojo();
    };

    /**
     * the Model of the spinner can be replaced while bound. the new model might
     * hold a different value thus we need to update the POJO.
     */
    private final PropertyChangeListener ModelReplacedListener = (PropertyChangeEvent evt) -> {
        updatePojo();
    };

    public JSpinnerComponentBind(JSpinner component, ListenableProperty<Integer> pojo) {
        super(component, pojo);              
        bindUIListener();
    }

    /**
     * same as the other constructor but allows to choose which side is updated
     * if the values are different when binding.
     *
     * @param component the {@link JSpinner} to Bind
     * @param pojo the {@link ListenableProperty} to bind
     * @param howBindSync the side to update
     */
    public JSpinnerComponentBind(JSpinner component, ListenableProperty<Integer> pojo, BindSync howBindSync) {
        super(component, pojo, howBindSync);
        bindUIListener();
    }

    @Override
    final boolean hasUsableUIValue() {
        return getUIValue() != null;
    }

    /**
     * the value of the spinner
     *
     * @return the value, or null if it is not an {@link Integer}
     */
    @Override
    public Integer getUIValue() {
        var currentUIValue = WrappedComponents.get(0).getModel().getValue();
        if (currentUIValue instanceof Integer UnderlineValue) {
            return UnderlineValue;
        }
        return null;
    }

    /**
     * {@inheritDoc }
     */
    @Override
    protected void setTheUIValue(Integer newValue) {
        getUIComponent().getModel().setValue(newValue);
    }

    /**
     * {@inheritDoc }
     */
    @Override
    protected final void bindUIListener() {
        //listen on the spinner, not on its model. the spinner follows the model if replaced.
        getUIComponent().addChangeListener(SpinnerchangeListener);
        getUIComponent().addPropertyChangeListener(MODELPROPERTY, ModelReplacedListener);
    }

    /**
     * {@inheritDoc }
     */
    @Override
    protected void unbindUIListener() {
        getUIComponent().removePropertyChangeListener(MODELPROPERTY, ModelReplacedListener);
        getUIComponent().removeChangeListener(SpinnerchangeListener);
    }

}
