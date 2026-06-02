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

import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class ResultFutureTest {

    @Test
    public void isDone_beforeResult_returnsFalse() {
        ResultFuture future = new ResultFuture();
        assertFalse(future.isDone());
    }

    @Test
    public void isDone_afterResult_returnsTrue() {
        ResultFuture future = new ResultFuture();
        future.onResult(new ResultImpl());
        assertTrue(future.isDone());
    }

    @Test
    public void isCancelled_alwaysReturnsFalse() {
        ResultFuture future = new ResultFuture();
        assertFalse(future.isCancelled());
    }

    @Test
    public void cancel_beforeResult_returnsTrue() {
        ResultFuture future = new ResultFuture();
        assertTrue(future.cancel(true));
    }

    @Test
    public void cancel_afterResult_returnsFalse() {
        ResultFuture future = new ResultFuture();
        future.onResult(new ResultImpl());
        assertFalse(future.cancel(true));
    }

    @Test
    public void get_afterResult_returnsImmediately() throws Exception {
        ResultFuture future = new ResultFuture();
        ResultImpl result = new ResultImpl();
        result.code = 42;
        future.onResult(result);
        Shell.Result got = future.get();
        assertNotNull(got);
        assertEquals(42, got.getCode());
    }

    @Test
    public void getWithTimeout_afterResult_returnsImmediately() throws Exception {
        ResultFuture future = new ResultFuture();
        ResultImpl result = new ResultImpl();
        result.code = 0;
        future.onResult(result);
        Shell.Result got = future.get(1, TimeUnit.SECONDS);
        assertNotNull(got);
        assertTrue(got.isSuccess());
    }

    @Test(expected = TimeoutException.class)
    public void getWithTimeout_noResult_throwsTimeout() throws Exception {
        ResultFuture future = new ResultFuture();
        future.get(50, TimeUnit.MILLISECONDS);
    }

    @Test
    public void get_blocksUntilResult() throws Exception {
        ResultFuture future = new ResultFuture();
        ResultImpl result = new ResultImpl();
        result.code = 5;

        Thread producer = new Thread(() -> {
            try {
                Thread.sleep(100);
            } catch (InterruptedException ignored) {}
            future.onResult(result);
        });
        producer.start();

        Shell.Result got = future.get(2, TimeUnit.SECONDS);
        assertEquals(5, got.getCode());
        producer.join();
    }
}
