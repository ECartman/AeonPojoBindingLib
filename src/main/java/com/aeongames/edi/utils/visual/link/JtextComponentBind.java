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
 * this class Binds a
 * {@code PropertyChangeListener<String, ListenableProperty<String>} to an
 * {@code JTextComponent} in a 2 way bind.
 * <br>
 * if the Document of the component is replaced while bound (see
 * {@link JTextComponent#setDocument(Document)}) this binding follows the new
 * Document and the POJO is updated right away with its text.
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
     * the Document of the component can be replaced while bound. when that
     * happens we need to stop listening the old one and listen to the new one.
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

    public JtextComponentBind(JTextComponent component, ListenableProperty<String> pojo) {
        super(component,pojo);                
        BindUIListener();
    }

    /**
     * same as the other constructor but allows to choose which side is updated
     * if the values are different when binding.
     *
     * @param component the {@link JTextComponent} to Bind
     * @param pojo the {@link ListenableProperty} to bind
     * @param howBindSync the side to update
     */
    public JtextComponentBind(JTextComponent component, ListenableProperty<String> pojo, BindSync howBindSync) {
        super(component, pojo, howBindSync);
        BindUIListener();
    }
    
    @Override
    protected final void BindUIListener(){        
        getUIComponent().getDocument().addDocumentListener(DocListener);
        getUIComponent().addPropertyChangeListener(DOCUMENTPROPERTY, DocReplacedListener);
    }
    
    @Override
    public final void UnboundUIListener(){
        getUIComponent().removePropertyChangeListener(DOCUMENTPROPERTY, DocReplacedListener);
        var currentDocument = getUIComponent().getDocument();
        if (currentDocument != null) {
            currentDocument.removeDocumentListener(DocListener);
        }
    }

    /**
     * return the Text of this property.or null if not found.
     * @return the value currently holding on the UI. null if none.
     */
    @Override
    public synchronized String getUIValue() {
        return getUIComponent().getText();
    }

    @Override
    protected synchronized void setTheUIValue(String newValue) {       
        getUIComponent().setText(newValue);
    }

}
