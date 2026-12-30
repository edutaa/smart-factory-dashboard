# Smart Factory Dashboard

Überwachung von CNC-Maschinen in Echtzeit. Ein Simulator sendet Maschinendaten per MQTT, ein Spring-Boot-Backend bewertet und speichert sie, ein React-Dashboard zeigt Zustand, Messwerte und Trends live an.

![Maschinenübersicht mit zwei Maschinen](docs/screenshots/dashboard-overview.png)

## Schnellstart

Voraussetzung ist Docker Desktop.

**1. Container bauen und starten**

```bash
docker compose up -d --build
```

**2. Maschinen anlegen** (einmalig, bei leerer Datenbank)

Das Backend nimmt nur Daten von Maschinen an, die in der Datenbank stehen. Der Simulator sendet für `CNC-01` und `CNC-02`.

PowerShell:

```powershell
"CNC-01", "CNC-02" | ForEach-Object { Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/machines -ContentType "application/json" -Body (@{ name = $_; location = "Halle 1"; status = "STOPPED" } | ConvertTo-Json) }
```

Bash:

```bash
for m in CNC-01 CNC-02; do
  curl -X POST http://localhost:8080/api/machines \
    -H "Content-Type: application/json" \
    -d "{\"name\":\"$m\",\"location\":\"Halle 1\",\"status\":\"STOPPED\"}"
done
```

**3. Dashboard öffnen:** <http://localhost:5173>

## Dashboard

Pro Maschine zeigt eine Zeile den Zustand, die aktuellen Messwerte und die Trends für Temperatur und Leistung. Die Trends laufen live mit und umfassen die letzten 1440 Messpunkte, das sind 2 Stunden. Mittelwert und Maximum beziehen sich auf die gesamte gespeicherte Historie.

![Einzelne Maschine im Zustand Warnung](docs/screenshots/machine-details.png)

Den Zustand berechnet das Backend. Die erste zutreffende Regel gilt:

| Bedingung | Status | Anzeige |
| --- | --- | --- |
| Fehlercode vorhanden | `ERROR` | Störung (rot) |
| Maschine läuft nicht | `STOPPED` | Halt (grau) |
| Temperatur ab 100 °C | `WARNING` | Warnung (gelb) |
| sonst | `RUNNING` | Betrieb |

Der Grenzwert steht an zwei Stellen, die übereinstimmen müssen: `MachineStatusEvaluator.java` im Backend und `limits.ts` im Frontend.

## Architektur

```mermaid
flowchart LR
    S[Simulator<br>Python] -->|MQTT| M[Mosquitto]
    M -->|MQTT| B[Backend<br>Spring Boot]
    B <-->|JPA| D[(PostgreSQL)]
    B -->|REST: Historie<br>WebSocket: Live-Daten| F[Dashboard<br>React]
```

| Ordner | Inhalt | Technik | Port |
| --- | --- | --- | --- |
| `frontend/` | Dashboard | React, TypeScript, Vite, Recharts | 5173 |
| `backend/` | Verarbeitung, REST, WebSocket | Java 21, Spring Boot | 8080 |
| `sensor-simulator/` | Maschinensimulation | Python 3.12 | – |
| `mosquitto/` | Konfiguration des MQTT-Brokers | Eclipse Mosquitto 2 | 1883 |
| – | Datenbank | PostgreSQL 17 | 5432 |

Die Zugangsdaten der Datenbank stehen in `docker-compose.yml`. Sie sind wie der MQTT-Zugang ohne Anmeldung nur für die lokale Entwicklung gedacht.

## Schnittstellen

### MQTT

Topic: `factory/machine/{name}/data`, alle 5 Sekunden je Maschine

```json
{
  "temperature": 85.4,
  "energyConsumption": 378,
  "running": true,
  "errorCode": null
}
```

### REST

| Methode | Pfad | Zweck |
| --- | --- | --- |
| GET, POST | `/api/machines` | Maschinen auflisten, anlegen |
| PUT, DELETE | `/api/machines/{id}` | Maschine ändern, löschen |
| GET, POST | `/api/sensors` | Alle Messwerte auflisten, Messwert anlegen |
| GET | `/api/sensors/machine/{id}` | Historie einer Maschine |
| GET | `/api/sensors/machine/{id}/latest` | Letzter Messwert einer Maschine |

### WebSocket

STOMP über `ws://localhost:8080/ws`, Topic `/topic/sensors`. Die Nachricht enthält die MQTT-Werte und zusätzlich `machineId`, `machine`, `timestamp` und `status`.

## Entwicklung

Einen Dienst nach Änderungen neu bauen (`frontend`, `backend` oder `simulator`):

```bash
docker compose up -d --build frontend
```

Logs verfolgen:

```bash
docker compose logs -f backend
```

MQTT-Nachrichten mitlesen:

```bash
docker compose exec mosquitto mosquitto_sub -t "factory/#" -v
```

## Fehlersuche

| Symptom | Ursache und Lösung |
| --- | --- |
| „Noch keine Sensordaten empfangen“ | Meist sind die Maschinen nicht angelegt, siehe Schnellstart Schritt 2. Im Backend-Log steht dann `Machine not found`. |
| „Keine Verbindung“ | Das Backend ist nicht erreichbar. `docker compose ps` und das Backend-Log prüfen. |
