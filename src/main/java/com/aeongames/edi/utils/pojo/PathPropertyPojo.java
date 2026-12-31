/* 
 *  Copyright © 2025,2026 Eduardo Vindas Cordoba.
 *  
 *  This Source Code Form is subject to the terms of the Mozilla Public
 *  License, v. 2.0. If a copy of the MPL was not distributed with this
 *  file, You can obtain one at https://mozilla.org/MPL/2.0/.
 * 
 */
package com.aeongames.edi.utils.pojo;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.Objects;

/**
 * A property with a {@link Path}. It can have rules, for example that it must
 * be a folder that exists.
 * <p>
 * All the setters use the same rules. The {@link Restrict type} (file or
 * folder) is only checked if the path exists. Use {@link
 * EnforcePolicy#Existence} if it must exist. If a path does not follow the
 * rules:
 * <ul>
 * <li>setValue ignores it.</li>
 * <li>tryUpdateProperty returns false.</li>
 * <li>setValueEx throws an exception.</li>
 * </ul>
 *
 * <p>The value null is only accepted if {@link #allowsNull()}. If not, setValue
 * and setValueEx throw a {@link NullPointerException}.</p>
 *
 * <p>A null or blank text means that there is no path, and it is the same as
 * null. It does <strong>not</strong> mean the current folder.</p>
 *
 * @author Eduardo Vindas (cartman at aeongames dot com)
 */
public final class PathPropertyPojo extends PropertyPojo<Path> {

    //<editor-fold defaultstate="collapsed" desc="Enums">
    /**
     * The type that the path must have, if it exists.
     */
    public enum Restrict {
        /**
         * It must be a folder.
         */
        to_Folders,
        /**
         * It must be a file.
         */
        to_Files,
        /**
         * It can be a file or a folder.
         */
        to_none;
    }

    /**
     * Tells if the path must exist.
     */
    public enum EnforcePolicy {
        /**
         * It must exist.
         */
        Existence,
        /**
         * It must not exist.
         */
        NonExistence,
        /**
         * It can exist or not.
         */
        Indifferent;
    }
    //</editor-fold>

    //<editor-fold defaultstate="collapsed" desc="Properties">
    /**
     * The type that the path must have.
     */
    private Restrict Restriction;
    /**
     * Tells if the path must exist.
     */
    private EnforcePolicy checkPathType;
    //</editor-fold>

    //<editor-fold defaultstate="collapsed" desc="Constructors">
    /**
     * Creates the property without rules, and with the value null.
     */
    public PathPropertyPojo() {
        super();
        Restriction = Restrict.to_none;
        checkPathType = EnforcePolicy.Indifferent;
    }

    /**
     * Creates the property without rules. It does not read the disk.
     *
     * @param initial the first path. It can be null.
     */
    public PathPropertyPojo(final Path initial) {
        super(initial);
        Restriction = Restrict.to_none;
        checkPathType = EnforcePolicy.Indifferent;
    }

    /**
     * Creates the property without rules. It does not read the disk.
     *
     * @param initial the first path. If it is null or blank, the value is null.
     * @throws InvalidPathException if the text is not a valid path.
     */
    public PathPropertyPojo(final String initial) {
        this(toPath(initial));
    }

    /**
     * Creates the property with rules.
     *
     * @param initial the first path. A blank text is the same as null.
     * @param pathRestriction the type that the path must have.
     * @param policy tells if the path must exist.
     * @throws FileNotFoundException if the path must exist, but it does not.
     * @throws FileAlreadyExistsException if the path must not exist, but it
     * does.
     * @throws IOException if it exists, but it is not of the correct type (file
     * or folder).
     * @throws NullPointerException if it is null and that is not accepted. See
     * {@link #allowsNull()}.
     * @throws InvalidPathException if the text is not a valid path.
     */
    public PathPropertyPojo(final String initial, final Restrict pathRestriction, final EnforcePolicy policy) throws IOException, FileNotFoundException, FileAlreadyExistsException {
        this(toPath(initial), pathRestriction, policy);
    }

    /**
     * Creates the property with rules.
     *
     * @param initial the first path.
     * @param pathRestriction the type that the path must have.
     * @param policy tells if the path must exist.
     * @throws FileNotFoundException if the path must exist, but it does not.
     * @throws FileAlreadyExistsException if the path must not exist, but it
     * does.
     * @throws IOException if it exists, but it is not of the correct type (file
     * or folder).
     * @throws NullPointerException if it is null and that is not accepted. See
     * {@link #allowsNull()}.
     */
    public PathPropertyPojo(final Path initial, final Restrict pathRestriction, final EnforcePolicy policy) throws IOException {
        super(initial);
        Restriction = pathRestriction;
        checkPathType = policy;
        checkSettings(initial);
    }

    //</editor-fold>
    /**
     * Tells if the rules accept that there is no path.
     *
     * @return true if the value can be null.
     */
    public boolean allowsNull() {
        var allowed = Objects.equals(Restriction, Restrict.to_none);
        allowed = allowed && !Objects.equals(checkPathType, EnforcePolicy.Existence);
        return allowed;
    }

    /**
     * Tells if the rules need to read the disk each time that a new path is
     * set. This can take time in a slow network folder.
     *
     * @return false if any path is accepted.
     */
    public boolean checksDisk() {
        return Restriction != Restrict.to_none || checkPathType != EnforcePolicy.Indifferent;
    }

