/* Copyright 2011-2013 Google Inc.
 * Copyright 2013 mike wakerly <opensource@hoho.com>
 *
 * Project home page: https://github.com/mik3y/usb-serial-for-android
 */
package com.hoho.android.usbserial.driver;

import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Cp21xxSerialDriver implements UsbSerialDriver {

    private static final String TAG = Cp21xxSerialDriver.class.getSimpleName();

    private final UsbDevice mDevice;

    private final List<UsbSerialPort> mPorts;

    public Cp21xxSerialDriver(UsbDevice device) {
        mDevice = device;
        mPorts = new ArrayList<>();
        for (int port = 0; port < device.getInterfaceCount(); port++) {
            mPorts.add(new Cp21xxSerialPort(mDevice, port));
        }
    }

    @Override
    public UsbDevice getDevice() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public List<UsbSerialPort> getPorts() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public class Cp21xxSerialPort extends CommonUsbSerialPort {

        private static final int USB_WRITE_TIMEOUT_MILLIS = 5000;

        /*
         * Configuration Request Types
         */
        private static final int REQTYPE_HOST_TO_DEVICE = 0x41;

        private static final int REQTYPE_DEVICE_TO_HOST = 0xc1;

        /*
         * Configuration Request Codes
         */
        private static final int SILABSER_IFC_ENABLE_REQUEST_CODE = 0x00;

        private static final int SILABSER_SET_LINE_CTL_REQUEST_CODE = 0x03;

        private static final int SILABSER_SET_BREAK_REQUEST_CODE = 0x05;

        private static final int SILABSER_SET_MHS_REQUEST_CODE = 0x07;

        private static final int SILABSER_GET_MDMSTS_REQUEST_CODE = 0x08;

        private static final int SILABSER_SET_XON_REQUEST_CODE = 0x09;

        private static final int SILABSER_SET_XOFF_REQUEST_CODE = 0x0A;

        private static final int SILABSER_GET_COMM_STATUS_REQUEST_CODE = 0x10;

        private static final int SILABSER_FLUSH_REQUEST_CODE = 0x12;

        private static final int SILABSER_SET_FLOW_REQUEST_CODE = 0x13;

        private static final int SILABSER_SET_CHARS_REQUEST_CODE = 0x19;

        private static final int SILABSER_SET_BAUDRATE_REQUEST_CODE = 0x1E;

        private static final int FLUSH_READ_CODE = 0x0a;

        private static final int FLUSH_WRITE_CODE = 0x05;

        /*
         * SILABSER_IFC_ENABLE_REQUEST_CODE
         */
        private static final int UART_ENABLE = 0x0001;

        private static final int UART_DISABLE = 0x0000;

        /*
         * SILABSER_SET_MHS_REQUEST_CODE
         */
        private static final int DTR_ENABLE = 0x101;

        private static final int DTR_DISABLE = 0x100;

        private static final int RTS_ENABLE = 0x202;

        private static final int RTS_DISABLE = 0x200;

        /*
        * SILABSER_GET_MDMSTS_REQUEST_CODE
         */
        private static final int STATUS_DTR = 0x01;

        private static final int STATUS_RTS = 0x02;

        private static final int STATUS_CTS = 0x10;

        private static final int STATUS_DSR = 0x20;

        private static final int STATUS_RI = 0x40;

        private static final int STATUS_CD = 0x80;

        private boolean dtr = false;

        private boolean rts = false;

        // second port of Cp2105 has limited baudRate, dataBits, stopBits, parity
        // unsupported baudrate returns error at controlTransfer(), other parameters are silently ignored
        private boolean mIsRestrictedPort;

        public Cp21xxSerialPort(UsbDevice device, int portNumber) {
            super(device, portNumber);
        }

        @Override
        public UsbSerialDriver getDriver() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private void setConfigSingle(int request, int value) throws IOException {
            int result = mConnection.controlTransfer(REQTYPE_HOST_TO_DEVICE, request, value, mPortNumber, null, 0, USB_WRITE_TIMEOUT_MILLIS);
            if (result != 0) {
                throw new IOException("Control transfer failed: " + request + " / " + value + " -> " + result);
            }
        }

        private byte getStatus() throws IOException {
            byte[] buffer = new byte[1];
            int result = mConnection.controlTransfer(REQTYPE_DEVICE_TO_HOST, SILABSER_GET_MDMSTS_REQUEST_CODE, 0, mPortNumber, buffer, buffer.length, USB_WRITE_TIMEOUT_MILLIS);
            if (result != buffer.length) {
                throw new IOException("Control transfer failed: " + SILABSER_GET_MDMSTS_REQUEST_CODE + " / " + 0 + " -> " + result);
            }
            return buffer[0];
        }

        @Override
        protected void openInt() throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        protected void closeInt() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private void setBaudRate(int baudRate) throws IOException {
            byte[] data = new byte[] { (byte) (baudRate & 0xff), (byte) ((baudRate >> 8) & 0xff), (byte) ((baudRate >> 16) & 0xff), (byte) ((baudRate >> 24) & 0xff) };
            int ret = mConnection.controlTransfer(REQTYPE_HOST_TO_DEVICE, SILABSER_SET_BAUDRATE_REQUEST_CODE, 0, mPortNumber, data, 4, USB_WRITE_TIMEOUT_MILLIS);
            if (ret < 0) {
                throw new IOException("Error setting baud rate");
            }
        }

        @Override
        public void setParameters(int baudRate, int dataBits, int stopBits, @Parity int parity) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean getCD() throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean getCTS() throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean getDSR() throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean getDTR() throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setDTR(boolean value) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean getRI() throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean getRTS() throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setRTS(boolean value) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public EnumSet<ControlLine> getControlLines() throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public EnumSet<ControlLine> getSupportedControlLines() throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public boolean getXON() throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        /**
         * emulate external XON/OFF
         * @throws IOException
         */
        public void setXON(boolean value) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setFlowControl(FlowControl flowControl) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public EnumSet<FlowControl> getSupportedFlowControl() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public // note: only working on some devices, on other devices ignored w/o error
        void purgeHwBuffers(boolean purgeWriteBuffers, boolean purgeReadBuffers) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setBreak(boolean value) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    @SuppressWarnings({ "unused" })
    public static Map<Integer, int[]> getSupportedDevices() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
