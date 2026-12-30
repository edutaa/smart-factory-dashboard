package com.smartfactory.backend.websocket;

import java.time.LocalDateTime;


/**
 * DTO für Echtzeit-Sensordaten, die über WebSocket
 * an das Frontend übertragen werden.
 *
 * Diese Klasse enthält nur die Daten, die das Dashboard
 * für die Live-Anzeige benötigt.
 *
 * Sie ist keine Datenbank-Entity, sondern ein reines
 * Nachrichtenformat zwischen Backend und React-Frontend.
 */
public class SensorUpdateMessage {


    /**
     * Name der Maschine.
     *
     * Wird verwendet, damit das Frontend
     * die Daten einer Maschine zuordnen kann.
     */
    private String machine;


    /**
     * Aktuelle Temperatur der Maschine.
     */
    private double temperature;


    /**
     * Aktueller Energieverbrauch der Maschine.
     */
    private double energyConsumption;


    /**
     * Zeitpunkt der Messung bzw. Übertragung.
     */
    private LocalDateTime timestamp;


    /**
     * Berechneter Maschinenstatus.
     *
     * Beispiele:
     * RUNNING
     * WARNING
     * ERROR
     * STOPPED
     */
    private String status;


    /**
     * Datenbank-ID der Maschine.
     */
    private Long machineId;


    /**
     * Gibt an, ob die Maschine aktuell läuft.
     */
    private boolean running;


    /**
     * Optionaler Fehlercode der Maschine.
     */
    private String errorCode;



    /**
     * Erstellt eine neue WebSocket-Nachricht.
     *
     * Diese Nachricht wird erzeugt, nachdem eine neue
     * MQTT-Sensormessung empfangen und verarbeitet wurde.
     */
    public SensorUpdateMessage(
            Long machineId,
            String machine,
            double temperature,
            double energyConsumption,
            LocalDateTime timestamp,
            String status,
            boolean running,
            String errorCode) {


        this.machineId = machineId;
        this.machine = machine;
        this.temperature = temperature;
        this.energyConsumption = energyConsumption;
        this.timestamp = timestamp;
        this.status = status;
        this.running = running;
        this.errorCode = errorCode;
    }



    public Long getMachineId() {

        return machineId;

    }


    public String getMachine() {

        return machine;

    }


    public double getTemperature() {

        return temperature;

    }


    public double getEnergyConsumption() {

        return energyConsumption;

    }


    public LocalDateTime getTimestamp() {

        return timestamp;

    }


    public String getStatus() {

        return status;

    }


    public boolean isRunning() {

        return running;

    }


    public void setRunning(boolean running) {

        this.running = running;

    }


    public String getErrorCode() {

        return errorCode;

    }


    public void setErrorCode(String errorCode) {

        this.errorCode = errorCode;

    }

}