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

import com.topjohnwu.superuser.Shell;

import org.junit.Test;

public class ResultHolderTest {

    @Test
    public void getResult_noCallback_returnsDefaultResult() {
        ResultHolder holder = new ResultHolder();
        Shell.Result result = holder.getResult();
        assertNotNull(result);
        assertEquals(Shell.Result.JOB_NOT_EXECUTED, result.getCode());
        assertFalse(result.isSuccess());
    }

    @Test
    public void getResult_afterCallback_returnsProvidedResult() {
        ResultHolder holder = new ResultHolder();
        ResultImpl providedResult = new ResultImpl();
        providedResult.code = 0;
        holder.onResult(providedResult);
        Shell.Result result = holder.getResult();
        assertEquals(0, result.getCode());
        assertTrue(result.isSuccess());
    }

    @Test
    public void onResult_overwritesPrevious() {
        ResultHolder holder = new ResultHolder();

        ResultImpl first = new ResultImpl();
        first.code = 1;
        holder.onResult(first);

        ResultImpl second = new ResultImpl();
        second.code = 0;
        holder.onResult(second);

        assertEquals(0, holder.getResult().getCode());
    }

    private static void assertTrue(boolean condition) {
        org.junit.Assert.assertTrue(condition);
    }
}
