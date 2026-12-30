package com.smartfactory.backend.sensor;

import org.springframework.web.bind.annotation.*;

import java.util.List;


/**
 * REST Controller für den Zugriff auf Sensordaten.
 *
 * Stellt Endpunkte bereit, um Sensordaten abzurufen
 * und neue Sensormessungen manuell einzufügen.
 *
 * Die Daten werden normalerweise über MQTT empfangen,
 * können aber zusätzlich über die REST-Schnittstelle verwaltet werden.
 */
@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/sensors")
public class SensorDataController {


    /*
     * Service-Schicht für die Verarbeitung
     * und Speicherung von Sensordaten.
     */
    private final SensorDataService sensorDataService;


    /*
     * Konstruktor-Injection von Spring.
     *
     * Der SensorDataService wird automatisch
     * von Spring bereitgestellt.
     */
    public SensorDataController(
            SensorDataService sensorDataService) {

        this.sensorDataService = sensorDataService;
    }


    /**
     * Liefert alle gespeicherten Sensormessungen.
     *
     * GET /api/sensors
     *
     * Wird verwendet, um eine komplette Historie
     * aller Sensordaten abzurufen.
     */
    @GetMapping
    public List<SensorData> getAllSensors() {

        return sensorDataService.getAllSensorData();

    }


    /**
     * Erstellt einen neuen Sensordatensatz.
     *
     * POST /api/sensors
     *
     * Dieser Endpunkt erwartet ein SensorDataRequest Objekt,
     * damit keine vollständige Entity aus dem Frontend
     * übergeben werden muss.
     *
     * Die eigentliche Erstellung übernimmt der Service.
     */
    @PostMapping
    public SensorData createSensor(
            @RequestBody SensorDataRequest request) {


        return sensorDataService.createSensorData(

                request.getTemperature(),

                request.getEnergyConsumption(),

                request.isRunning(),

                request.getErrorCode(),

                request.getMachineId()

        );

    }


    /**
     * Liefert alle Sensordaten einer bestimmten Maschine.
     *
     * GET /api/sensors/machine/{machineId}
     *
     * Beispiel:
     * /api/sensors/machine/1
     *
     * Wird verwendet, um Messwerte einer Maschine
     * für Diagramme oder Auswertungen abzurufen.
     */
    @GetMapping("/machine/{machineId}")
    public List<SensorData> getSensorDataByMachine(
            @PathVariable Long machineId) {


        return sensorDataService.getSensorDataByMachine(machineId);

    }


    /**
     * Liefert den aktuellsten Messwert einer Maschine.
     *
     * GET /api/sensors/machine/{machineId}/latest
     *
     * Wird beispielsweise verwendet,
     * um die aktuelle Anzeige im Dashboard
     * zu initialisieren.
     */
    @GetMapping("/machine/{machineId}/latest")
    public SensorData getLatestSensorData(
            @PathVariable Long machineId) {


        return sensorDataService.getLatestSensorData(machineId);

    }
}