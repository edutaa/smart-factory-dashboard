package com.smartfactory.backend.sensor;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;


/**
 * Repository für den Zugriff auf gespeicherte Sensordaten.
 *
 * Spring Data JPA erstellt die SQL-Abfragen automatisch
 * anhand der Methodennamen.
 */
public interface SensorDataRepository 
        extends JpaRepository<SensorData, Long> {


    /**
     * Liefert alle Sensordaten einer bestimmten Maschine.
     *
     * Wird verwendet, wenn im Frontend z.B.
     * der historische Temperaturverlauf einer Maschine
     * angezeigt werden soll.
     *
     * @param machineId ID der Maschine
     * @return Liste aller Messwerte dieser Maschine
     */
    List<SensorData> findByMachineId(Long machineId);


    /**
     * Liefert den aktuellsten Messwert einer Maschine.
     *
     * Die Sortierung erfolgt über den Zeitstempel absteigend,
     * sodass der neueste Eintrag zuerst gefunden wird.
     *
     * Wird verwendet, um den aktuellen Zustand einer Maschine
     * schnell abzurufen.
     *
     * @param machineId ID der Maschine
     * @return letzter Sensordatensatz oder leer, falls keiner existiert
     */
    Optional<SensorData> 
    findTopByMachineIdOrderByTimestampDesc(Long machineId);

}