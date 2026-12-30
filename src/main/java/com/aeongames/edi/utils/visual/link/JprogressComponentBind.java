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
 * A {@link BaseBiDirectionalBind} that binds a {@link JProgressBar} and a
 * {@link ListenableProperty} in a 1:1 Binding.
 * <br>
 * <strong>NOTE:</strong> in practice this works only from the POJO to the UI.
 * changing the value directly on the {@link JProgressBar} does not update the
 * POJO. the only exception is when binding: if the POJO value is null it takes
 * the current value of the {@link JProgressBar}.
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
     * Creates a Instance of {@link BaseBiDirectionalBind} that check for the
     * objects on the parameters are not null and then Bounds them.
     *
     * @see BaseBiDirectionalBind#BaseBiDirectionalBind(javax.swing.JComponent,
     * com.aeongames.edi.utils.Pojo.ListenableProperty)
     * @param component the {@link JProgressBar} to Bind
     * @param pojo the {@link ListenableProperty} to bind
     */
    public JprogressComponentBind(JProgressBar component, ListenableProperty<Integer> pojo) {
        super(component, pojo);
        BindUIListener();
    }

    /**
     * same as the other constructor but allows to choose which side is updated
     * if the values are different when binding.
     *
     * @param component the {@link JProgressBar} to Bind
     * @param pojo the {@link ListenableProperty} to bind
     * @param howBindSync the side to update
     */
    public JprogressComponentBind(JProgressBar component, ListenableProperty<Integer> pojo, BindSync howBindSync) {
        super(component, pojo, howBindSync);
        BindUIListener();
    }

    /**
     * {@inheritDoc }
     */
    @Override
    protected final void BindUIListener() {
        getUIComponent().addPropertyChangeListener(LABELPROPERTY, Listener);
    }

    /**
     * {@inheritDoc }
     */
    @Override
    public final void UnboundUIListener() {
        getUIComponent().removePropertyChangeListener(LABELPROPERTY, Listener);
    }

    /**
     * return the current value of the Bounded {@link JProgressBar}
     * @return the value currently holding on the UI.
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
     * {@inheritDoc}
     */
    @Override
    protected Integer nullRemplacement() {
        return 0;
    }
    
    

}
