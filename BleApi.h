#pragma once

// =====================================================
// BLUETOOTH-SCHNITTSTELLE ZUR ANDROID-APP
//
// Ersetzt den Webserver: Die App schickt dieselben Anfragen
// wie früher der Browser ("GET /api/live", "POST /api/...")
// und bekommt dieselben JSON-Antworten. Die Handler in der
// .ino bleiben dadurch unverändert.
//
// Anfrage  (App -> Gerät, Characteristic RX, Write):
//   Byte 0  Nummer der Anfrage
//   Byte 1  Bit 0 = letztes Paket
//   ab 2    Text, z. B. "POST /api/codeblock?to=3"
//
// Antwort  (Gerät -> App, Characteristic TX, Notify):
//   Byte 0  Nummer der Anfrage
//   Byte 1  Bit 0 = erstes Paket, Bit 1 = letztes Paket
//   Byte 2  laufende Paketnummer (0, 1, 2 ...)
//   ab 3    erstes Paket: 2 Byte Statuscode (High, Low),
//           danach der Inhalt (UTF-8)
//
// Sicherheit: Zugriff nur nach Kopplung. Der 6-stellige
// Code ist jedes Mal zufällig und steht auf dem OLED.
// =====================================================

#include <BLEDevice.h>
#include <BLEServer.h>
#include <BLESecurity.h>
#include <host/ble_hs.h>
#include <host/ble_gatt.h>

#define BLE_SERVICE_UUID "7a5c0001-4c1b-4f0e-9d54-54344d534700"
#define BLE_RX_UUID      "7a5c0002-4c1b-4f0e-9d54-54344d534700"
#define BLE_TX_UUID      "7a5c0003-4c1b-4f0e-9d54-54344d534700"

// Gleiche Namen wie im Webserver, damit die Routen gleich aussehen
enum BleMethod : uint8_t { HTTP_ANY, HTTP_GET, HTTP_POST };

const uint16_t BLE_LINE_MAX = 512;

struct BleRequest {
  uint16_t conn;
  uint8_t id;
  char line[BLE_LINE_MAX];
};

