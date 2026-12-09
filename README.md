# Flood Monitor REST

Spring-Boot-Anwendung, die Messwerte von Hochwasser-Messstationen simuliert und über eine REST-Schnittstelle als JSON oder XML bereitstellt. Ein Webclient zeigt die Daten an.

## Starten

```powershell
.\gradlew.bat bootRun
```

- Webclient: http://localhost:8080/
- Swagger UI: http://localhost:8080/swagger-ui/index.html

Konfiguration in `application.properties`: `simulation.interval=10000` (ms), `simulation.enabled=true`

## Architektur

- **model** – Station, Location, Measurement, WarningLevel, StationStatus, Alert, Statistics
- **repository** – speichert Stationen und Messungen im Arbeitsspeicher
- **service** – Logik, Simulation, Warnstufenberechnung
- **controller** – REST-Endpunkte
- **exception** – zentrale Fehlerbehandlung
- **static** – Webclient (HTML, CSS, jQuery)

## Datenmodell

- **Station:** id, name, river, location (latitude, longitude), normalWaterLevel, warningWaterLevel, criticalWaterLevel, isActive, status
- **Measurement:** stationId, timestamp, waterLevel, flowRate, rainfall, temperature, batteryLevel, status, warningLevel

Stationen: ST-001 Wien (Donau), ST-002 Linz (Donau), ST-003 Salzburg (Salzach), ST-004 Innsbruck (Inn, inaktiv)

## Simulationsregeln

- Jede neue Messung baut auf der vorherigen auf.
- Regen über 5 mm/h erhöht den Wasserstand, darunter sinkt er langsam Richtung Normalwert.
- Durchflussmenge ≈ Wasserstand × 2,5.
- Wasserstand nie negativ, Akku zwischen 0 und 100 %.
- Akku unter 10 % → MAINTENANCE, danach Akku getauscht → ONLINE.
- Inaktive Stationen bekommen keine Messungen.

## Warnstufe

| Bedingung | Warnstufe |
|---|---|
| Wasserstand < Warnwert | NORMAL |
| Wasserstand ≥ Warnwert | WARNING |
| Wasserstand ≥ kritischer Wert | CRITICAL |
| keine Messung | UNKNOWN |

## Endpunkte

| Endpunkt | Filter |
|---|---|
| `GET /api/v1/stations` | river, isActive, warningLevel |
| `GET /api/v1/stations/{id}` | |
| `GET /api/v1/stations/{id}/measurements/latest` | |
| `GET /api/v1/stations/{id}/measurements` | from, to, limit, warningLevel |
| `GET /api/v1/stations/{id}/statistics` | from, to |
| `GET /api/v1/alerts` | warningLevel, river |

Format über den `Accept`-Header: `application/json` (Standard) oder `application/xml`. Andere Formate → 406.

## Beispiele

```
curl -H "Accept: application/json" http://localhost:8080/api/v1/stations/ST-001/measurements/latest
```

```json
{"stationId":"ST-001","timestamp":"2026-12-04T14:47:16Z","waterLevel":239.9,"flowRate":588.3,"rainfall":4.0,"temperature":11.2,"batteryLevel":96,"status":"ONLINE","warningLevel":"NORMAL"}
```

```
curl -H "Accept: application/xml" http://localhost:8080/api/v1/stations/ST-001/measurements/latest
```

```xml
<measurement><stationId>ST-001</stationId><timestamp>2026-12-04T14:47:16Z</timestamp><waterLevel>239.9</waterLevel><flowRate>588.3</flowRate><rainfall>4.0</rainfall><temperature>11.2</temperature><batteryLevel>96</batteryLevel><status>ONLINE</status><warningLevel>NORMAL</warningLevel></measurement>
```
## Screenshots (JSON und XML)

**JSON – Wien Reichsbrücke (Donau)**

<img width="945" height="554" alt="Webclient mit JSON" src="https://github.com/user-attachments/assets/4816dfce-bab5-45c6-b937-dcbf82341b6e" />

**XML – Linz (Donau)**

<img width="945" height="527" alt="Webclient mit XML" src="https://github.com/user-attachments/assets/ec890957-ebd0-4ecd-b2f8-4ed97fc0106a" />

**(Hier auch z.B. ein Screeenshot mir dem Zustand "CRITICAL"**

<img width="1862" height="963" alt="grafik" src="https://github.com/user-attachments/assets/eaf4c4cf-c08f-4580-89a5-c371ce9cf665" />

<img width="1917" height="907" alt="grafik" src="https://github.com/user-attachments/assets/877aee0f-7dbb-46a8-9692-e64eded2e832" />

<img width="1450" height="151" alt="grafik" src="https://github.com/user-attachments/assets/e6582628-e107-4e17-9139-eae351675138" />

<img width="1456" height="213" alt="grafik" src="https://github.com/user-attachments/assets/3b8ba139-f59c-43c6-a3a8-662c24b86f3e" />

<img width="1440" height="217" alt="grafik" src="https://github.com/user-attachments/assets/f813c75a-ef84-4842-83a9-7cb4cf0133f2" />

<img width="1917" height="382" alt="grafik" src="https://github.com/user-attachments/assets/44d9caf3-097e-4bf1-8c45-5a433c5ea215" />

## DOKU
[Fragestellungen und Reflexion](docs/Fragestellungen-Reflexion.pdf)
