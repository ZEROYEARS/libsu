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

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;

public class CallbackListTest {

    private static final Executor DIRECT_EXECUTOR = Runnable::run;

    private static CallbackList<String> createList(Executor executor, List<String> base,
            List<String> callbackCapture) {
        return new CallbackList<String>(executor, base) {
            @Override
            public void onAddElement(String s) {
                callbackCapture.add(s);
            }
        };
    }

    @Test
    public void size_noBase_returnsZero() {
        List<String> captured = new ArrayList<>();
        CallbackList<String> list = createList(DIRECT_EXECUTOR, null, captured);
        assertEquals(0, list.size());
    }

    @Test
    public void size_withBase_returnsBaseSize() {
        List<String> base = new ArrayList<>();
        base.add("a");
        base.add("b");
        List<String> captured = new ArrayList<>();
        CallbackList<String> list = createList(DIRECT_EXECUTOR, base, captured);
        assertEquals(2, list.size());
    }

    @Test
    public void get_noBase_returnsNull() {
        List<String> captured = new ArrayList<>();
        CallbackList<String> list = createList(DIRECT_EXECUTOR, null, captured);
        assertNull(list.get(0));
    }

    @Test
    public void get_withBase_returnsElement() {
        List<String> base = new ArrayList<>();
        base.add("hello");
        List<String> captured = new ArrayList<>();
        CallbackList<String> list = createList(DIRECT_EXECUTOR, base, captured);
        assertEquals("hello", list.get(0));
    }

    @Test
    public void add_triggersCallback() {
        List<String> captured = new ArrayList<>();
        CallbackList<String> list = createList(DIRECT_EXECUTOR, null, captured);
        list.add("test");
        assertEquals(1, captured.size());
        assertEquals("test", captured.get(0));
    }

    @Test
    public void add_withBase_addsToBaseAndTriggersCallback() {
        List<String> base = new ArrayList<>();
        List<String> captured = new ArrayList<>();
        CallbackList<String> list = createList(DIRECT_EXECUTOR, base, captured);
        list.add("item");
        assertEquals(1, base.size());
        assertEquals("item", base.get(0));
        assertEquals(1, captured.size());
        assertEquals("item", captured.get(0));
    }

    @Test
    public void addAtIndex_withBase_insertsCorrectly() {
        List<String> base = new ArrayList<>();
        base.add("a");
        base.add("c");
        List<String> captured = new ArrayList<>();
        CallbackList<String> list = createList(DIRECT_EXECUTOR, base, captured);
        list.add(1, "b");
        assertEquals(3, base.size());
        assertEquals("b", base.get(1));
        assertEquals("b", captured.get(0));
    }

    @Test
    public void set_noBase_returnsNull() {
        List<String> captured = new ArrayList<>();
        CallbackList<String> list = createList(DIRECT_EXECUTOR, null, captured);
        assertNull(list.set(0, "new"));
    }

    @Test
    public void set_withBase_replacesElement() {
        List<String> base = new ArrayList<>();
        base.add("old");
        List<String> captured = new ArrayList<>();
        CallbackList<String> list = createList(DIRECT_EXECUTOR, base, captured);
        String old = list.set(0, "new");
        assertEquals("old", old);
        assertEquals("new", base.get(0));
    }

    @Test
    public void remove_noBase_returnsNull() {
        List<String> captured = new ArrayList<>();
        CallbackList<String> list = createList(DIRECT_EXECUTOR, null, captured);
        assertNull(list.remove(0));
    }

    @Test
    public void remove_withBase_removesElement() {
        List<String> base = new ArrayList<>();
        base.add("a");
        base.add("b");
        List<String> captured = new ArrayList<>();
        CallbackList<String> list = createList(DIRECT_EXECUTOR, base, captured);
        String removed = list.remove(0);
        assertEquals("a", removed);
        assertEquals(1, base.size());
    }

    @Test
    public void multipleAdds_triggerMultipleCallbacks() {
        List<String> captured = new ArrayList<>();
        CallbackList<String> list = createList(DIRECT_EXECUTOR, new ArrayList<>(), captured);
        list.add("first");
        list.add("second");
        list.add("third");
        assertEquals(3, captured.size());
        assertEquals("first", captured.get(0));
        assertEquals("second", captured.get(1));
        assertEquals("third", captured.get(2));
    }
}
