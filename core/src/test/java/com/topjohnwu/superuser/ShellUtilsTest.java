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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.text.TextUtils;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class ShellUtilsTest {

    // --- isValidOutput tests ---

    @Test
    public void isValidOutput_nullList_returnsFalse() {
        assertFalse(ShellUtils.isValidOutput(null));
    }

    @Test
    public void isValidOutput_emptyList_returnsFalse() {
        assertFalse(ShellUtils.isValidOutput(Collections.emptyList()));
    }

    @Test
    public void isValidOutput_allEmptyStrings_returnsFalse() {
        List<String> list = Arrays.asList("", "", "");
        assertFalse(ShellUtils.isValidOutput(list));
    }

    @Test
    public void isValidOutput_hasNonEmptyString_returnsTrue() {
        List<String> list = Arrays.asList("", "hello", "");
        assertTrue(ShellUtils.isValidOutput(list));
    }

    @Test
    public void isValidOutput_singleNonEmptyElement_returnsTrue() {
        assertTrue(ShellUtils.isValidOutput(Collections.singletonList("output")));
    }

    @Test
    public void isValidOutput_singleEmptyElement_returnsFalse() {
        assertFalse(ShellUtils.isValidOutput(Collections.singletonList("")));
    }

    // --- escapedString tests ---

    @Test
    public void escapedString_simpleString_wrapsInSingleQuotes() {
        assertEquals("'hello'", ShellUtils.escapedString("hello"));
    }

    @Test
    public void escapedString_emptyString_returnsEmptyQuotes() {
        assertEquals("''", ShellUtils.escapedString(""));
    }

    @Test
    public void escapedString_containsSingleQuote_escapesCorrectly() {
        assertEquals("'it'\\''s'", ShellUtils.escapedString("it's"));
    }

    @Test
    public void escapedString_multipleSingleQuotes_escapesAll() {
        assertEquals("''\\''a'\\''b'\\'''", ShellUtils.escapedString("'a'b'"));
    }

    @Test
    public void escapedString_containsSpaces_wrapsInQuotes() {
        assertEquals("'hello world'", ShellUtils.escapedString("hello world"));
    }

    @Test
    public void escapedString_containsSpecialChars_noExtraEscaping() {
        assertEquals("'$HOME'", ShellUtils.escapedString("$HOME"));
    }

    @Test
    public void escapedString_containsDoubleQuotes_noExtraEscaping() {
        assertEquals("'say \"hi\"'", ShellUtils.escapedString("say \"hi\""));
    }

    @Test
    public void escapedString_containsBackslash_noExtraEscaping() {
        assertEquals("'back\\slash'", ShellUtils.escapedString("back\\slash"));
    }

    @Test
    public void escapedString_onlySingleQuote_escapesCorrectly() {
        assertEquals("''\\'''", ShellUtils.escapedString("'"));
    }

    // --- gcd tests ---

    @Test
    public void gcd_basicCase() {
        assertEquals(6, ShellUtils.gcd(12, 18));
    }

    @Test
    public void gcd_coprime() {
        assertEquals(1, ShellUtils.gcd(7, 13));
    }

    @Test
    public void gcd_sameNumbers() {
        assertEquals(5, ShellUtils.gcd(5, 5));
    }

    @Test
    public void gcd_oneIsZero_returnsOther() {
        assertEquals(7, ShellUtils.gcd(0, 7));
        assertEquals(7, ShellUtils.gcd(7, 0));
    }

    @Test
    public void gcd_bothZero_returnsZero() {
        assertEquals(0, ShellUtils.gcd(0, 0));
    }

    @Test
    public void gcd_oneIsMultipleOfOther() {
        assertEquals(3, ShellUtils.gcd(3, 9));
        assertEquals(3, ShellUtils.gcd(9, 3));
    }

    @Test
    public void gcd_largeNumbers() {
        assertEquals(1000000, ShellUtils.gcd(1000000000L, 999000000L));
    }

    @Test
    public void gcd_powerOfTwo() {
        assertEquals(16, ShellUtils.gcd(64, 48));
    }

    // --- cleanInputStream tests ---

    @Test
    public void cleanInputStream_discardsAvailableData() throws IOException {
        byte[] data = "hello world".getBytes();
        InputStream in = new ByteArrayInputStream(data);
        assertEquals(11, in.available());
        ShellUtils.cleanInputStream(in);
        assertEquals(0, in.available());
    }

    @Test
    public void cleanInputStream_emptyStream_noError() {
        InputStream in = new ByteArrayInputStream(new byte[0]);
        ShellUtils.cleanInputStream(in);
    }

    @Test
    public void cleanInputStream_ioExceptionSuppressed() {
        InputStream failingStream = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("test error");
            }

            @Override
            public int available() throws IOException {
                throw new IOException("test error");
            }
        };
        // Should not throw
        ShellUtils.cleanInputStream(failingStream);
    }
}
