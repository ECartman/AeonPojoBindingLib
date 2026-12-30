/*
 *  Copyright © 2026 Eduardo Vindas Cordoba.
 *
 *  This Source Code Form is subject to the terms of the Mozilla Public
 *  License, v. 2.0. If a copy of the MPL was not distributed with this
 *  file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package com.aeongames.edi.utils.visual.link;

import com.aeongames.edi.utils.pojo.BooleanPropertyPojo;
import com.aeongames.edi.utils.pojo.FastPropertyPojo;
import com.aeongames.edi.utils.pojo.PathPropertyPojo;
import com.aeongames.edi.utils.pojo.PathPropertyPojo.EnforcePolicy;
import com.aeongames.edi.utils.pojo.PathPropertyPojo.Restrict;
import com.aeongames.edi.utils.pojo.PropertyPojo;
import com.aeongames.edi.utils.visual.link.BaseBinder.BindSync;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JProgressBar;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.PlainDocument;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 * tests for the bindings. the components work without a screen.
 */
@Timeout(value = 60, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class BindingTest {

    private static void onUI(Runnable task) throws Exception {
        try {
            SwingUtilities.invokeAndWait(task);
        } catch (InvocationTargetException ex) {
            if (ex.getCause() instanceof Error error) {
                throw error;
            }
            throw ex;
        }
    }

    /**
     * runs the task on another thread while the UI thread waits. so the updates
     * are still in the queue when it returns.
     */
    private static void whileUIWaits(Runnable task) {
        var worker = Thread.ofPlatform().start(task);
        try {
            worker.join();
        } catch (InterruptedException ex) {
            throw new IllegalStateException(ex);
        }
    }

    @Test
    void uiShowsThePropertyFromTheStart() throws Exception {
        onUI(() -> {
            var label = new JLabel("old");
            new JLabelComponentBind(label, new PropertyPojo<>("hello"));
            assertEquals("hello", label.getText());

            var enabled = new BooleanPropertyPojo();
            enabled.setValue(false);
            var first = new JButton();
            var added = new JButton();
            new MCBoolCompEnableBind(first, enabled).addComponent(added);
            assertFalse(first.isEnabled());
            assertFalse(added.isEnabled());
        });
    }

    @Test
    void sideToUpdateCanBeChosen() throws Exception {
        onUI(() -> {
            var property = new PropertyPojo<>("");
            var label = new JLabel("Ready");
            new JLabelComponentBind(label, property, BindSync.SYNC_FROM_UI);
            assertEquals("Ready", property.getValue());
            assertEquals("Ready", label.getText());

            var untouched = new PropertyPojo<>("hello");
            new JLabelComponentBind(label, untouched, BindSync.DONT_SYNC);
            assertEquals("hello", untouched.getValue());
            assertEquals("Ready", label.getText());
        });
    }

    @Test
    void nullPropertyTakesTheValueOfTheUI() throws Exception {
        onUI(() -> {
            var property = new PropertyPojo<String>();
            new JLabelComponentBind(new JLabel("text"), property);
            assertEquals("text", property.getValue());

            var busy = new BooleanPropertyPojo();
            new MCBoolProbarIndeterminate(new JProgressBar(), busy, true);
            assertEquals(true, busy.getValue(), "not indeterminate, negated");
            var editable = new BooleanPropertyPojo();
            new MCBoolEditableBind(new JTextField(), editable, true);
            assertEquals(false, editable.getValue(), "editable, negated");
        });
    }

    @Test
    void pathBoxKeepsTheLastPathWhileTheTextIsNotAPath() throws Exception {
        onUI(() -> {
            var property = new PropertyPojo<Path>(Path.of("first"));
            var box = new JTextField("first");
            var binding = new JtextPathBind(box, property);
            for (var text : new String[]{"bad\0path", "", "  "}) {
                box.setText(text);
                assertFalse(binding.hasValidPath());
                assertEquals(Path.of("first"), property.getValue());
            }
            box.setText("second");
            assertTrue(binding.hasValidPath());
            assertEquals(Path.of("second"), property.getValue());
            assertDoesNotThrow(() -> new JtextPathBind(new JTextField("bad\0path"), new PropertyPojo<Path>()));
        });
    }

    @Test
    void pathWithRulesIsSentOnceTheUserStopsTyping(@TempDir Path folder) throws Exception {
        var property = new PathPropertyPojo(folder, Restrict.to_Folders, EnforcePolicy.Existence);
        var child = Files.createDirectory(folder.resolve("child"));
        var other = Files.createDirectory(folder.resolve("other"));
        var box = new JTextField();
        var sent = new CountDownLatch(1);
        var binding = new JtextPathBind[1];
        onUI(() -> {
            binding[0] = new JtextPathBind(box, property);
            assertEquals(folder.toString(), box.getText());
            property.addPropertyListener((source, value) -> sent.countDown());
            box.setText(child.toString());
            assertEquals(folder, property.getValue(), "still typing");
        });
        assertTrue(sent.await(20, TimeUnit.SECONDS));
        onUI(() -> {
            assertEquals(child, property.getValue());
            box.setText(other.toString());
            binding[0].updateNow();
            assertEquals(other, property.getValue());
            box.setText(folder.resolve("missing").toString());
            binding[0].updateNow();
            assertEquals(other, property.getValue(), "rejected by the rules");
            box.setText(child.toString());
            binding[0].unbind();
            assertEquals(child, property.getValue(), "typed before unbind");
            box.setText(other.toString());
            binding[0].updateNow();
            assertEquals(child, property.getValue(), "typed after unbind");
        });
    }

    @Test
    void propertyWinsOverTextThatIsStillWaiting(@TempDir Path folder) throws Exception {
        var property = new PathPropertyPojo(folder, Restrict.to_Folders, EnforcePolicy.Existence);
        var child = Files.createDirectory(folder.resolve("child"));
        var other = Files.createDirectory(folder.resolve("other"));
        onUI(() -> {
            var box = new JTextField();
            var binding = new JtextPathBind(box, property);
            box.setText(child.toString());
            property.setValue(other);
            assertEquals(other.toString(), box.getText());
            binding.updateNow();
            assertEquals(other, property.getValue());
        });
    }

    @Test
    void spinnerWithDecimalsKeepsTheLastWholeNumber() throws Exception {
        onUI(() -> {
            var number = new PropertyPojo<Integer>(4);
            var spinner = new JSpinner(new SpinnerNumberModel(1.5, 0, 9, .5));
            new JSpinnerComponentBind(spinner, number, BindSync.DONT_SYNC);
            spinner.setValue(2.5);
            assertEquals(4, number.getValue());
            spinner.setModel(new SpinnerNumberModel(3.5, 0, 9, .5));
            assertEquals(4, number.getValue());
            spinner.setModel(new SpinnerNumberModel(6, 0, 9, 1));
            assertEquals(6, number.getValue());
        });
    }

    @Test
    void allTheComponentsCanBeRemoved() throws Exception {
        onUI(() -> {
            var enabled = new BooleanPropertyPojo();
            enabled.setValue(true);
            var button = new JButton();
            var binding = new MCBoolCompEnableBind(button, enabled);
            binding.removeComponent(button);
            assertNull(binding.getUIValue());
            enabled.setValue(false);
            assertTrue(button.isEnabled());
            binding.addComponent(button);
            assertEquals(false, binding.getUIValue());
        });
    }

    @Test
    void replacedDocumentAndModelAreFollowed() throws Exception {
        onUI(() -> {
            var text = new PropertyPojo<>("x");
            var box = new JTextField("x");
            var boxBinding = new JtextComponentBind(box, text);
            box.setDocument(new PlainDocument());
            box.setText("typed");
            assertEquals("typed", text.getValue());
            boxBinding.unbind();
            box.setText("later");
            assertEquals("typed", text.getValue());

            var number = new PropertyPojo<Integer>(1);
            var spinner = new JSpinner(new SpinnerNumberModel(1, 0, 9, 1));
            var spinnerBinding = new JSpinnerComponentBind(spinner, number);
            spinner.setModel(new SpinnerNumberModel(5, 0, 9, 1));
            assertEquals(5, number.getValue());
            spinnerBinding.unbind();
            spinner.setValue(7);
            assertEquals(5, number.getValue());
        });
    }

    @Test
    void waitingUpdateIsDiscardedAfterUnbound() throws Exception {
        var property = new PropertyPojo<>("x");
        var label = new JLabel("x");
        onUI(() -> {
            var binding = new JLabelComponentBind(label, property);
            whileUIWaits(() -> property.setValue("late"));
            binding.unbind();
        });
        onUI(() -> assertEquals("x", label.getText()));
    }

    @Test
    void nullFromAnotherThreadUsesTheReplacement() throws Exception {
        var property = new PropertyPojo<Integer>(7);
        var bar = new JProgressBar();
        onUI(() -> {
            new JprogressComponentBind(bar, property);
            assertEquals(7, bar.getValue());
            whileUIWaits(() -> property.setValue(null));
        });
        onUI(() -> assertEquals(0, bar.getValue()));
    }

    @Test
    void appendedLinesAreNotLostWhenThePropertyEndsNull() throws Exception {
        var property = PropertyPojo.newStringPojo();
        var area = new JTextArea();
        onUI(() -> {
            new JtextComponentAppendUpdateBind(area, property);
            whileUIWaits(() -> {
                property.setValue("one ");
                property.setValue("two");
                property.setValue(null);
            });
        });
        onUI(() -> assertEquals("one two", area.getText()));
    }

    @Test
    void appendingCanCauseAnotherUpdate() throws Exception {
        var property = PropertyPojo.newStringPojo();
        var area = new JTextArea();
        var once = new AtomicBoolean();
        onUI(() -> {
            new JtextComponentAppendUpdateBind(area, property);
            area.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    if (once.compareAndSet(false, true)) {
                        SwingUtilities.invokeLater(() -> property.setValue("second"));
                        property.setValue("nested ");
                    }
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                }
            });
            whileUIWaits(() -> property.setValue("first "));
        });
        onUI(() -> {
        });
        onUI(() -> assertTrue(area.getText().endsWith("second"), area.getText()));
    }

    @Test
    void screenShowsTheLastValueOfAFastProperty() throws Exception {
        var property = new FastPropertyPojo<Integer>(0);
        var bar = new JProgressBar(0, 1_000_000);
        onUI(() -> new JprogressComponentBind(bar, property));
        int value = 0;
        for (int round = 0; round < 1000; round++) {
            for (int i = 0; i < 20; i++) {
                property.setValue(++value);
            }
            onUI(() -> {
            });
            final int expected = value;
            onUI(() -> assertEquals(expected, bar.getValue()));
        }
    }
}
