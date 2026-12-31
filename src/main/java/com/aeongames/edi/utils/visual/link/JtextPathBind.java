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
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.Document;
import javax.swing.text.JTextComponent;
import com.aeongames.edi.utils.pojo.ListenableProperty;
import com.aeongames.edi.utils.pojo.PathPropertyPojo;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

/**
 * Connects a property that has a {@link Path} with the text of a {@link
 * JTextComponent}, in both directions.
 * <p>
 * If the document of the component is replaced (see {@link
 * JTextComponent#setDocument(Document)}), the binding follows the new one, and
 * the property takes its text.
 * <p>
 * While the text is blank or is not a valid path, the property keeps its last
 * path. Use {@link #hasValidPath()} to tell the user. The rules of a {@link
 * PathPropertyPojo} can still reject a valid path.
 * <p>
 * If those rules read the disk (see {@link PathPropertyPojo#checksDisk()}), the
 * property is not updated on each key. It is updated when the user stops typing
 * for a moment, or leaves the component. Use {@link #updateNow()} if you need
 * the path before that.
 *
 * @author Eduardo Vindas (cartman at aeongames dot com)
 */
public class JtextPathBind extends BaseBiDirectionalBind<Path, JTextComponent>{

    private static final String DOCUMENTPROPERTY = "document";

    private final DocumentListener DocListener= new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                textChanged();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                textChanged();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                textChanged();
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
     * The milliseconds without typing before the path is sent to a property
     * that reads the disk.
     */
    private static final int TYPINGDELAY = 300;
    private final Timer TypingTimer = new Timer(TYPINGDELAY, (e) -> updatePojo());
    private final FocusListener LeaveListener = new FocusAdapter() {
        @Override
        public void focusLost(FocusEvent e) {
            updateNow();
        }
    };

    /**
     * Connects them. The component shows the value of the property from the
     * start. If the property is null, it takes the value of the component.
     *
     * @param component the text component.
     * @param pojo the property.
     */
    public JtextPathBind(JTextComponent component, ListenableProperty<Path> pojo) {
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
    public JtextPathBind(JTextComponent component, ListenableProperty<Path> pojo,BindSync howBindSync) {
        super(component,pojo,howBindSync);             
        bindUIListener();
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    protected final void bindUIListener(){        
        getUIComponent().getDocument().addDocumentListener(DocListener);
        getUIComponent().addPropertyChangeListener(DOCUMENTPROPERTY, DocReplacedListener);
        TypingTimer.setRepeats(false);
        getUIComponent().addFocusListener(LeaveListener);
    }

    /**
     * Updates the property now, or when the user stops typing if the property
     * reads the disk.
     */
    private void textChanged() {
        if (MutatingProperty.get()) {
            //The text comes from the property. It replaces what the user typed before.
            TypingTimer.stop();
        } else if (BoundPojo instanceof PathPropertyPojo pathPojo && pathPojo.checksDisk()) {
            TypingTimer.restart();
        } else {
            updatePojo();
        }
    }

    /**
     * Sends the text to the property now, if it is still waiting for the user
     * to stop typing. If not, it does nothing. Call it from the thread of the
     * window (EDT).
     */
    public final void updateNow() {
        if (TypingTimer.isRunning()) {
            TypingTimer.stop();
            updatePojo();
        }
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public final void unbindUIListener(){
        updateNow();
        getUIComponent().removeFocusListener(LeaveListener);
        getUIComponent().removePropertyChangeListener(DOCUMENTPROPERTY, DocReplacedListener);
        var currentDocument = getUIComponent().getDocument();
        if (currentDocument != null) {
            currentDocument.removeDocumentListener(DocListener);
        }
    }

    /**
     * Returns the text of the component as a path.
     *
     * @return the path, or null if the text is blank.
     * @throws java.nio.file.InvalidPathException if the text is not a valid
     * path.
     */
    @Override
    public synchronized Path getUIValue() {
        var text = getUIComponent().getText();
        return text == null || text.isBlank() ? null : Path.of(text);
    }

    /**
     * Checks if the text of the component is a valid path. It does not check if
     * the path exists.
     *
     * @return false if the text is blank or if it is not a valid path.
     */
    public final boolean hasValidPath() {
        try {
            return getUIValue() != null;
        } catch (InvalidPathException ex) {
            return false;
        }
    }

    /**
     * Checks if the text is a valid path.
     *
     * @return the same as {@link #hasValidPath()}.
     */
    @Override
    final boolean hasUsableUIValue() {
        return hasValidPath();
    }

    /**
     * Shows the complete path in the component.
     *
     * @param newValue the path to show.
     */
    @Override
    protected synchronized void setTheUIValue(Path newValue) {
        getUIComponent().setText(newValue.toAbsolutePath().toString());
    }

}
