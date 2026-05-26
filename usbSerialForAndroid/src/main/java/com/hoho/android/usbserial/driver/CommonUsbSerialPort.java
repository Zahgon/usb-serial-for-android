/* Copyright 2011-2013 Google Inc.
 * Copyright 2013 mike wakerly <opensource@hoho.com>
 *
 * Project home page: https://github.com/mik3y/usb-serial-for-android
 */
package com.hoho.android.usbserial.driver;

import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbRequest;
import android.os.Build;
import android.util.Log;
import com.hoho.android.usbserial.util.MonotonicClock;
import com.hoho.android.usbserial.util.UsbUtils;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.EnumSet;
import java.util.LinkedList;
import java.util.Objects;

/**
 * A base class shared by several driver implementations.
 *
 * @author mike wakerly (opensource@hoho.com)
 */
public abstract class CommonUsbSerialPort implements UsbSerialPort {

    public static boolean DEBUG = false;

    private static final String TAG = CommonUsbSerialPort.class.getSimpleName();

    // = old bulkTransfer limit prior to Android 9
    private static final int MAX_READ_SIZE = 16 * 1024;

    protected final UsbDevice mDevice;

    protected final int mPortNumber;

    // non-null when open()
    protected UsbDeviceConnection mConnection;

    protected UsbEndpoint mReadEndpoint;

    protected UsbEndpoint mWriteEndpoint;

    protected UsbRequest mReadRequest;

    protected LinkedList<UsbRequest> mReadQueueRequests;

    private int mReadQueueBufferCount;

    private int mReadQueueBufferSize;

    protected FlowControl mFlowControl = FlowControl.NONE;

    // override for testing
    protected UsbUtils.Supplier<UsbRequest> mUsbRequestSupplier = UsbRequest::new;

    /**
     * Internal write buffer.
     *  Guarded by {@link #mWriteBufferLock}.
     *  Default length = mReadEndpoint.getMaxPacketSize()
     */
    protected byte[] mWriteBuffer;

    protected final Object mWriteBufferLock = new Object();

    public CommonUsbSerialPort(UsbDevice device, int portNumber) {
        mDevice = device;
        mPortNumber = portNumber;
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public UsbDevice getDevice() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getPortNumber() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public UsbEndpoint getWriteEndpoint() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public UsbEndpoint getReadEndpoint() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Returns the device serial number
     *  @return serial number
     */
    @Override
    public String getSerial() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Sets the size of the internal buffer used to exchange data with the USB
     * stack for write operations.  Most users should not need to change this.
     *
     * @param bufferSize the size in bytes, <= 0 resets original size
     */
    public final void setWriteBufferSize(int bufferSize) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void setReadQueue(int bufferCount, int bufferSize) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getReadQueueBufferCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int getReadQueueBufferSize() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private boolean useReadQueue() {
        return mReadQueueBufferCount != 0;
    }

    @Override
    public void open(UsbDeviceConnection connection) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected abstract void openInt() throws IOException;

    @Override
    public void close() throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected abstract void closeInt();

    /**
     * use simple USB request supported by all devices to test if connection is still valid
     */
    protected void testConnection(boolean full) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected void testConnection(boolean full, String msg) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int read(final byte[] dest, final int timeout) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int read(final byte[] dest, final int length, final int timeout) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    protected int read(final byte[] dest, int length, final int timeout, boolean testConnection) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void write(byte[] src, int timeout) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void write(final byte[] src, int length, final int timeout) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean isOpen() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public abstract void setParameters(int baudRate, int dataBits, int stopBits, @Parity int parity) throws IOException;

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
    public void setFlowControl(FlowControl flowcontrol) throws IOException {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public FlowControl getFlowControl() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public EnumSet<FlowControl> getSupportedFlowControl() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean getXON() throws IOException {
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
}
