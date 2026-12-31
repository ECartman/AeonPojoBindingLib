/* 
 *  Copyright © 2025,2026 Eduardo Vindas Cordoba.
 *  
 *  This Source Code Form is subject to the terms of the Mozilla Public
 *  License, v. 2.0. If a copy of the MPL was not distributed with this
 *  file, You can obtain one at https://mozilla.org/MPL/2.0/.
 * 
 */
package com.aeongames.edi.utils.visual.link;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.Document;
import javax.swing.text.JTextComponent;
import com.aeongames.edi.utils.pojo.ListenableProperty;

/**
 * Connects a property with the text of a {@link JTextComponent}, in both
 * directions.
 * <p>
 * If the document of the component is replaced (see {@link
 * JTextComponent#setDocument(Document)}), the binding follows the new one, and
 * the property takes its text.
 *
 * @author Eduardo Vindas (cartman at aeongames dot com)
 */
public class JtextComponentBind extends BaseBiDirectionalBind<String, JTextComponent>{

    private static final String DOCUMENTPROPERTY = "document";

    private final DocumentListener DocListener= new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updatePojo();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updatePojo();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updatePojo();
            }
        };

    /**
     * Listens to the new document if the one of the component is replaced, and
     * stops listening to the old one.
     */
    private final PropertyChangeListener DocReplacedListener = (PropertyChangeEvent evt) -> {
        if (evt.getOldValue() instanceof Document oldDocument) {
            oldDocument.removeDocumentListener(DocListener);
        }
        if (evt.getNewValue() instanceof Document newDocument) {
            newDocument.addDocumentListener(DocListener);
            updatePojo();
        }
    };

    /**
     * Connects them. The component shows the value of the property from the
     * start. If the property is null, it takes the value of the component.
     *
     * @param component the text component.
     * @param pojo the property.
     */
    public JtextComponentBind(JTextComponent component, ListenableProperty<String> pojo) {
        super(component,pojo);                
        bindUIListener();
    }

    /**
     * Connects them, and lets you choose which side is updated if the values
     * are different.
     *
     * @param component the text component.
     * @param pojo the property.
     * @param howBindSync the side to update.
     */
    public JtextComponentBind(JTextComponent component, ListenableProperty<String> pojo, BindSync howBindSync) {
        super(component, pojo, howBindSync);
        bindUIListener();
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    protected final void bindUIListener(){        
        getUIComponent().getDocument().addDocumentListener(DocListener);
        getUIComponent().addPropertyChangeListener(DOCUMENTPROPERTY, DocReplacedListener);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public final void unbindUIListener(){
        getUIComponent().removePropertyChangeListener(DOCUMENTPROPERTY, DocReplacedListener);
        var currentDocument = getUIComponent().getDocument();
        if (currentDocument != null) {
            currentDocument.removeDocumentListener(DocListener);
        }
    }

    /**
     * Returns the text of the component.
     *
     * @return the text.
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

}
