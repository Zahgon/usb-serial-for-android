package com.hoho.android.usbserial.util;

import android.hardware.usb.UsbDeviceConnection;
import java.util.ArrayList;

public class UsbUtils {

    // copied from java.util.function.Supplier which is not available < API 24
    public interface Supplier<T> {

        T get();
    }

    private UsbUtils() {
    }

    public static ArrayList<byte[]> getDescriptors(UsbDeviceConnection connection) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
