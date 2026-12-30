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
 * this class Binds a
 * {@code PropertyChangeListener<Path, ListenableProperty<Path>>} to an
 * {@code JTextComponent} in a 2 way bind.
 * <br>
 * if the Document of the component is replaced while bound (see
 * {@link JTextComponent#setDocument(Document)}) this binding follows the new
 * Document and the POJO is updated right away with its text.
 * <br>
 * while the text is blank or is not a valid path (for example it has a character
 * that is not allowed) the POJO keeps its last path. use
 * {@link #hasValidPath()} to tell the user. a valid path can still be rejected by
 * the rules of a {@link com.aeongames.edi.utils.pojo.PathPropertyPojo}.
 * <br>
 * if the rules of the {@link PathPropertyPojo} read the disk (see
 * {@link PathPropertyPojo#checksDisk()}) the POJO is not updated on each key. it
 * is updated once the user stops typing for a moment, or leaves the component.
 * use {@link #updateNow()} if the value is needed before that.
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

    /**
     * milliseconds without typing before the path is sent to a POJO that reads
     * the disk
     */
    private static final int TYPINGDELAY = 300;
    private final Timer TypingTimer = new Timer(TYPINGDELAY, (e) -> updatePojo());
    private final FocusListener LeaveListener = new FocusAdapter() {
        @Override
        public void focusLost(FocusEvent e) {
            updateNow();
        }
    };

    public JtextPathBind(JTextComponent component, ListenableProperty<Path> pojo) {
        super(component,pojo);             
        bindUIListener();
    }
    
    public JtextPathBind(JTextComponent component, ListenableProperty<Path> pojo,BindSync howBindSync) {
        super(component,pojo,howBindSync);             
        bindUIListener();
    }
    
    @Override
    protected final void bindUIListener(){        
        getUIComponent().getDocument().addDocumentListener(DocListener);
        getUIComponent().addPropertyChangeListener(DOCUMENTPROPERTY, DocReplacedListener);
        TypingTimer.setRepeats(false);
        getUIComponent().addFocusListener(LeaveListener);
    }

    private void textChanged() {
        if (MutatingProperty.get()) {
            //the text comes from the POJO. what the user typed before is replaced.
            TypingTimer.stop();
        } else if (BoundPojo instanceof PathPropertyPojo pathPojo && pathPojo.checksDisk()) {
            TypingTimer.restart();
        } else {
            updatePojo();
        }
    }

    /**
     * sends the text to the POJO now, if it is still waiting for the user to stop
     * typing. otherwise it does nothing. needs to be called from the EDT.
     */
    public final void updateNow() {
        if (TypingTimer.isRunning()) {
            TypingTimer.stop();
            updatePojo();
        }
    }
    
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
     * return the Text of the component as a {@link Path}.
     * @return the Path for the text currently holding on the UI. null if the text
     * is blank
     * @throws java.nio.file.InvalidPathException if the text is not a valid Path
     */
    @Override
    public synchronized Path getUIValue() {
        var text = getUIComponent().getText();
        return text == null || text.isBlank() ? null : Path.of(text);
    }

    /**
     * checks if the text of the component is a valid path. it does not check if
     * the path exists.
     *
     * @return false if the text is blank or it is not a valid path.
     */
    public final boolean hasValidPath() {
        try {
            return getUIValue() != null;
        } catch (InvalidPathException ex) {
            return false;
        }
    }

    @Override
    final boolean hasUsableUIValue() {
        return hasValidPath();
    }

    @Override
    protected synchronized void setTheUIValue(Path newValue) {
        getUIComponent().setText(newValue.toAbsolutePath().toString());
    }

}
