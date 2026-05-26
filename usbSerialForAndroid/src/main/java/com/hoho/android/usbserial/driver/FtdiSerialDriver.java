/* Copyright 2011-2013 Google Inc.
 * Copyright 2013 mike wakerly <opensource@hoho.com>
 * Copyright 2020 kai morich <mail@kai-morich.de>
 *
 * Project home page: https://github.com/mik3y/usb-serial-for-android
 */
package com.hoho.android.usbserial.driver;

import android.hardware.usb.UsbConstants;
import android.hardware.usb.UsbDevice;
import android.util.Log;
import com.hoho.android.usbserial.util.MonotonicClock;
import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * driver is implemented from various information scattered over FTDI documentation
 *
 * baud rate calculation https://www.ftdichip.com/Support/Documents/AppNotes/AN232B-05_BaudRates.pdf
 * control bits https://www.ftdichip.com/Firmware/Precompiled/UM_VinculumFirmware_V205.pdf
 * device type https://www.ftdichip.com/Support/Documents/AppNotes/AN_233_Java_D2XX_for_Android_API_User_Manual.pdf -> bvdDevice
 *
 */
public class FtdiSerialDriver implements UsbSerialDriver {

    private static final String TAG = FtdiSerialPort.class.getSimpleName();

    private final UsbDevice mDevice;

    private final List<UsbSerialPort> mPorts;

