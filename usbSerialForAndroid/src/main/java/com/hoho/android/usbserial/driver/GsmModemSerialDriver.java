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

public class GsmModemSerialDriver implements UsbSerialDriver {

    private final String TAG = GsmModemSerialDriver.class.getSimpleName();

    private final UsbDevice mDevice;

    private final UsbSerialPort mPort;

    @Override
    public UsbDevice getDevice() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public List<UsbSerialPort> getPorts() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public GsmModemSerialDriver(UsbDevice mDevice) {
        this.mDevice = mDevice;
        mPort = new GsmModemSerialPort(mDevice, 0);
    }

    public class GsmModemSerialPort extends CommonUsbSerialPort {

        private UsbInterface mDataInterface;

        public GsmModemSerialPort(UsbDevice device, int portNumber) {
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

        private int initGsmModem() throws IOException {
            int len = mConnection.controlTransfer(0x21, 0x22, 0x01, 0, null, 0, 5000);
            if (len < 0) {
                throw new IOException("init failed");
            }
            return len;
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
