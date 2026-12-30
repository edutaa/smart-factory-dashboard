package com.smartfactory.backend.sensor;

import com.smartfactory.backend.machine.Machine;
import jakarta.persistence.*;

import java.time.LocalDateTime;


/**
 * Entity-Klasse für die Speicherung von Sensormesswerten einer Maschine.
 *
 * Jeder Datensatz repräsentiert einen Messzeitpunkt einer Maschine
 * und wird in der Datenbank gespeichert.
 *
 * Die Sensordaten werden über MQTT empfangen und anschließend
 * mit der zugehörigen Maschine verknüpft gespeichert.
 */
@Entity
public class SensorData {


    /**
     * Eindeutige ID des Sensordatensatzes.
     *
     * Wird automatisch von der Datenbank generiert.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    /**
     * Aktuelle Temperatur der Maschine zum Messzeitpunkt.
     */
    private double temperature;


    /**
     * Aktueller Energieverbrauch der Maschine.
     */
    private double energyConsumption;


    /**
     * Gibt an, ob die Maschine zum Messzeitpunkt läuft.
     */
    private boolean running;


    /**
     * Fehlercode der Maschine.
     *
     * Ist kein Fehler vorhanden, bleibt der Wert null.
     */
    private String errorCode;


    /**
     * Zeitpunkt, an dem die Sensormessung erstellt wurde.
     */
    private LocalDateTime timestamp;


    /**
     * Maschine, zu der diese Sensormessung gehört.
     *
     * Viele Sensormessungen können zu einer Maschine gehören.
     *
     * Beispiel:
     * CNC-01
     *  |
     *  +-- SensorData 10:00
     *  +-- SensorData 10:05
     *  +-- SensorData 10:10
     */
    @ManyToOne
    @JoinColumn(name = "machine_id")
    private Machine machine;



    /**
     * Standard-Konstruktor für JPA.
     *
     * Wird von Hibernate benötigt, um Objekte aus der Datenbank
     * erzeugen zu können.
     */
    public SensorData() {
    }



    /**
     * Erstellt einen neuen Sensordatensatz.
     *
     * Der Zeitpunkt der Messung wird automatisch gesetzt.
     */
    public SensorData(
            double temperature,
            double energyConsumption,
            boolean running,
            String errorCode,
            Machine machine) {


        this.temperature = temperature;

        this.energyConsumption = energyConsumption;

        this.running = running;

        this.errorCode = errorCode;

        this.machine = machine;


        // Zeitpunkt der Speicherung setzen
        this.timestamp = LocalDateTime.now();

    }



    public Long getId() {
        return id;
    }



    public double getTemperature() {
        return temperature;
    }


    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }



    public double getEnergyConsumption() {
        return energyConsumption;
    }


    public void setEnergyConsumption(double energyConsumption) {
        this.energyConsumption = energyConsumption;
    }



    public LocalDateTime getTimestamp() {
        return timestamp;
    }


    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }



    public Machine getMachine() {
        return machine;
    }


    public void setMachine(Machine machine) {
        this.machine = machine;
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