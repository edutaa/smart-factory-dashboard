package com.smartfactory.backend.machine;

import org.springframework.stereotype.Component;

/**
 * Bewertet den aktuellen Zustand einer Maschine anhand
 * der empfangenen Sensordaten.
 *
 * Die Klasse enthält die Geschäftslogik zur Bestimmung
 * des Maschinenstatus und wird vom MQTT-Handler verwendet,
 * bevor Sensordaten an Frontend und Datenbank weitergegeben werden.
 */
@Component
public class MachineStatusEvaluator {


    /**
     * Ermittelt den aktuellen Maschinenstatus.
     *
     * Die Statusbewertung erfolgt nach Priorität:
     *
     * 1. Fehlerzustand der Maschine
     * 2. Maschine gestoppt
     * 3. Temperatur außerhalb des Normalbereichs
     * 4. Maschine läuft normal
     *
     * @param temperature aktuelle Maschinentemperatur
     * @param running gibt an, ob die Maschine aktiv läuft
     * @param errorCode optionaler Fehlercode der Maschine
     * @return berechneter Status
     */
    public String evaluate(
            double temperature,
            boolean running,
            String errorCode) {


        /*
         * Fehlerzustände haben höchste Priorität.
         *
         * Auch wenn die Maschine laut Sensor noch läuft,
         * wird ein vorhandener Fehler als kritischer Zustand
         * behandelt.
         */
        if (errorCode != null
                && !errorCode.isBlank()) {

            return "ERROR";
        }


        /*
         * Maschine ist nicht aktiv.
         */
        if (!running) {

            return "STOPPED";

        }


        /*
         * Temperaturgrenze für Warnzustand.
         *
         * In einer realen Anlage würde dieser Grenzwert
         * vermutlich aus einer Konfiguration oder SPS kommen.
         */
        if (temperature >= 100) {

            return "WARNING";

        }


        /*
         * Standardzustand:
         * Maschine läuft innerhalb der erwarteten Parameter.
         */
        return "RUNNING";

    }

}