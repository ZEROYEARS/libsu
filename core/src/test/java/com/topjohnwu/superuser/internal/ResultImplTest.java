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

package com.topjohnwu.superuser.internal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.topjohnwu.superuser.Shell;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class ResultImplTest {

    @Test
    public void defaultCode_isJobNotExecuted() {
        ResultImpl result = new ResultImpl();
        assertEquals(Shell.Result.JOB_NOT_EXECUTED, result.getCode());
    }

    @Test
    public void getOut_nullOut_returnsEmptyList() {
        ResultImpl result = new ResultImpl();
        result.out = null;
        assertNotNull(result.getOut());
        assertTrue(result.getOut().isEmpty());
    }

    @Test
    public void getOut_withData_returnsList() {
        ResultImpl result = new ResultImpl();
        result.out = Arrays.asList("line1", "line2");
        assertEquals(2, result.getOut().size());
        assertEquals("line1", result.getOut().get(0));
        assertEquals("line2", result.getOut().get(1));
    }

    @Test
    public void getErr_nullErr_returnsEmptyList() {
        ResultImpl result = new ResultImpl();
        result.err = null;
        assertNotNull(result.getErr());
        assertTrue(result.getErr().isEmpty());
    }

    @Test
    public void getErr_withData_returnsList() {
        ResultImpl result = new ResultImpl();
        result.err = Collections.singletonList("error msg");
        assertEquals(1, result.getErr().size());
        assertEquals("error msg", result.getErr().get(0));
    }

    @Test
    public void isSuccess_codeZero_returnsTrue() {
        ResultImpl result = new ResultImpl();
        result.code = 0;
        assertTrue(result.isSuccess());
    }

    @Test
    public void isSuccess_codeNonZero_returnsFalse() {
        ResultImpl result = new ResultImpl();
        result.code = 1;
        assertFalse(result.isSuccess());
    }

    @Test
    public void isSuccess_defaultCode_returnsFalse() {
        ResultImpl result = new ResultImpl();
        assertFalse(result.isSuccess());
    }

    @Test
    public void getCode_customValue() {
        ResultImpl result = new ResultImpl();
        result.code = 127;
        assertEquals(127, result.getCode());
    }
}
