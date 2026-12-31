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
import java.util.Objects;
import javax.swing.JProgressBar;

/**
 * Connects a property with the value of a {@link JProgressBar}.
 * <p>
 * It works only from the property to the progress bar. A change of the progress
 * bar does not update the property. The only exception is at the start: if the
 * property is null, it takes the value of the progress bar.
 *
 * @see BaseBiDirectionalBind
 * @see JProgressBar
 * @author Eduardo Vindas (cartman at aeongames dot com)
 */
public class JprogressComponentBind extends BaseBiDirectionalBind<Integer, JProgressBar> {

    private static final String LABELPROPERTY = "text";
    private final PropertyChangeListener Listener = (PropertyChangeEvent evt) -> {
        if (Objects.equals(evt.getPropertyName(), LABELPROPERTY)) {
            updatePojo();
        }
    };

    /**
     * Connects them. The component shows the value of the property from the
     * start. If the property is null, it takes the value of the component.
     *
     * @param component the progress bar.
     * @param pojo the property.
     */
    public JprogressComponentBind(JProgressBar component, ListenableProperty<Integer> pojo) {
        super(component, pojo);
        bindUIListener();
    }

    /**
     * Connects them, and lets you choose which side is updated if the values
     * are different.
     *
     * @param component the progress bar.
     * @param pojo the property.
     * @param howBindSync the side to update.
     */
    public JprogressComponentBind(JProgressBar component, ListenableProperty<Integer> pojo, BindSync howBindSync) {
        super(component, pojo, howBindSync);
        bindUIListener();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected final void bindUIListener() {
        getUIComponent().addPropertyChangeListener(LABELPROPERTY, Listener);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public final void unbindUIListener() {
        getUIComponent().removePropertyChangeListener(LABELPROPERTY, Listener);
    }

    /**
     * Returns the value of the progress bar.
     *
     * @return the value.
     */
    @Override
    public synchronized Integer getUIValue() {
        return getUIComponent().getValue();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected synchronized void setTheUIValue(Integer newValue) {
        getUIComponent().setValue(newValue);
    }

    /**
     * The progress bar shows 0 if the property is null.
     *
     * @return 0.
     */
    @Override
    protected Integer nullReplacement() {
        return 0;
    }
}
