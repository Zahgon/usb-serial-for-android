package com.hoho.android.usbserial.examples;

import android.app.AlertDialog;
import android.content.Context;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.ListFragment;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import com.hoho.android.usbserial.driver.UsbSerialDriver;
import com.hoho.android.usbserial.driver.UsbSerialProber;
import java.util.ArrayList;
import java.util.Locale;

public class DevicesFragment extends ListFragment {

    static class ListItem {

        UsbDevice device;

        int port;

        UsbSerialDriver driver;

        ListItem(UsbDevice device, int port, UsbSerialDriver driver) {
            this.device = device;
            this.port = port;
            this.driver = driver;
        }
    }

    private final ArrayList<ListItem> listItems = new ArrayList<>();

    private ArrayAdapter<ListItem> listAdapter;

    private int baudRate = 19200;

    private boolean withIoManager = true;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void onActivityCreated(Bundle savedInstanceState) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, MenuInflater inflater) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void onResume() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    void refresh() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public void onListItemClick(@NonNull ListView l, @NonNull View v, int position, long id) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
