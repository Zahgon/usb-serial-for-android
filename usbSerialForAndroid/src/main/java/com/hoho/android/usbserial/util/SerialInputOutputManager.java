/* Copyright 2011-2013 Google Inc.
 * Copyright 2013 mike wakerly <opensource@hoho.com>
 *
 * Project home page: https://github.com/mik3y/usb-serial-for-android
 */
package com.hoho.android.usbserial.util;

import android.os.Process;
import android.util.Log;
import com.hoho.android.usbserial.driver.UsbSerialPort;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Utility class which services a {@link UsbSerialPort} in its {@link #runWrite()} ()} and {@link #runRead()} ()} ()} methods.
 *
 * @author mike wakerly (opensource@hoho.com)
 */
public class SerialInputOutputManager {

    public enum State {

        STOPPED, STARTING, RUNNING, STOPPING
    }

    public static boolean DEBUG = false;

    private static final String TAG = SerialInputOutputManager.class.getSimpleName();

    private static final int WRITE_BUFFER_SIZE = 4096;

    private int mReadTimeout = 0;

    private int mWriteTimeout = 0;

    private int mReadQueueBufferCount = 0;

    //       no mReadQueueBufferSize, using mReadBuffer.size instead
    private final Object mReadBufferLock = new Object();

    private final Object mWriteBufferLock = new Object();

    // default size = getReadEndpoint().getMaxPacketSize()
    private ByteBuffer mReadBuffer;

    private ByteBuffer mWriteBuffer = ByteBuffer.allocate(WRITE_BUFFER_SIZE);

    private int mThreadPriority = Process.THREAD_PRIORITY_URGENT_AUDIO;

    private final AtomicReference<State> mState = new AtomicReference<>(State.STOPPED);

    private CountDownLatch mStartuplatch = new CountDownLatch(2);

    // Synchronized by 'this'
    private Listener mListener;

    private final UsbSerialPort mSerialPort;

    public interface Listener {

        /**
         * Called when new incoming data is available.
         */
        void onNewData(byte[] data);

        /**
         * Called when {@link SerialInputOutputManager#runRead()} ()} or {@link SerialInputOutputManager#runWrite()} ()} ()} aborts due to an error.
         */
        void onRunError(Exception e);
    }

    public SerialInputOutputManager(UsbSerialPort serialPort) {
        mSerialPort = serialPort;
        mReadBuffer = ByteBuffer.allocate(serialPort.getReadEndpoint().getMaxPacketSize());
    }

    public SerialInputOutputManager(UsbSerialPort serialPort, Listener listener) {
        this(serialPort);
        mListener = listener;
    }

    public synchronized void setListener(Listener listener) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public synchronized Listener getListener() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * setThreadPriority. By default a higher priority than UI thread is used to prevent data loss
     *
     * @param threadPriority  see {@link Process#setThreadPriority(int)}
     */
    public void setThreadPriority(int threadPriority) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * read/write timeout
     */
    public void setReadTimeout(int timeout) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getReadTimeout() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWriteTimeout(int timeout) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getWriteTimeout() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * read/write buffer size
     */
    public void setReadBufferSize(int bufferSize) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getReadBufferSize() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public void setWriteBufferSize(int bufferSize) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getWriteBufferSize() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Set read queue, similar to {@link UsbSerialPort#setReadQueue}
     * except buffer size to be set before with {@link #setReadBufferSize}.
     *
     * @param bufferCount number of buffers to use for readQueue,
     *                    disable with value 0
     */
    public void setReadQueue(int bufferCount) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public int getReadQueueBufferCount() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * write data asynchronously
     */
    public void writeAsync(byte[] data) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * start SerialInputOutputManager in separate threads
     */
    public void start() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * stop SerialInputOutputManager threads
     *
     * when using readTimeout == 0 (default), additionally use usbSerialPort.close() to
     * interrupt blocking read
     */
    public void stop() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public State getState() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * @return true if the thread is still running
     */
    private boolean isStillRunning() {
        State state = mState.get();
        return ((state == State.RUNNING) || (state == State.STARTING)) && !Thread.currentThread().isInterrupted();
    }

    /**
     * Notify listener of an error
     *
     * @param e the exception
     */
    private void notifyErrorListener(Throwable e) {
        Listener listener = getListener();
        if (listener != null) {
            try {
                listener.onRunError(e instanceof Exception ? (Exception) e : new Exception(e));
            } catch (Throwable t) {
                Log.w(TAG, "Exception in onRunError: " + t.getMessage(), t);
            }
        }
    }

    /**
     * Set the thread priority
     */
    private void setThreadPriority() {
        if (mThreadPriority != Process.THREAD_PRIORITY_DEFAULT) {
            Process.setThreadPriority(mThreadPriority);
        }
    }

    /**
     * Continuously services the read buffers until {@link #stop()} is called, or until a driver exception is
     * raised.
     */
    void runRead() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Continuously services the write buffers until {@link #stop()} is called, or until a driver exception is
     * raised.
     */
    void runWrite() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    private void stepRead() throws IOException {
        // Handle incoming data.
        byte[] buffer;
        synchronized (mReadBufferLock) {
            buffer = mReadBuffer.array();
        }
        int len = mSerialPort.read(buffer, mReadTimeout);
        if (len > 0) {
            if (DEBUG) {
                Log.d(TAG, "Read data len=" + len);
            }
            final Listener listener = getListener();
            if (listener != null) {
                final byte[] data = new byte[len];
                System.arraycopy(buffer, 0, data, 0, len);
                listener.onNewData(data);
            }
        }
    }

    private void stepWrite() throws IOException, InterruptedException {
        // Handle outgoing data.
        byte[] buffer = null;
        synchronized (mWriteBufferLock) {
            int len = mWriteBuffer.position();
            if (len > 0) {
                buffer = new byte[len];
                mWriteBuffer.rewind();
                mWriteBuffer.get(buffer, 0, len);
                mWriteBuffer.clear();
                // Notify writeAsync that there is space in the buffer
                mWriteBufferLock.notifyAll();
            } else {
                mWriteBufferLock.wait();
            }
        }
        if (buffer != null) {
            if (DEBUG) {
                Log.d(TAG, "Writing data len=" + buffer.length);
            }
            mSerialPort.write(buffer, mWriteTimeout);
        }
    }
}
