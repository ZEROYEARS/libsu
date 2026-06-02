/*
 * Copyright 2023 John "topjohnwu" Wu
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.topjohnwu.superuser.internal;

import android.os.ParcelFileDescriptor;
import android.os.RemoteException;
import android.system.OsConstants;

import androidx.annotation.NonNull;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

class RemoteFile extends FileImpl<RemoteFile> {

    @FunctionalInterface
    private interface RemoteBooleanSupplier {
        boolean get() throws RemoteException;
    }

    @FunctionalInterface
    private interface RemoteLongSupplier {
        long get() throws RemoteException;
    }

    private boolean remoteBooleanCall(RemoteBooleanSupplier supplier) {
        try {
            return supplier.get();
        } catch (RemoteException e) {
            return false;
        }
    }

    private long remoteLongCall(RemoteLongSupplier supplier, long defaultValue) {
        try {
            return supplier.get();
        } catch (RemoteException e) {
            return defaultValue;
        }
    }

    private final IFileSystemService fs;

    RemoteFile(IFileSystemService f, String path) {
        super(path);
        fs = f;
    }

    RemoteFile(IFileSystemService f, String parent, String child) {
        super(parent, child);
        fs = f;
    }

    @Override
    protected RemoteFile create(String path) {
        return new RemoteFile(fs, path);
    }

    @NonNull
    @Override
    public RemoteFile getChildFile(String name) {
        return new RemoteFile(fs, getPath(), name);
    }

    @Override
    protected RemoteFile[] createArray(int n) {
        return new RemoteFile[n];
    }

    @Override
    @NonNull
    public String getCanonicalPath() throws IOException {
        try {
            return fs.getCanonicalPath(getPath()).tryAndGet();
        } catch (RemoteException e) {
            throw new IOException(e);
        }
    }

    private boolean checkAccess(int access) {
        try {
            return fs.checkAccess(getPath(), access);
        } catch (RemoteException e) {
            return false;
        }
    }

    @Override
    public boolean canRead() {
        return checkAccess(OsConstants.R_OK);
    }

    @Override
    public boolean canWrite() {
        return checkAccess(OsConstants.W_OK);
    }

    @Override
    public boolean canExecute() {
        return checkAccess(OsConstants.X_OK);
    }

    @Override
    public boolean exists() {
        return checkAccess(OsConstants.F_OK);
    }

    @Override
    public boolean isDirectory() {
        return remoteBooleanCall(() -> fs.isDirectory(getPath()));
    }

    @Override
    public boolean isFile() {
        return remoteBooleanCall(() -> fs.isFile(getPath()));
    }

    @FunctionalInterface
    private interface ModePredicate {
        boolean test(int mode);
    }

    private boolean checkMode(ModePredicate predicate) {
        try {
            return predicate.test(fs.getMode(getPath()));
        } catch (RemoteException e) {
            return false;
        }
    }

    @Override
    public boolean isBlock() {
        return checkMode(OsConstants::S_ISBLK);
    }

    @Override
    public boolean isCharacter() {
        return checkMode(OsConstants::S_ISCHR);
    }

    @Override
    public boolean isSymlink() {
        return checkMode(OsConstants::S_ISLNK);
    }

    @Override
    public boolean isNamedPipe() {
        return checkMode(OsConstants::S_ISFIFO);
    }

    @Override
    public boolean isSocket() {
        return checkMode(OsConstants::S_ISSOCK);
    }

    @Override
    public boolean isHidden() {
        return remoteBooleanCall(() -> fs.isHidden(getPath()));
    }

    @Override
    public long lastModified() {
        return remoteLongCall(() -> fs.lastModified(getPath()), Long.MIN_VALUE);
    }

    @Override
    public long length() {
        return remoteLongCall(() -> fs.length(getPath()), 0L);
    }

    @Override
    public boolean createNewFile() throws IOException {
        try {
            return fs.createNewFile(getPath()).tryAndGet();
        } catch (RemoteException e) {
            throw new IOException(e);
        }
    }

    @Override
    public boolean createNewLink(String existing) throws IOException {
        try {
            return fs.createLink(getPath(), existing, false).tryAndGet();
        } catch (RemoteException e) {
            throw new IOException(e);
        }
    }

    @Override
    public boolean createNewSymlink(String target) throws IOException {
        try {
            return fs.createLink(getPath(), target, true).tryAndGet();
        } catch (RemoteException e) {
            throw new IOException(e);
        }
    }

    @Override
    public boolean delete() {
        return remoteBooleanCall(() -> fs.delete(getPath()));
    }

    @Override
    public void deleteOnExit() {
        throw new UnsupportedOperationException("deleteOnExit() is not supported in RemoteFile");
    }

    @Override
    public String[] list() {
        try {
            return fs.list(getPath());
        } catch (RemoteException e) {
            return null;
        }
    }

    @Override
    public boolean mkdir() {
        return remoteBooleanCall(() -> fs.mkdir(getPath()));
    }

    @Override
    public boolean mkdirs() {
        return remoteBooleanCall(() -> fs.mkdirs(getPath()));
    }

    @Override
    public boolean renameTo(@NonNull File dest) {
        return remoteBooleanCall(() -> fs.renameTo(getPath(), dest.getAbsolutePath()));
    }

    @Override
    public boolean setLastModified(long time) {
        return remoteBooleanCall(() -> fs.setLastModified(getPath(), time));
    }

    @Override
    public boolean setReadOnly() {
        return remoteBooleanCall(() -> fs.setReadOnly(getPath()));
    }

    @Override
    public boolean setWritable(boolean writable, boolean ownerOnly) {
        return remoteBooleanCall(() -> fs.setWritable(getPath(), writable, ownerOnly));
    }

    @Override
    public boolean setReadable(boolean readable, boolean ownerOnly) {
        return remoteBooleanCall(() -> fs.setReadable(getPath(), readable, ownerOnly));
    }

    @Override
    public boolean setExecutable(boolean executable, boolean ownerOnly) {
        return remoteBooleanCall(() -> fs.setExecutable(getPath(), executable, ownerOnly));
    }

    @Override
    public long getTotalSpace() {
        return remoteLongCall(() -> fs.getTotalSpace(getPath()), 0L);
    }

    @Override
    public long getFreeSpace() {
        return remoteLongCall(() -> fs.getFreeSpace(getPath()), 0L);
    }

    @Override
    public long getUsableSpace() {
        return remoteLongCall(() -> fs.getUsableSpace(getPath()), 0L);
    }

    @NonNull
    @Override
    public InputStream newInputStream() throws IOException {
        ParcelFileDescriptor[] pipe = ParcelFileDescriptor.createPipe();
        try {
            fs.openReadStream(getPath(), pipe[1]).checkException();
        } catch (RemoteException e) {
            pipe[0].close();
            throw new IOException(e);
        } finally {
            pipe[1].close();
        }
        return new ParcelFileDescriptor.AutoCloseInputStream(pipe[0]);
    }

    @NonNull
    @Override
    public OutputStream newOutputStream(boolean append) throws IOException {
        ParcelFileDescriptor[] pipe = ParcelFileDescriptor.createPipe();
        try {
            fs.openWriteStream(getPath(), pipe[0], append).checkException();
        } catch (RemoteException e) {
            pipe[1].close();
            throw new IOException(e);
        } finally {
            pipe[0].close();
        }
        return new ParcelFileDescriptor.AutoCloseOutputStream(pipe[1]);
    }
}
