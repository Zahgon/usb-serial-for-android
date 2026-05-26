package com.hoho.android.usbserial.driver;

import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.util.Log;
import java.io.IOException;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

public class ChromeCcdSerialDriver implements UsbSerialDriver {

    private final String TAG = ChromeCcdSerialDriver.class.getSimpleName();

    private final UsbDevice mDevice;

    private final List<UsbSerialPort> mPorts;

    @Override
    public UsbDevice getDevice() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public List<UsbSerialPort> getPorts() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public ChromeCcdSerialDriver(UsbDevice mDevice) {
        this.mDevice = mDevice;
        mPorts = new ArrayList<UsbSerialPort>();
        for (int i = 0; i < 3; i++) mPorts.add(new ChromeCcdSerialPort(mDevice, i));
    }

    public class ChromeCcdSerialPort extends CommonUsbSerialPort {

        private UsbInterface mDataInterface;

        public ChromeCcdSerialPort(UsbDevice device, int portNumber) {
            super(device, portNumber);
        }

        @Override
        protected void openInt() throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        protected void closeInt() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public UsbSerialDriver getDriver() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setParameters(int baudRate, int dataBits, int stopBits, int parity) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    public static Map<Integer, int[]> getSupportedDevices() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
