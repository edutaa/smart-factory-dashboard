package com.smartfactory.backend.machine;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Repräsentiert eine Maschine in der Smart Factory.
 *
 * Diese Entität wird über JPA in der Datenbank gespeichert.
 */
@Entity
public class Machine {

    /**
     * Eindeutige ID der Maschine.
     * Wird automatisch von der Datenbank vergeben.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Anzeigename der Maschine
     * (z.B. CNC-01).
     */
    private String name;

    /**
     * Standort der Maschine innerhalb der Fabrik.
     */
    private String location;

    /**
     * Aktueller Status der Maschine
     * (z.B. NORMAL, WARNING oder CRITICAL).
     */
    private String status;

    /**
     * Standardkonstruktor für JPA.
     * Wird von Hibernate beim Laden aus der Datenbank benötigt.
     */
    public Machine() {
    }

    /**
     * Erstellt eine neue Maschine.
     *
     * @param name Name der Maschine
     * @param location Standort der Maschine
     * @param status Aktueller Status
     */
    public Machine(String name, String location, String status) {
        this.name = name;
        this.location = location;
        this.status = status;
    }

    /**
     * @return Datenbank-ID der Maschine
     */
    public Long getId() {
        return id;
    }

    /**
     * @return Name der Maschine
     */
    public String getName() {
        return name;
    }

    /**
     * @return Standort der Maschine
     */
    public String getLocation() {
        return location;
    }

    /**
     * @return Aktueller Maschinenstatus
     */
    public String getStatus() {
        return status;
    }

    /**
     * Setzt den Namen der Maschine.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Setzt den Standort der Maschine.
     */
    public void setLocation(String location) {
        this.location = location;
    }

    /**
     * Aktualisiert den Status der Maschine.
     */
    public void setStatus(String status) {
        this.status = status;
    }
}