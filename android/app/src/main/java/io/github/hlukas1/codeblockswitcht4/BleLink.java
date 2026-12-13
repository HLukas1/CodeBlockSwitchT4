package io.github.hlukas1.codeblockswitcht4;

import android.Manifest;
import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.bluetooth.BluetoothStatusCodes;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanFilter;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelUuid;
import android.util.Log;

import androidx.core.content.ContextCompat;
import androidx.core.content.IntentCompat;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Bluetooth-LE-Verbindung, Gegenstück zu BleApi.h in der Firmware. */
@SuppressLint("MissingPermission")   // wird in allowed() geprüft
final class BleLink extends Link {

    private static final String TAG = "T4Link";

    private static final UUID SERVICE = UUID.fromString("7a5c0001-4c1b-4f0e-9d54-54344d534700");
    private static final UUID RX = UUID.fromString("7a5c0002-4c1b-4f0e-9d54-54344d534700");
    private static final UUID TX = UUID.fromString("7a5c0003-4c1b-4f0e-9d54-54344d534700");
    private static final UUID CCCD = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb");

    private static final int WANTED_MTU = 247;
    private static final long CONNECT_TIMEOUT_MS = 20_000;
    private static final long PAIRING_TIMEOUT_MS = 70_000;
    private static final long RETRY_MS = 2_000;
    // Beim Verbinden mit dem Steuergerät antwortet das Gerät bis ca. 20 s nicht
    private static final long REPLY_TIMEOUT_MS = 30_000;
    private static final int MAX_QUEUE = 30;

    // Status beim Trennen, wenn das Gerät die Kopplung nicht mehr kennt
    private static final int HCI_AUTH_FAILURE = 0x05;
    private static final int HCI_KEY_MISSING = 0x06;
    private static final int HCI_MIC_FAILURE = 0x3D;
    private static final int GATT_AUTH_FAIL = 137;

    private static final class Request {
        final String line;
        final Reply reply;

        Request(String line, Reply reply) {
            this.line = line;
            this.reply = reply;
        }
    }

    private final Context context;
    private final BluetoothAdapter adapter;
    private final SharedPreferences prefs;
    private final Handler main = new Handler(Looper.getMainLooper());

    private final Map<Object, Boolean> holders = new HashMap<>();
    private final ArrayDeque<Request> queue = new ArrayDeque<>();

    private BluetoothGatt gatt;
    private BluetoothGattCharacteristic rx;
    private ScanCallback scan;
    private int payload = 20;

    private Request current;
    private int currentId;
    private byte[][] frames;
    private int nextFrame;
    private final FrameReader reader = new FrameReader();

    private final Runnable retryLater = this::connect;
    private final Runnable connectTimeout = () -> {
        Log.w(TAG, "Zeitüberschreitung beim Verbinden");
        drop(true);
    };
    private final Runnable replyTimeout = () -> {
        Log.w(TAG, "Keine Antwort vom Gerät");
        drop(true);
    };

