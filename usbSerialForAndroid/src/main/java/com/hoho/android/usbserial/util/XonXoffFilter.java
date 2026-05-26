package com.hoho.android.usbserial.util;

import com.hoho.android.usbserial.driver.UsbSerialPort;
import java.io.IOException;

/**
 * Some devices return XON and XOFF characters inline in read() data.
 * Other devices return XON / XOFF condition thru getXOFF() method.
 */
public class XonXoffFilter {

    private boolean xon = true;

    public XonXoffFilter() {
    }

    public boolean getXON() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    /**
     * Filter XON/XOFF from read() data and remember
     *
     * @param data unfiltered data
     * @return filtered data
     */
    public byte[] filter(byte[] data) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
