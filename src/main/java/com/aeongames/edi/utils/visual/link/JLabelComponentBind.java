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
import javax.swing.JLabel;

/**
 * A {@link BaseBiDirectionalBind} that binds a {@link JLabel} and a
 * {@link ListenableProperty} in a 1:1 bidirectional Binding. It would be Rare
 * for a {@link JLabel} to send updates <strong>From</strong>
 * the UI into the Bean. but if required it should work just fine.
 *
 * @see BaseBiDirectionalBind
 * @see JLabel
 * @author Eduardo Vindas (cartman at aeongames dot com)
 */
public class JLabelComponentBind extends BaseBiDirectionalBind<String, JLabel> {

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
     * @param component the {@link JLabel} to Bind
     * @param pojo the {@link ListenableProperty} to bind
     */
    public JLabelComponentBind(JLabel component, ListenableProperty<String> pojo) {
        super(component, pojo);
        BindUIListener();
    }

    /**
     * same as the other constructor but allows to choose which side is updated
     * if the values are different when binding.
     *
     * @param component the {@link JLabel} to Bind
     * @param pojo the {@link ListenableProperty} to bind
     * @param howBindSync the side to update
     */
    public JLabelComponentBind(JLabel component, ListenableProperty<String> pojo, BindSync howBindSync) {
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
     * return the text for the Bounded {@link JLabel}
     * @return the value currently holding on the UI. null if none.
     */
    @Override
    public synchronized String getUIValue() {
        return getUIComponent().getText();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected synchronized void setTheUIValue(String newValue) {
        getUIComponent().setText(newValue);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected String nullRemplacement() {
        return "";
    }
    
    

}