    BleLink(Context context) {
        this.context = context;
        BluetoothManager manager = context.getSystemService(BluetoothManager.class);
        adapter = manager == null ? null : manager.getAdapter();
        prefs = context.getSharedPreferences("link", Context.MODE_PRIVATE);

        IntentFilter filter = new IntentFilter(BluetoothDevice.ACTION_BOND_STATE_CHANGED);
        filter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
        ContextCompat.registerReceiver(context, new BroadcastReceiver() {
            @Override
            public void onReceive(Context c, Intent intent) {
                if (BluetoothAdapter.ACTION_STATE_CHANGED.equals(intent.getAction())) {
                    onAdapterChanged(intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, -1));
                } else {
                    onBondChanged(
                            IntentCompat.getParcelableExtra(intent, BluetoothDevice.EXTRA_DEVICE, BluetoothDevice.class),
                            intent.getIntExtra(BluetoothDevice.EXTRA_BOND_STATE, -1));
                }
            }
        }, filter, ContextCompat.RECEIVER_EXPORTED);
    }

    // ---------- Öffentliche Schnittstelle ----------

    @Override
    public boolean hasDevice() {
        return prefs.getString("address", null) != null;
    }

    @Override
    public void acquire(Object holder, boolean canPair) {
        holders.put(holder, canPair);
        if (gatt == null && scan == null) connect();
    }

    @Override
    public void release(Object holder) {
        holders.remove(holder);
        if (holders.isEmpty()) {
            main.removeCallbacks(retryLater);
            drop(false);
            setState(State.CONNECTING);
        } else if (!canPair() && (scan != null || state() == State.PAIRING)) {
            drop(false);
            setState(State.NOT_PAIRED);
        }
    }

    @Override
    public void retry() {
        if (state() == State.READY || state() == State.PAIRING) return;
        drop(false);
        connect();
    }

    @Override
    public void request(String method, String url, Reply reply) {
        if (state() != State.READY || queue.size() >= MAX_QUEUE) {
            main.post(() -> reply.onReply(0, ""));
            return;
        }
        queue.add(new Request(method + " " + url, reply));
        pump();
    }

    // ---------- Verbindungsaufbau ----------

    private boolean canPair() {
        return holders.containsValue(true);
    }

    static String[] permissions() {
        return Build.VERSION.SDK_INT >= 31
                ? new String[]{Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT}
                : new String[]{Manifest.permission.ACCESS_FINE_LOCATION};
    }

    private boolean allowed() {
        // Vor Android 12 wird die Berechtigung nur für die Suche gebraucht
        if (Build.VERSION.SDK_INT < 31 && hasDevice()) return true;
        for (String p : permissions()) {
            if (ContextCompat.checkSelfPermission(context, p) != PackageManager.PERMISSION_GRANTED) return false;
        }
        return true;
    }

    private void connect() {
        main.removeCallbacks(retryLater);
        if (holders.isEmpty() || gatt != null || scan != null) return;

        if (!allowed()) {
            setState(State.NO_PERMISSION);
            return;
        }
        if (adapter == null || !adapter.isEnabled()) {
            setState(State.BLUETOOTH_OFF);
            return;
        }

        String address = prefs.getString("address", null);
        if (address != null) {
            setState(State.CONNECTING);
            open(adapter.getRemoteDevice(address));
        } else if (canPair()) {
            startScan();
        } else {
            setState(State.NOT_PAIRED);
        }
    }

    private void startScan() {
        BluetoothLeScanner scanner = adapter.getBluetoothLeScanner();
        if (scanner == null) {
            setState(State.BLUETOOTH_OFF);
            return;
        }
        setState(State.SEARCHING);
        scan = new ScanCallback() {
            @Override
            public void onScanResult(int type, ScanResult result) {
                main.post(() -> {
                    if (scan != this) return;
                    stopScan();
                    open(result.getDevice());
                });
            }

            @Override
            public void onScanFailed(int error) {
                main.post(() -> {
                    if (scan != this) return;
                    Log.w(TAG, "Suche fehlgeschlagen: " + error);
                    scan = null;
                    main.postDelayed(retryLater, 5 * RETRY_MS);
                });
            }
        };
        scanner.startScan(
                Collections.singletonList(new ScanFilter.Builder().setServiceUuid(new ParcelUuid(SERVICE)).build()),
                new ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build(),
                scan);
    }

    private void stopScan() {
        if (scan == null) return;
        BluetoothLeScanner scanner = adapter.getBluetoothLeScanner();
        if (scanner != null && allowed()) scanner.stopScan(scan);
        scan = null;
    }

    private void open(BluetoothDevice device) {
        main.removeCallbacks(connectTimeout);
        main.postDelayed(connectTimeout, CONNECT_TIMEOUT_MS);
        gatt = device.connectGatt(context, false, new Callback(), BluetoothDevice.TRANSPORT_LE);
        if (gatt == null) drop(true);
    }

    /** Verbindung schließen und offene Anfragen mit Status 0 beantworten. */
    private void drop(boolean again) {
        main.removeCallbacks(connectTimeout);
        main.removeCallbacks(replyTimeout);
        stopScan();

        if (gatt != null) {
            if (allowed()) {
                gatt.disconnect();
                gatt.close();
            }
            gatt = null;
        }
        rx = null;
        payload = 20;
        frames = null;
        reader.reset();

        ArrayDeque<Request> open = new ArrayDeque<>(queue);
        if (current != null) open.addFirst(current);
        queue.clear();
        current = null;

        if (again) {
            setState(State.CONNECTING);
            main.removeCallbacks(retryLater);
            main.postDelayed(retryLater, RETRY_MS);
        }
        for (Request r : open) main.post(() -> r.reply.onReply(0, ""));
    }

    private void stop(State reason) {
        drop(false);
        setState(reason);
    }

    private void onAdapterChanged(int adapterState) {
        if (adapterState == BluetoothAdapter.STATE_ON) {
            connect();
        } else if (adapterState == BluetoothAdapter.STATE_TURNING_OFF || adapterState == BluetoothAdapter.STATE_OFF) {
            main.removeCallbacks(retryLater);
            if (!holders.isEmpty()) stop(State.BLUETOOTH_OFF);
        }
    }

    private void onBondChanged(BluetoothDevice device, int bond) {
        if (gatt == null || device == null || !device.getAddress().equals(gatt.getDevice().getAddress())) return;
        if (bond == BluetoothDevice.BOND_BONDED && state() == State.PAIRING) {
            setUp();
        } else if (bond == BluetoothDevice.BOND_NONE) {
            stop(state() == State.PAIRING ? State.PAIR_FAILED : State.BOND_LOST);
        }
    }

    private void onConnected() {
        BluetoothDevice device = gatt.getDevice();
        int bond = device.getBondState();
        if (bond == BluetoothDevice.BOND_BONDED) {
            setUp();
        } else if (canPair()) {
            main.removeCallbacks(connectTimeout);
            main.postDelayed(connectTimeout, PAIRING_TIMEOUT_MS);
            setState(State.PAIRING);
            if (bond == BluetoothDevice.BOND_NONE && !device.createBond()) stop(State.PAIR_FAILED);
        } else {
            stop(State.NOT_PAIRED);
        }
    }

    private void setUp() {
        prefs.edit().putString("address", gatt.getDevice().getAddress()).apply();
        setState(State.CONNECTING);
        main.removeCallbacks(connectTimeout);
        main.postDelayed(connectTimeout, CONNECT_TIMEOUT_MS);
        gatt.requestConnectionPriority(BluetoothGatt.CONNECTION_PRIORITY_HIGH);
        if (!gatt.requestMtu(WANTED_MTU)) gatt.discoverServices();
    }

    @SuppressWarnings("deprecation")
    private void onServices() {
        BluetoothGattService service = gatt.getService(SERVICE);
        BluetoothGattCharacteristic tx = service == null ? null : service.getCharacteristic(TX);
        BluetoothGattDescriptor cccd = tx == null ? null : tx.getDescriptor(CCCD);
        rx = service == null ? null : service.getCharacteristic(RX);
        if (rx == null || cccd == null) {
            Log.w(TAG, "Dienst nicht gefunden, ist die Bluetooth-Firmware aufgespielt?");
            drop(true);
            return;
        }
        gatt.setCharacteristicNotification(tx, true);
        if (Build.VERSION.SDK_INT >= 33) {
            gatt.writeDescriptor(cccd, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
        } else {
            cccd.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
            gatt.writeDescriptor(cccd);
        }
    }

    private void onReady() {
        main.removeCallbacks(connectTimeout);
        setState(State.READY);
        pump();
    }

    private void onDisconnected(int status) {
        boolean bondProblem = status == HCI_AUTH_FAILURE || status == HCI_KEY_MISSING
                || status == HCI_MIC_FAILURE || status == GATT_AUTH_FAIL;
        if (state() == State.PAIRING) {
            stop(State.PAIR_FAILED);
        } else if (bondProblem && gatt.getDevice().getBondState() == BluetoothDevice.BOND_BONDED) {
            stop(State.BOND_LOST);
        } else {
            drop(true);
        }
    }

    // ---------- Anfragen ----------

    private void pump() {
        if (current != null || state() != State.READY || queue.isEmpty()) return;
        current = queue.poll();
        currentId = (currentId + 1) & 0xFF;
        frames = Frames.split(currentId, current.line, payload);
        nextFrame = 0;
        reader.start(currentId);
        main.postDelayed(replyTimeout, REPLY_TIMEOUT_MS);
        writeFrame();
    }

    @SuppressWarnings("deprecation")
    private void writeFrame() {
        byte[] frame = frames[nextFrame++];
        boolean ok;
        if (Build.VERSION.SDK_INT >= 33) {
            ok = gatt.writeCharacteristic(rx, frame, BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT)
                    == BluetoothStatusCodes.SUCCESS;
        } else {
            rx.setWriteType(BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT);
            rx.setValue(frame);
            ok = gatt.writeCharacteristic(rx);
        }
        if (!ok) drop(true);
    }

    private void onWritten(int status) {
        if (status == BluetoothGatt.GATT_INSUFFICIENT_AUTHENTICATION
                || status == BluetoothGatt.GATT_INSUFFICIENT_ENCRYPTION) {
            stop(State.BOND_LOST);
        } else if (status != BluetoothGatt.GATT_SUCCESS) {
            drop(true);
        } else if (current != null && frames != null && nextFrame < frames.length) {
            writeFrame();
        }
    }

    private void onFrame(byte[] data) {
        if (current == null) return;
        FrameReader.Result result = reader.add(data);
        if (result == FrameReader.Result.BROKEN) {
            drop(true);
        } else if (result == FrameReader.Result.DONE) {
            main.removeCallbacks(replyTimeout);
            Request done = current;
            current = null;
            int status = reader.status();
            String body = reader.body();
            done.reply.onReply(status, body);
            pump();
        }
    }

    /** Leitet die Rückrufe aus dem Bluetooth-Thread in den Haupt-Thread. */
    private final class Callback extends BluetoothGattCallback {

        private void run(BluetoothGatt g, Runnable action) {
            main.post(() -> {
                if (g == gatt) action.run();   // veraltete Verbindung ignorieren
            });
        }

        @Override
        public void onConnectionStateChange(BluetoothGatt g, int status, int newState) {
            if (newState == BluetoothProfile.STATE_CONNECTED) run(g, BleLink.this::onConnected);
            else if (newState == BluetoothProfile.STATE_DISCONNECTED) run(g, () -> onDisconnected(status));
        }

        @Override
        public void onMtuChanged(BluetoothGatt g, int mtu, int status) {
            run(g, () -> {
                if (status == BluetoothGatt.GATT_SUCCESS) payload = mtu - 3;
                if (state() == State.CONNECTING) g.discoverServices();
            });
        }

        @Override
        public void onServicesDiscovered(BluetoothGatt g, int status) {
            run(g, BleLink.this::onServices);
        }

        @Override
        public void onDescriptorWrite(BluetoothGatt g, BluetoothGattDescriptor d, int status) {
            run(g, () -> {
                if (status == BluetoothGatt.GATT_SUCCESS) onReady();
                else drop(true);
            });
        }

        @Override
        public void onCharacteristicWrite(BluetoothGatt g, BluetoothGattCharacteristic c, int status) {
            run(g, () -> onWritten(status));
        }

        @Override
        public void onCharacteristicChanged(BluetoothGatt g, BluetoothGattCharacteristic c, byte[] value) {
            byte[] copy = value.clone();
            run(g, () -> onFrame(copy));
        }

        @Override
        @SuppressWarnings("deprecation")
        public void onCharacteristicChanged(BluetoothGatt g, BluetoothGattCharacteristic c) {
            // Nur bis Android 12, danach kommt die Variante mit value
            if (Build.VERSION.SDK_INT < 33) onCharacteristicChanged(g, c, c.getValue());
        }
    }
}
