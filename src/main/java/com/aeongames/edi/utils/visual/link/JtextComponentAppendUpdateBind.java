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
 * this class is a Binding that Works only on One Way (towards the UI. any
 * change made from the UI will be ignored. furthermore this Implementation is
 * intended for Appending new text to a text Component, whenever the update is
 * done on the UI side we don't care. also the Bounded property might or might
 * not be logging or keeping track of the changes. EACH DISTINCT UPDATE (as
 * repeated values are ignored by the POJO) is intended to be understood as a new
 * chunk of data that needs to be added into the component.
 * <br>
 * <strong>NOTE:</strong> with a {@link PropertyPojo} a value that is equal to the
 * one before it is not an update, thus it is not appended again. for example
 * "A", "A", "B", "A" is shown as "A", "B", "A".
 * <br>
 * the value that the POJO holds when binding is not added, only the ones set
 * after that. so nothing is shown twice if the component is bound again.
 * <br>
 * text that is still waiting to be shown when {@link #unbind()} is called is
 * discarded.
 *
 * @author Eduardo Vindas (cartman at aeongames dot com)
 */
public class JtextComponentAppendUpdateBind extends CachedUniDirectionalBind<String, JTextComponent> {

    public JtextComponentAppendUpdateBind(JTextComponent component, ListenableProperty<String> pojo) {
        super(component, pojo);
        //we dont need bindings from UI.
        /*
        for (var WrappedComponent : WrappedComponents) {
            bindUIListener(WrappedComponent);
        }*/
    }

    @Override
    protected void bindUIListener(JTextComponent Component) {
        //we dont need to unbind. 
    }

    @Override
    protected void unbindUIListener(JTextComponent Component) {
        //we dont need to unbind. 
    }

    @Override
    protected String getUIValueFor(JTextComponent component) {
        return component.getText();
    }

    @Override
    protected void setTheUIValue(JTextComponent Component, String newValue) {
        var doc = Component.getDocument();
        try {
            doc.insertString(doc.getLength(), newValue, null);
        } catch (BadLocationException ex) {
        }
    }

}