    /**
     * Checks if a path follows the rules.
     *
     * @param initial the path to check.
     * @throws FileNotFoundException if the path must exist, but it does not.
     * @throws FileAlreadyExistsException if the path must not exist, but it
     * does.
     * @throws IOException if it exists, but it is not of the correct type (file
     * or folder).
     * @throws NullPointerException if it is null and that is not accepted. See
     * {@link #allowsNull()}.
     */
    private void checkSettings(Path initial) throws FileAlreadyExistsException, FileNotFoundException, IOException {
        if (!allowsNull()) {
            Objects.requireNonNull(initial, "The path is null, and this property does not accept it");
        }
        else if (Objects.isNull(initial)) {
            return;
        }
        if (!checksDisk()) {
            return;
        }
        boolean exists = Files.exists(initial);
        boolean isDir = Files.isDirectory(initial);
        boolean isregular = Files.isRegularFile(initial);
        if (Objects.equals(EnforcePolicy.Existence, checkPathType) && !exists) {
            throw new FileNotFoundException("The path does not exist, but it must exist");
        } else if (Objects.equals(EnforcePolicy.NonExistence, checkPathType) && exists) {
            throw new FileAlreadyExistsException("The path exists, but it must not exist");
        }
        if (exists && Objects.equals(Restriction, Restrict.to_Folders) && !isDir) {
            throw new IOException("The path is not a folder, but it must be one");
        } else if (exists && Objects.equals(Restriction, Restrict.to_Files) && !isregular) {
            throw new IOException("The path is not a file, but it must be one");
        }
    }

    /**
     * Checks if a path follows the rules, without an exception.
     *
     * @param newValue the path to check.
     * @return true if it follows the rules.
     */
    private boolean followsRules(Path newValue) {
        try {
            checkSettings(newValue);
            return true;
        } catch (IOException ex) {
            return false;
        }
    }

    /**
     * Converts a text to a path. A blank text means that there is no path, but
     * {@code Path.of("")} would be the current folder.
     *
     * @param text the text to convert.
     * @return the path, or null if the text is null or blank.
     * @throws InvalidPathException if the text is not a valid path.
     */
    private static Path toPath(String text) {
        return Objects.isNull(text) || text.isBlank() ? null : Path.of(text);
    }

    //<editor-fold defaultstate="collapsed" desc="Setters">
    /**
     * {@inheritDoc}
     * <p>
     * A path that does not follow the rules is ignored, and nobody knows it.
     * Use {@link #setValueEx(java.nio.file.Path)} to know the reason, or {@link
     * #tryUpdateProperty(java.nio.file.Path)} to know if it was accepted.
     *
     * @throws NullPointerException if it is null and that is not accepted. See
     * {@link #allowsNull()}.
     */
    @Override
    public synchronized void setValue(Path newValue) {
        if (allowsNull() && Objects.isNull(newValue)) {
            super.setValue(newValue);
            return;
        }
        Objects.requireNonNull(newValue, "The path is null, and this property does not accept it");
        if (followsRules(newValue)) {
            super.setValue(newValue);
        }
    }

    /**
     * Changes the path, or throws an exception if it does not follow the rules.
     *
     * @param newValue the new path.
     * @throws FileNotFoundException if the path must exist, but it does not.
     * @throws FileAlreadyExistsException if the path must not exist, but it
     * does.
     * @throws IOException if it exists, but it is not of the correct type (file
     * or folder).
     * @throws NullPointerException if it is null and that is not accepted. See
     * {@link #allowsNull()}.
     */
    public synchronized void setValueEx(Path newValue) throws FileNotFoundException, FileAlreadyExistsException, IOException {
        if (allowsNull() && Objects.isNull(newValue)) {
            super.setValue(newValue);
            return;
        }
        Objects.requireNonNull(newValue, "The path is null, and this property does not accept it");
        checkSettings(newValue);
        super.setValue(newValue);
    }

    /**
     * Changes the path, or throws an exception if it does not follow the rules.
     *
     * @param newValue the new path. A blank text is the same as null.
     * @throws FileNotFoundException if the path must exist, but it does not.
     * @throws FileAlreadyExistsException if the path must not exist, but it
     * does.
     * @throws IOException if it exists, but it is not of the correct type (file
     * or folder).
     * @throws NullPointerException if it is null and that is not accepted. See
     * {@link #allowsNull()}.
     * @throws InvalidPathException if the text is not a valid path.
     */
    public synchronized void setValueEx(String newValue) throws FileNotFoundException, FileAlreadyExistsException, IOException {
        setValueEx(toPath(newValue));
    }

    /**
     * Changes the path, if it follows the rules.
     *
     * @param newValue the new path. A blank text is the same as null.
     * @return false if it does not follow the rules, or if the text is not a
     * valid path.
     * @throws FileNotFoundException never. It is here only for the programs
     * that already catch it.
     * @throws FileAlreadyExistsException never.
     * @throws IOException never.
     */
    public synchronized boolean tryUpdateProperty(String newValue) throws FileNotFoundException, FileAlreadyExistsException, IOException {
        try {
            return tryUpdateProperty(toPath(newValue));
        } catch (InvalidPathException ex) {
            return false;
        }
    }

    /**
     * {@inheritDoc}
     *
     * @return false if it does not follow the rules, or if it is null and that
     * is not accepted.
     */
    @Override
    public synchronized boolean tryUpdateProperty(Path newValue) {
        if (allowsNull() && Objects.isNull(newValue)) {
            return super.tryUpdateProperty(newValue);
        }
        if (Objects.isNull(newValue)) {
            return false;
        }

        if (!followsRules(newValue)) {
            return false;
        }
        return super.tryUpdateProperty(newValue);
    }

    /**
     * Changes the path. If it does not follow the rules, it is ignored.
     *
     * @param newValue the new path. A blank text is the same as null.
     * @throws NullPointerException if it is null and that is not accepted. See
     * {@link #allowsNull()}.
     * @throws InvalidPathException if the text is not a valid path.
     */
    public synchronized void setValue(String newValue) {
        setValue(toPath(newValue));
    }
    //</editor-fold>

}
