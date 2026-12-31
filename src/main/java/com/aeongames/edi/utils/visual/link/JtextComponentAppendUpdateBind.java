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
import com.aeongames.edi.utils.pojo.PropertyPojo;
import javax.swing.text.BadLocationException;
import javax.swing.text.JTextComponent;

/**
 * Adds each new value of a property at the end of a text component, like a log.
 * It works only from the property to the component.
 * <p>
 * The value that the property has at the start is not added, only the later
 * ones. So nothing is shown twice if the component is connected again.
 * <p>
 * <strong>Repeated values:</strong> a {@link PropertyPojo} ignores a value that
 * is equal to the current one, so it is not added again. For example, A, A, B
 * and A is shown as A, B and A.
 * <p>
 * The text that is still waiting when {@link #unbind()} is called is discarded.
 *
 * @author Eduardo Vindas (cartman at aeongames dot com)
 */
public class JtextComponentAppendUpdateBind extends CachedUniDirectionalBind<String, JTextComponent> {

    /**
     * Connects them.
     *
     * @param component the text component.
     * @param pojo the property.
     */
    public JtextComponentAppendUpdateBind(JTextComponent component, ListenableProperty<String> pojo) {
        super(component, pojo);
    }

    /**
     * Does nothing, because the changes of the component are ignored.
     *
     * @param Component not used.
     */
    @Override
    protected void bindUIListener(JTextComponent Component) {
    }

    /**
     * Does nothing, because there is no listener.
     *
     * @param Component not used.
     */
    @Override
    protected void unbindUIListener(JTextComponent Component) {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    protected String getUIValueFor(JTextComponent component) {
        return component.getText();
    }

    /**
     * Adds the text at the end of the component.
     *
     * @param Component the component.
     * @param newValue the text to add.
     */
    @Override
    protected void setTheUIValue(JTextComponent Component, String newValue) {
        var doc = Component.getDocument();
        try {
            doc.insertString(doc.getLength(), newValue, null);
        } catch (BadLocationException ex) {
            //the end of the text is always a valid position
        }
    }

}
