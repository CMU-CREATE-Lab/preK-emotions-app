package org.cmucreatelab.android.flutterprek.ble.flower;

import android.bluetooth.BluetoothDevice;
import android.content.Context;
import androidx.annotation.NonNull;
import android.util.Log;

import org.cmucreatelab.android.flutterprek.Constants;
import org.cmucreatelab.android.flutterprek.ble.bluetooth_birdbrain.UARTConnection;

public class BleFlower {

    private UARTConnection uartConnection;
    public NotificationCallback notificationCallback = null;
    private static String ledCountUnimplemented = "-1";


    public BleFlower(Context appContext, BluetoothDevice device, UARTConnection.ConnectionListener connectionListener) {
        this.uartConnection = new UARTConnection(appContext, device, Constants.FLOWER_UART_SETTINGS, connectionListener);
        uartConnection.addRxDataListener(new UARTConnection.RXDataListener() {
            @Override
            public void onRXData(byte[] newData) {
                String notification = new String(newData).trim();
                Log.d(Constants.LOG_TAG, "newData='" + notification + "'");
                if (notificationCallback != null) {
                    String[] params = notification.split(",");
                    if (params.length == 3 && "B".equals(params[0].trim())) {
                        try {
                            int messageVersion = Integer.parseInt(params[1].trim());
                            int percentage = Integer.parseInt(params[2].trim());
                            if (messageVersion == 1 && percentage >= 0 && percentage <= 100) {
                                notificationCallback.onReceivedBattery(messageVersion, percentage);
                            } else {
                                Log.w(Constants.LOG_TAG, "unsupported flower battery response='" + notification + "'");
                            }
                        } catch (NumberFormatException e) {
                            Log.e(Constants.LOG_TAG, "invalid flower battery response='" + notification + "'", e);
                        }
                        return;
                    }
                    if (Constants.SUPPORT_LEGACY_FLOWER_PROTOCOL) {

                        if (params.length == 5) {
                            notificationCallback.onReceivedData(params[0], params[1], params[2], params[3], params[4]);
                        } else if (params.length == 4) {
                            notificationCallback.onReceivedData(params[0], params[1], params[2], params[3], ledCountUnimplemented);
                        } else if (params.length == 3) {
                            // NOTE: this value increments on the new flower but is unused by the onReceivedData method, so a constant here is okay.
                            String str = "0";
                            notificationCallback.onReceivedData(str, params[0], params[1], params[2], ledCountUnimplemented);
                        } else {
                            Log.e(Constants.LOG_TAG, "parsed invalid number of params from notification='" + new String(newData).trim() + "'; unable to call NotificationCallback.");
                            return;
                        }
                    } else {
                        if (params.length < 4) {
                            Log.e(Constants.LOG_TAG, "parsed less than four params from notification='" + new String(newData).trim() + "'; unable to call NotificationCallback.");
                            return;
                        }
                        notificationCallback.onReceivedData(params[0], params[1], params[2], params[3], ledCountUnimplemented);
                    }
                }
            }
        });
    }


    public boolean isConnected() {
        return uartConnection.isConnected();
    }


    public String getDeviceName() {
        BluetoothDevice bluetoothDevice = uartConnection.getBLEDevice();
        if (bluetoothDevice == null) {
            Log.w(Constants.LOG_TAG, "getDeviceName with null bluetooth device");
            return null;
        }
        return bluetoothDevice.getName();
    }


    public void writeData(byte[] bytes) {
        if (bytes != null) {
            boolean wrote = this.uartConnection.writeBytes(bytes);
            if (!wrote) {
                Log.w(Constants.LOG_TAG, "Value: " + bytes[0] + " was not written");
            }
        }
    }


    public void disconnect() {
        this.uartConnection.disconnect();
    }


    public void requestBatteryStatus() {
        writeData("B?".getBytes());
        writeData(new byte[] {0x0D});
    }


    public interface NotificationCallback {
        void onReceivedData(@NonNull String arg1, @NonNull String arg2, @NonNull String arg3, @NonNull String arg4, @NonNull String arg5);
        void onReceivedBattery(int messageVersion, int percentage);
    }

}



