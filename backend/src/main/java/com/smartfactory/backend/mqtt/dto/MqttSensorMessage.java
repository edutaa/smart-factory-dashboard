package com.smartfactory.backend.mqtt.dto;

/**
 * Datenobjekt (DTO) für eingehende MQTT-Sensordaten.
 *
 * Diese Klasse repräsentiert die Struktur einer MQTT-Nachricht,
 * die vom Simulator oder einer realen Maschine gesendet wird.
 *
 * Beispiel einer MQTT-Payload:
 *
 * {
 *   "machineId": 1,
 *   "temperature": 75.5,
 *   "energyConsumption": 363
 * }
 *
 * Das DTO dient dazu, die JSON-Daten aus MQTT-Nachrichten
 * in ein Java-Objekt umzuwandeln.
 */
public class MqttSensorMessage {


    /**
     * ID der Maschine, von der die Sensordaten stammen.
     *
     * Wird verwendet, um die Daten einer bestimmten Maschine
     * in der Datenbank zuzuordnen.
     */
    private Long machineId;


    /**
     * Aktuelle Temperatur der Maschine.
     *
     * Einheit: Grad Celsius
     */
    private double temperature;


    /**
     * Aktueller Energieverbrauch der Maschine.
     *
     * Einheit abhängig vom verwendeten Messsystem
     * (im Simulator beispielhaft berechnet).
     */
    private double energyConsumption;



    /**
     * Leerer Konstruktor für die JSON-Deserialisierung.
     *
     * Spring/Jackson benötigt einen Default-Konstruktor,
     * um eingehende MQTT-Nachrichten automatisch in dieses
     * Objekt umzuwandeln.
     */
    public MqttSensorMessage() {
    }



    /**
     * Gibt die Maschinen-ID zurück.
     *
     * @return ID der Maschine
     */
    public Long getMachineId() {
        return machineId;
    }



    /**
     * Setzt die Maschinen-ID.
     *
     * @param machineId eindeutige ID der Maschine
     */
    public void setMachineId(Long machineId) {
        this.machineId = machineId;
    }



    /**
     * Gibt die aktuelle Temperatur zurück.
     *
     * @return Temperatur in Grad Celsius
     */
    public double getTemperature() {
        return temperature;
    }



    /**
     * Setzt die aktuelle Temperatur.
     *
     * @param temperature Temperaturwert der Maschine
     */
    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }



    /**
     * Gibt den aktuellen Energieverbrauch zurück.
     *
     * @return Energieverbrauch
     */
    public double getEnergyConsumption() {
        return energyConsumption;
    }



    /**
     * Setzt den Energieverbrauch.
     *
     * @param energyConsumption gemessener Energieverbrauch
     */
    public void setEnergyConsumption(double energyConsumption) {
        this.energyConsumption = energyConsumption;
    }
}