class BleApi : public BLEServerCallbacks,
               public BLECharacteristicCallbacks,
               public BLESecurityCallbacks {
public:
  typedef void (*Handler)();

  void on(const char *path, BleMethod method, Handler handler) {
    if (routeCount < MAX_ROUTES) routes[routeCount++] = {path, method, handler};
  }
  void on(const char *path, Handler handler) { on(path, HTTP_ANY, handler); }

  // Wird während langer Antworten aufgerufen (K-Line am Leben halten)
  void onIdle(Handler handler) { idle = handler; }

  void begin(const char *name) {
    queue = xQueueCreate(3, sizeof(BleRequest));

    BLEDevice::init(name);
    BLEDevice::setMTU(247);
    BLEDevice::setPower(ESP_PWR_LVL_P9);

    BLESecurity::setPassKey(false);            // zufälliger Code ...
    BLESecurity::regenPassKeyOnConnect(true);  // ... bei jeder Kopplung neu
    BLESecurity::setCapability(ESP_IO_CAP_OUT);
    BLESecurity::setAuthenticationMode(true, true, true);
    BLESecurity::setForceAuthentication(false);
    BLEDevice::setSecurityCallbacks(this);

    server = BLEDevice::createServer();
    server->setCallbacks(this);
    server->advertiseOnDisconnect(true);

    BLEService *service = server->createService(BLE_SERVICE_UUID);

    BLECharacteristic *rx = service->createCharacteristic(
      BLE_RX_UUID,
      BLECharacteristic::PROPERTY_WRITE |
      BLECharacteristic::PROPERTY_WRITE_ENC |
      BLECharacteristic::PROPERTY_WRITE_AUTHEN);
    rx->setCallbacks(this);

    tx = service->createCharacteristic(
      BLE_TX_UUID, BLECharacteristic::PROPERTY_NOTIFY);

    service->start();

    BLEAdvertising *adv = BLEDevice::getAdvertising();
    adv->addServiceUUID(BLE_SERVICE_UUID);
    adv->setScanResponse(true);
    BLEDevice::startAdvertising();
  }

  // Im loop(): höchstens eine Anfrage abarbeiten
  void handleClient() {
    if (queue == nullptr || xQueueReceive(queue, &req, 0) != pdTRUE) return;
    if (!connected || req.conn != conn) return;

    String line(req.line);
    int space = line.indexOf(' ');
    BleMethod method = line.startsWith("POST ") ? HTTP_POST : HTTP_GET;
    String url = space > 0 ? line.substring(space + 1) : line;

    int q = url.indexOf('?');
    query = q >= 0 ? url.substring(q + 1) : String("");
    String path = q >= 0 ? url.substring(0, q) : url;

    for (uint8_t i = 0; i < routeCount; i++) {
      if (path != routes[i].path) continue;
      if (routes[i].method != HTTP_ANY && routes[i].method != method) continue;
      routes[i].handler();
      return;
    }
    send(404, "", "{\"ok\":false,\"msg\":\"Unbekannte Anfrage\"}");
  }

  bool hasArg(const char *name) {
    String value;
    return findArg(name, value);
  }

  String arg(const char *name) {
    String value;
    findArg(name, value);
    return value;
  }

  void sendHeader(const char *, const char *) {}

  void send(int code, const char *, const String &body) {
    // ATT-Kopf 3 Byte + eigener Kopf 3 Byte
    uint16_t mtu = ble_att_mtu(conn);
    size_t room = (mtu >= 23 ? mtu : 23) - 6;
    if (room > sizeof(frame) - 3) room = sizeof(frame) - 3;

    const uint8_t *data = (const uint8_t *)body.c_str();
    size_t total = body.length(), pos = 0;
    uint8_t seq = 0;

    do {
      size_t head = 3;
      frame[0] = req.id;
      frame[1] = seq == 0 ? 1 : 0;
      frame[2] = seq;
      if (seq == 0) {
        frame[head++] = (uint8_t)(code >> 8);
        frame[head++] = (uint8_t)(code & 0xFF);
      }

      size_t n = total - pos;
      if (n > room + 3 - head) n = room + 3 - head;
      memcpy(frame + head, data + pos, n);
      pos += n;
      if (pos >= total) frame[1] |= 2;

      if (!notify(frame, head + n)) return;
      seq++;
    } while (pos < total);
  }

  // Code, der gerade auf dem OLED stehen soll (sonst false)
  bool passkeyVisible(uint32_t &key) {
    if (!passkeyActive) return false;
    if (!connected || millis() - passkeySince > 60000) {
      passkeyActive = false;
      return false;
    }
    key = passkey;
    return true;
  }

  // ---------- Rückrufe aus dem Bluetooth-Task ----------

  void onConnect(BLEServer *, ble_gap_conn_desc *desc) override {
    conn = desc->conn_handle;
    lineLen = 0;
    connected = true;
    Serial.println("Bluetooth: verbunden");
  }

  void onDisconnect(BLEServer *, ble_gap_conn_desc *) override {
    connected = false;
    passkeyActive = false;
    Serial.println("Bluetooth: getrennt");
  }

  void onWrite(BLECharacteristic *c, ble_gap_conn_desc *desc) override {
    if (!desc->sec_state.encrypted || !desc->sec_state.authenticated) return;

    size_t len = c->getLength();
    const uint8_t *data = c->getData();
    if (len < 2) return;

    if (data[0] != lineId) lineLen = 0;   // neue Anfrage
    lineId = data[0];

    if (lineLen + len - 2 >= BLE_LINE_MAX) {
      lineLen = 0;
      return;
    }
    memcpy(incoming.line + lineLen, data + 2, len - 2);
    lineLen += len - 2;

    if (data[1] & 1) {
      incoming.line[lineLen] = 0;
      incoming.id = lineId;
      incoming.conn = desc->conn_handle;
      lineLen = 0;
      xQueueSend(queue, &incoming, 0);
    }
  }

  void onPassKeyNotify(uint32_t key) override {
    passkey = key;
    passkeySince = millis();
    passkeyActive = true;
  }

  void onAuthenticationComplete(ble_gap_conn_desc *desc) override {
    passkeyActive = false;
    Serial.println(desc->sec_state.authenticated
                     ? "Bluetooth: gekoppelt"
                     : "Bluetooth: Kopplung fehlgeschlagen");
  }

private:
  static const uint8_t MAX_ROUTES = 24;
  struct Route { const char *path; BleMethod method; Handler handler; };

  Route routes[MAX_ROUTES];
  uint8_t routeCount = 0;
  Handler idle = nullptr;

  BLEServer *server = nullptr;
  BLECharacteristic *tx = nullptr;
  QueueHandle_t queue = nullptr;

  volatile bool connected = false;
  volatile uint16_t conn = 0;

  // Nur im Bluetooth-Task benutzt
  BleRequest incoming;
  size_t lineLen = 0;
  uint8_t lineId = 0;

  // Nur im loop() benutzt
  BleRequest req;
  String query;
  uint8_t frame[244];

  volatile bool passkeyActive = false;
  volatile uint32_t passkey = 0;
  volatile uint32_t passkeySince = 0;

  // Sendet ein Paket; ist der Sendepuffer voll, kurz warten
  bool notify(const uint8_t *data, size_t len) {
    uint32_t start = millis();
    while (connected && req.conn == conn && millis() - start < 3000) {
      os_mbuf *om = ble_hs_mbuf_from_flat(data, len);
      if (om != nullptr) {
        int rc = ble_gatts_notify_custom(req.conn, tx->getHandle(), om);
        if (rc == 0) return true;
        if (rc != BLE_HS_ENOMEM && rc != BLE_HS_EBUSY) return false;
      }
      if (idle != nullptr) idle();
      delay(4);
    }
    return false;
  }

  bool findArg(const char *name, String &value) {
    int start = 0;
    while (start < (int)query.length()) {
      int end = query.indexOf('&', start);
      if (end < 0) end = query.length();
      int eq = query.indexOf('=', start);
      if (eq < 0 || eq > end) eq = end;

      if (query.substring(start, eq) == name) {
        value = eq < end ? urlDecode(query.substring(eq + 1, end)) : String("");
        return true;
      }
      start = end + 1;
    }
    return false;
  }

  static String urlDecode(const String &in) {
    String out;
    out.reserve(in.length());
    for (size_t i = 0; i < in.length(); i++) {
      if (in[i] == '%' && i + 2 < in.length()) {
        char hex[3] = {in[i + 1], in[i + 2], 0};
        out += (char)strtol(hex, nullptr, 16);
        i += 2;
      } else {
        out += in[i] == '+' ? ' ' : in[i];
      }
    }
    return out;
  }
};
