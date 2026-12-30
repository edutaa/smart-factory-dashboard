package com.smartfactory.backend.machine;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * JPA Repository für den Zugriff auf die Machine-Entität.
 *
 * Stellt Standardoperationen wie Speichern, Aktualisieren,
 * Löschen und Suchen über JpaRepository bereit.
 */
public interface MachineRepository
        extends JpaRepository<Machine, Long> {

    /**
     * Sucht eine Maschine anhand ihres Namens.
     *
     * Diese Methode wird unter anderem vom MQTT-Handler
     * verwendet, um eingehende Sensordaten der richtigen
     * Maschine zuzuordnen.
     *
     * @param name Name der Maschine (z.B. CNC-01)
     * @return Optional mit der gefundenen Maschine
     */
    Optional<Machine> findByName(String name);

}