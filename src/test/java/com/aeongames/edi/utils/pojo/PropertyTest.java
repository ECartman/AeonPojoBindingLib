/*
 *  Copyright © 2026 Eduardo Vindas Cordoba.
 *
 *  This Source Code Form is subject to the terms of the Mozilla Public
 *  License, v. 2.0. If a copy of the MPL was not distributed with this
 *  file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package com.aeongames.edi.utils.pojo;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.api.Assertions.*;

/**
 * tests for {@link PropertyPojo} and {@link FastPropertyPojo}
 */
class PropertyTest {

    static Stream<Supplier<ListenableProperty<String>>> bothKinds() {
        return Stream.of(() -> new PropertyPojo<>("a"), () -> new FastPropertyPojo<>("a"));
    }

    @Test
    void repeatedValuesAreIgnoredByPropertyPojo() {
        var property = PropertyPojo.newStringPojo();
        var seen = new ArrayList<String>();
        property.addPropertyListener((source, value) -> seen.add(value));
        for (var value : List.of("A", "A", "B", "A")) {
            property.setValue(value);
        }
        assertEquals(List.of("A", "B", "A"), seen);
    }

    @ParameterizedTest
    @MethodSource("bothKinds")
    void listenerCanRemoveItselfWhileNotified(Supplier<ListenableProperty<String>> kind) {
        var property = kind.get();
        var calls = new int[2];
        property.addPropertyListener(new PropertyChangeListener<>() {
            @Override
            public void propertyChanged(ListenableProperty<String> source, String newValue) {
                calls[0]++;
                source.RemovePropertyListener(this);
            }
        });
        property.addPropertyListener((source, value) -> calls[1]++);
        property.setValue("b");
        property.setValue("c");
        property.setValue("d");
        assertArrayEquals(new int[]{1, 3}, calls);
    }

    @ParameterizedTest
    @MethodSource("bothKinds")
    void otherThreadsCanWriteAfterTryUpdate(Supplier<ListenableProperty<String>> kind) throws InterruptedException {
        var property = kind.get();
        assertTrue(property.tryUpdateProperty("b"));
        runDaemons(Duration.ofSeconds(10), () -> property.setValue("c"));
        assertEquals("c", property.getValue());
    }

    @Test
    void twoWritersDoNotDeadlock() throws InterruptedException {
        var property = new FastPropertyPojo<Integer>(0);
        property.addPropertyListener((source, value) -> {
        });
        Runnable writer = () -> {
            for (int i = 0; i < 100_000; i++) {
                property.setValue(i);
            }
        };
        runDaemons(Duration.ofSeconds(60), writer, writer);
        assertEquals(99_999, property.getValue());
    }

    /**
     * daemon threads, so a deadlock fails the test and does not block Maven.
     */
    private static void runDaemons(Duration limit, Runnable... tasks) throws InterruptedException {
        var threads = Stream.of(tasks).map(task -> Thread.ofPlatform().daemon().start(task)).toList();
        for (var thread : threads) {
            assertTrue(thread.join(limit), "the thread is blocked");
        }
    }
}
