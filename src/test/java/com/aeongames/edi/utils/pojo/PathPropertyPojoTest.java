/*
 *  Copyright © 2026 Eduardo Vindas Cordoba.
 *
 *  This Source Code Form is subject to the terms of the Mozilla Public
 *  License, v. 2.0. If a copy of the MPL was not distributed with this
 *  file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */
package com.aeongames.edi.utils.pojo;

import com.aeongames.edi.utils.pojo.PathPropertyPojo.EnforcePolicy;
import com.aeongames.edi.utils.pojo.PathPropertyPojo.Restrict;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 * tests for the rules of {@link PathPropertyPojo}
 */
class PathPropertyPojoTest {

    @TempDir
    Path folder;

    @Test
    void newFileIsAcceptedByAllSettersWhenItMustNotExist() throws IOException {
        var property = new PathPropertyPojo(folder.resolve("0"), Restrict.to_Files, EnforcePolicy.NonExistance);
        property.setValue(folder.resolve("1"));
        assertEquals(folder.resolve("1"), property.getValue());
        assertTrue(property.tryUpdateProperty(folder.resolve("2")));
        property.setValueEx(folder.resolve("3"));
        assertEquals(folder.resolve("3"), property.getValue());
    }

    @Test
    void wrongPathsAreRejectedByAllSetters() throws IOException {
        var start = folder.resolve("new");
        var existing = Files.createFile(folder.resolve("existing"));
        var property = new PathPropertyPojo(start, Restrict.to_Files, EnforcePolicy.NonExistance);
        property.setValue(existing);
        assertFalse(property.tryUpdateProperty(existing));
        assertThrows(FileAlreadyExistsException.class, () -> property.setValueEx(existing));
        assertEquals(start, property.getValue());

        var folders = new PathPropertyPojo(folder, Restrict.to_Folders, EnforcePolicy.Existance);
        folders.setValue(existing);
        assertFalse(folders.tryUpdateProperty(existing));
        assertThrows(IOException.class, () -> folders.setValueEx(existing));
        assertEquals(folder, folders.getValue());
    }

    @Test
    void noPathIsRejectedWhenThePathIsRequired() throws IOException {
        var property = new PathPropertyPojo(folder, Restrict.to_Folders, EnforcePolicy.Existance);
        for (var text : new String[]{null, "", "  "}) {
            assertThrows(NullPointerException.class, () -> property.setValue(text));
            assertThrows(NullPointerException.class, () -> property.setValueEx(text));
            assertFalse(property.tryUpdateProperty(text));
        }
        assertEquals(folder, property.getValue());
    }

    @Test
    void blankTextMeansNoPathWhenItIsOptional() {
        var property = new PathPropertyPojo(folder);
        property.setValue("");
        assertNull(property.getValue());
        assertNull(new PathPropertyPojo(" ").getValue());
    }

    @Test
    void textThatIsNotAPathIsRejectedByTryUpdate() throws IOException {
        var property = new PathPropertyPojo(folder);
        assertFalse(property.tryUpdateProperty("bad\0path"));
        assertEquals(folder, property.getValue());
    }
}
