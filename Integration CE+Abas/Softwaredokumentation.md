# Benutzerhandbuch  
## Schnittstellenanwendung im REST Paradigma – ChannelEngine ↔ Abas ERP

## 1. Einleitung

Diese Schnittstellenanwendung ermöglicht die automatisierte, bidirektionale Kommunikation zwischen dem ERP-System *Abas* und dem Integrationsdienst *ChannelEngine* im REST Paradigma.
Ziel ist der Austausch von Bestellungen, Auftragsbestätigungen und Versandinformationen ohne Medienbruch via JSON über HTTPS (TLS 1.3).

---

## 2. Systemvoraussetzungen

### Hardware
- Linux Server mit Internetanbindung
- Zugriff auf SFTP ist nicht erforderlich

### Software
- Abas ERP-System (RHEL-kompatibel)
- ChannelEngine Integrationsystem mit REST Anbindung
- Python 3.x
- Shell
- Postman (für API-Tests)
- IDE (Empfehlung: Visual Code)
- Module: `requests`, `json`, `pathlib`, `configobj`, `requests_toolbelt`, `smtplib`, `email`, `shutil`, `sys`, `os`, `time`, `datetime`, `csv`

---

## 3. Konfiguration

### config.ini – Beispiel
```ini
[directories]
x.edp.ce = Z:\...\CE_Abas\sandbox\ORDERS\X.EDP.CE\
pulls = Z:\...\CE_Abas\sandbox\DESADV\
archiv = Z:\...\CE_Abas\sandbox\DESADV\Archiv\
logs_import = Z:\...\CE_Abas\sandbox\ORDERS\Logs\
logs_feedback = Z:\...\CE_Abas\sandbox\DESADV\Logs\

[import]
merchant_order_no = O-XXXXX

[request_handling]
retries = 4
timeout_request = 4.0
timeout_response = 4.0

[CE_REST]
host = <URL>
apikey = <API-Key>

[SMTP]
toggle = off
smtp_server = <DOMAINE>
smtp_port = 587
sender_email = <SENDER>
sender_password = ""
recipient_import = <EMPFAENGER>
recipient_feedback = <EMPFAENGER>
cc_import = <EMPFAENGER>
cc_feedback = <EMPFAENGER>
```

---

## 4. Nutzung der Schnittstelle

### 4.1. Abruf neuer Bestellungen
- **Methode**: `GET`
- **URL**: `/orders`
- **Prozess**:
  - Paginierung (100 Bestellungen pro Seite)
  - Initialisierung der Schleifen bis Terminierung je Seite
  - JSON-Parsing und Order-Mapping

### 4.2. Acknowledge einer Bestellung
- **Methode**: `POST`
- **URL**: `/orders/acknowledge`
- **Ziel**: Setzt Bestellstatus auf `IN PROGRESS`

### 4.3. Versandinformationen senden
- **Methode**: `POST`
- **URL**: `/shipments`
- **Payload**: Lieferscheinnummer, Tracking-URL, Spedition etc.
- **Format**: JSON (unterscheidet Single vs. Multiple Positionen)

---

## 5. Steuerung & Automatisierung

### Batch-Steuerung
- Zwei Batch-Jobs (Import und Versandfeedback)
- Ausführung über die Shell
- Taktung via `cron`:
  - Import: z. B. stündlich
  - Versandfeedback: Xx täglich um XX:XX, XX:XX, XX:XX, XX:XX Uhr etc. 

---

## 6. Fehlerbehandlung

### Statuscodes
- `200 OK`: Erfolgreich
- `404 Not Found`: Ressource nicht gefunden
- `409 Conflict`: Duplikat der Bestellnummer
- `500 Internal Server Error`: Fehler auf API-Server seitens CE

### Retries & Logging
- 4 Sek. Toleranz für Anfrage wie Rückmeldung (konfigurierbar)
- 4 Wiederholungsversuche bei Timeouts bis Terminierung (konfigurierbar)
- Detaillierte Fehlerlogs unter `/Logs/`
- Fehlerbehandlung auf Basis `response.status_code` und JSON-Feld `Message`

---

## 7. Sicherheit

- Verschlüsselung via **TLS 1.3**
- JSON-Kommunikation über HTTPS
- Keine Speicherung sensibler Daten in Klartext
- `requests`-Modul verwendet Python-integriertes SSL/TLS

---

## 8. Monitoring & Protokollierung

### Log-Einträge enthalten
- Timestamp
- Methode (GET/POST/…)
- URL
- Antwortcode
- Antwortzeit
- JSON Payload
- Fehlernachrichten (bei Bedarf)

---

## 9. Erweiterbarkeit

Die Anwendung kann bei Bedarf erweitert werden:
- Weitere Stufen im Filter
- Automatisierungsprozess auf sämtliche Rückmeldungen im Message-Key über PUT/DELETE Methoden
- Rückverarbeitung von Retouren
- Erweiterte Statuscodes und API-Versionierung

---

## 10. Anhang

### API-Dokumentation
- [ChannelEngine Channel API](https://demo.channelengine.net/api/swagger/index.html?urls.primaryName=ChannelEngine+Channel+API)
- [ChannelEngine Merchant API](https://demo.channelengine.net/api/swagger/index.html)

### Beispielhafte JSON-Order
```json
{
  "MerchantOrderNo": "O-XXXXX",
  "BillingAddress": { ... },
  "ShippingAddress": { ... },
  "Lines": [
    {
      "Description": "Produkt A",
      "Quantity": 2,
      "Price": 29.99
    }
  ]
}

```