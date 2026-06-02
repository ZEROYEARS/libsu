/*
 * Copyright 2024 John "topjohnwu" Wu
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

package com.topjohnwu.superuser;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class NoShellExceptionTest {

    @Test
    public void constructor_messageOnly() {
        NoShellException ex = new NoShellException("test error");
        assertEquals("test error", ex.getMessage());
        assertNull(ex.getCause());
    }

    @Test
    public void constructor_messageAndCause() {
        IOException cause = new IOException("root cause");
        NoShellException ex = new NoShellException("test error", cause);
        assertEquals("test error", ex.getMessage());
        assertSame(cause, ex.getCause());
    }

    @Test
    public void isRuntimeException() {
        NoShellException ex = new NoShellException("test");
        assertTrue(ex instanceof RuntimeException);
    }

    @Test(expected = NoShellException.class)
    public void canBeThrown() {
        throw new NoShellException("thrown");
    }

    @Test
    public void canBeCaughtAsRuntimeException() {
        try {
            throw new NoShellException("catch me");
        } catch (RuntimeException e) {
            assertEquals("catch me", e.getMessage());
        }
    }

    // Inner class to avoid import issues with java.io.IOException
    private static class IOException extends Exception {
        IOException(String msg) { super(msg); }
    }
}
