/*
 * Copyright (C) 2006 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.hoho.android.usbserial.util;

import java.security.InvalidParameterException;

/**
 * Clone of Android's /core/java/com/android/internal/util/HexDump class, for use in debugging.
 * Changes: space separated hex strings
 */
public class HexDump {

    private final static char[] HEX_DIGITS = { '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F' };

    private HexDump() {
    }

    public static String dumpHexString(byte[] array) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String dumpHexString(byte[] array, int offset, int length) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String toHexString(byte b) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String toHexString(byte[] array) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String toHexString(byte[] array, int offset, int length) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String toHexString(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static String toHexString(short i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static byte[] toByteArray(byte b) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static byte[] toByteArray(int i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public static byte[] toByteArray(short i) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private static int toByte(char c) {
        if (c >= '0' && c <= '9')
            return (c - '0');
        if (c >= 'A' && c <= 'F')
            return (c - 'A' + 10);
        if (c >= 'a' && c <= 'f')
            return (c - 'a' + 10);
        throw new InvalidParameterException("Invalid hex char '" + c + "'");
    }

    /**
     * accepts any separator, e.g. space or newline
     */
    public static byte[] hexStringToByteArray(String hexString) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
