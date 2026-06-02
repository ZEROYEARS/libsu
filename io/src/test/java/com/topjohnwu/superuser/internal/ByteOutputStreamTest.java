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

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.IOException;

public class ByteOutputStreamTest {

    @Test
    public void getBuf_returnsInternalBuffer() {
        ByteOutputStream bos = new ByteOutputStream();
        byte[] buf = bos.getBuf();
        assertNotNull(buf);
        assertTrue(buf.length > 0);
    }

    @Test
    public void getBuf_afterWrite_containsWrittenData() throws IOException {
        ByteOutputStream bos = new ByteOutputStream();
        bos.write(new byte[]{1, 2, 3});
        byte[] buf = bos.getBuf();
        assertEquals(1, buf[0]);
        assertEquals(2, buf[1]);
        assertEquals(3, buf[2]);
    }

    @Test
    public void writeTo_dataOutput_writesCorrectData() throws IOException {
        ByteOutputStream bos = new ByteOutputStream();
        byte[] data = "hello".getBytes();
        bos.write(data);

        ByteArrayOutputStream target = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(target);
        bos.writeTo((DataOutput) dos);
        dos.flush();

        assertArrayEquals(data, target.toByteArray());
    }

    @Test
    public void writeTo_emptyStream_writesNothing() throws IOException {
        ByteOutputStream bos = new ByteOutputStream();
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(target);
        bos.writeTo((DataOutput) dos);
        dos.flush();
        assertEquals(0, target.size());
    }

    @Test
    public void extendsBAOS_standardMethodsWork() throws IOException {
        ByteOutputStream bos = new ByteOutputStream();
        bos.write(65); // 'A'
        bos.write(new byte[]{66, 67}); // 'B', 'C'
        assertEquals("ABC", bos.toString());
        assertEquals(3, bos.size());

        bos.reset();
        assertEquals(0, bos.size());
    }

    @Test
    public void writeTo_largeData_writesAll() throws IOException {
        ByteOutputStream bos = new ByteOutputStream();
        byte[] data = new byte[8192];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) (i & 0xFF);
        }
        bos.write(data);

        ByteArrayOutputStream target = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(target);
        bos.writeTo((DataOutput) dos);
        dos.flush();

        assertArrayEquals(data, target.toByteArray());
    }
}
