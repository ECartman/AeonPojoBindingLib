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
 * Connects a property with the text of a {@link JLabel}, in both directions.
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
     * Connects them. The component shows the value of the property from the
     * start. If the property is null, it takes the value of the component.
     *
     * @param component the label.
     * @param pojo the property.
     */
    public JLabelComponentBind(JLabel component, ListenableProperty<String> pojo) {
        super(component, pojo);
        bindUIListener();
    }

    /**
     * Connects them, and lets you choose which side is updated if the values
     * are different.
     *
     * @param component the label.
     * @param pojo the property.
     * @param howBindSync the side to update.
     */
    public JLabelComponentBind(JLabel component, ListenableProperty<String> pojo, BindSync howBindSync) {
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
     * Returns the text of the label.
     *
     * @return the text. It can be null.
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
     * The label shows an empty text if the property is null.
     *
     * @return an empty text.
     */
    @Override
    protected String nullReplacement() {
        return "";
    }
}
