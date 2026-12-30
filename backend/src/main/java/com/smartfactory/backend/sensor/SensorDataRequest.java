package com.smartfactory.backend.sensor;


/**
 * DTO (Data Transfer Object) für das Erstellen neuer Sensordaten über die REST API.
 *
 * Diese Klasse trennt die Datenübertragung vom eigentlichen Datenbankmodell
 * SensorData.
 *
 * Dadurch kann das Frontend nur die benötigten Werte senden,
 * ohne direkt eine Datenbank-Entity manipulieren zu müssen.
 */
public class SensorDataRequest {


    /**
     * Gemessene Temperatur der Maschine.
     */
    private double temperature;


    /**
     * Aktueller Energieverbrauch der Maschine.
     */
    private double energyConsumption;


    /**
     * ID der Maschine, zu der die Sensordaten gehören.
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



    public double getTemperature() {

        return temperature;

    }


    public double getEnergyConsumption() {

        return energyConsumption;

    }


    public Long getMachineId() {

        return machineId;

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