    public FtdiSerialDriver(UsbDevice device) {
        mDevice = device;
        mPorts = new ArrayList<>();
        for (int port = 0; port < device.getInterfaceCount(); port++) {
            mPorts.add(new FtdiSerialPort(mDevice, port));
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

    public class FtdiSerialPort extends CommonUsbSerialPort {

        private static final int USB_WRITE_TIMEOUT_MILLIS = 5000;

        // contains MODEM_STATUS
        private static final int READ_HEADER_LENGTH = 2;

        private static final int REQTYPE_HOST_TO_DEVICE = UsbConstants.USB_TYPE_VENDOR | UsbConstants.USB_DIR_OUT;

        private static final int REQTYPE_DEVICE_TO_HOST = UsbConstants.USB_TYPE_VENDOR | UsbConstants.USB_DIR_IN;

        private static final int RESET_REQUEST = 0;

        private static final int MODEM_CONTROL_REQUEST = 1;

        private static final int SET_FLOW_CONTROL_REQUEST = 2;

        private static final int SET_BAUD_RATE_REQUEST = 3;

        private static final int SET_DATA_REQUEST = 4;

        private static final int GET_MODEM_STATUS_REQUEST = 5;

        private static final int SET_LATENCY_TIMER_REQUEST = 9;

        private static final int GET_LATENCY_TIMER_REQUEST = 10;

        private static final int MODEM_CONTROL_DTR_ENABLE = 0x0101;

        private static final int MODEM_CONTROL_DTR_DISABLE = 0x0100;

        private static final int MODEM_CONTROL_RTS_ENABLE = 0x0202;

        private static final int MODEM_CONTROL_RTS_DISABLE = 0x0200;

        private static final int MODEM_STATUS_CTS = 0x10;

        private static final int MODEM_STATUS_DSR = 0x20;

        private static final int MODEM_STATUS_RI = 0x40;

        private static final int MODEM_STATUS_CD = 0x80;

        private static final int RESET_ALL = 0;

        private static final int RESET_PURGE_RX = 1;

        private static final int RESET_PURGE_TX = 2;

        private boolean baudRateWithPort = false;

        private boolean dtr = false;

        private boolean rts = false;

        private int breakConfig = 0;

        public FtdiSerialPort(UsbDevice device, int portNumber) {
            super(device, portNumber);
        }

        @Override
        public UsbSerialDriver getDriver() {
            throw new UnsupportedOperationException("STUB: not implemented");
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
        public int read(final byte[] dest, final int timeout) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public int read(final byte[] dest, int length, final int timeout) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        protected int readFilter(byte[] buffer, int totalBytesRead) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private void setBaudrate(int baudRate) throws IOException {
            int divisor, subdivisor, effectiveBaudRate;
            if (baudRate > 3500000) {
                throw new UnsupportedOperationException("Baud rate too high");
            } else if (baudRate >= 2500000) {
                divisor = 0;
                subdivisor = 0;
                effectiveBaudRate = 3000000;
            } else if (baudRate >= 1750000) {
                divisor = 1;
                subdivisor = 0;
                effectiveBaudRate = 2000000;
            } else {
                divisor = (24000000 << 1) / baudRate;
                // round
                divisor = (divisor + 1) >> 1;
                subdivisor = divisor & 0x07;
                divisor >>= 3;
                if (// exceeds bit 13 at 183 baud
                divisor > 0x3fff)
                    throw new UnsupportedOperationException("Baud rate too low");
                effectiveBaudRate = (24000000 << 1) / ((divisor << 3) + subdivisor);
                effectiveBaudRate = (effectiveBaudRate + 1) >> 1;
            }
            double baudRateError = Math.abs(1.0 - (effectiveBaudRate / (double) baudRate));
            if (// can happen only > 1.5Mbaud
            baudRateError >= 0.031)
                throw new UnsupportedOperationException(String.format("Baud rate deviation %.1f%% is higher than allowed 3%%", baudRateError * 100));
            int value = divisor;
            int index = 0;
            switch(subdivisor) {
                // 16,15,14 = 000 - sub-integer divisor = 0
                case 0:
                    break;
                // 16,15,14 = 001 - sub-integer divisor = 0.5
                case 4:
                    value |= 0x4000;
                    break;
                // 16,15,14 = 010 - sub-integer divisor = 0.25
                case 2:
                    value |= 0x8000;
                    break;
                // 16,15,14 = 011 - sub-integer divisor = 0.125
                case 1:
                    value |= 0xc000;
                    break;
                // 16,15,14 = 100 - sub-integer divisor = 0.375
                case 3:
                    value |= 0x0000;
                    index |= 1;
                    break;
                // 16,15,14 = 101 - sub-integer divisor = 0.625
                case 5:
                    value |= 0x4000;
                    index |= 1;
                    break;
                // 16,15,14 = 110 - sub-integer divisor = 0.75
                case 6:
                    value |= 0x8000;
                    index |= 1;
                    break;
                // 16,15,14 = 111 - sub-integer divisor = 0.875
                case 7:
                    value |= 0xc000;
                    index |= 1;
                    break;
            }
            if (baudRateWithPort) {
                index <<= 8;
                index |= mPortNumber + 1;
            }
            Log.d(TAG, String.format("baud rate=%d, effective=%d, error=%.1f%%, value=0x%04x, index=0x%04x, divisor=%d, subdivisor=%d", baudRate, effectiveBaudRate, baudRateError * 100, value, index, divisor, subdivisor));
            int result = mConnection.controlTransfer(REQTYPE_HOST_TO_DEVICE, SET_BAUD_RATE_REQUEST, value, index, null, 0, USB_WRITE_TIMEOUT_MILLIS);
            if (result != 0) {
                throw new IOException("Setting baudrate failed: result=" + result);
            }
        }

        @Override
        public void setParameters(int baudRate, int dataBits, int stopBits, @Parity int parity) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        private int getStatus() throws IOException {
            byte[] data = new byte[2];
            int result = mConnection.controlTransfer(REQTYPE_DEVICE_TO_HOST, GET_MODEM_STATUS_REQUEST, 0, mPortNumber + 1, data, data.length, USB_WRITE_TIMEOUT_MILLIS);
            if (result != data.length) {
                throw new IOException("Get modem status failed: result=" + result);
            }
            return data[0];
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
        public void setFlowControl(FlowControl flowControl) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public EnumSet<FlowControl> getSupportedFlowControl() {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void purgeHwBuffers(boolean purgeWriteBuffers, boolean purgeReadBuffers) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        @Override
        public void setBreak(boolean value) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public void setLatencyTimer(int latencyTime) throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }

        public int getLatencyTimer() throws IOException {
            throw new UnsupportedOperationException("STUB: not implemented");
        }
    }

    @SuppressWarnings({ "unused" })
    public static Map<Integer, int[]> getSupportedDevices() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
