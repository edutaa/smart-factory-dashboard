package com.smartfactory.backend.sensor;

import com.smartfactory.backend.machine.Machine;
import com.smartfactory.backend.machine.MachineRepository;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * Service-Klasse für die Verarbeitung von Sensordaten.
 *
 * Der Service bildet die Verbindung zwischen Controller/MQTT-Verarbeitung
 * und der Datenbank.
 *
 * Aufgaben:
 * - Sensordaten speichern
 * - Sensordaten abrufen
 * - Sensordaten einer Maschine zuordnen
 */
@Service
public class SensorDataService {


        /*
         * Repository für den Zugriff auf Sensordaten.
         */
        private final SensorDataRepository sensorDataRepository;


        /*
         * Repository zum Laden der zugehörigen Maschine.
         *
         * Sensordaten können nur gespeichert werden,
         * wenn eine gültige Maschine existiert.
         */
        private final MachineRepository machineRepository;



        /**
         * Konstruktor-Injection der benötigten Repositories.
         *
         * Spring stellt die Abhängigkeiten automatisch bereit.
         */
        public SensorDataService(
                        SensorDataRepository sensorDataRepository,
                        MachineRepository machineRepository) {

                this.sensorDataRepository = sensorDataRepository;
                this.machineRepository = machineRepository;
        }



        /**
         * Liefert alle gespeicherten Sensormessungen.
         *
         * Wird beispielsweise für Übersichten
         * oder historische Auswertungen verwendet.
         */
        public List<SensorData> getAllSensorData() {

                return sensorDataRepository.findAll();

        }



        /**
         * Erstellt und speichert einen neuen Sensordatensatz.
         *
         * Ablauf:
         * 1. Zugehörige Maschine aus der Datenbank laden
         * 2. Neue SensorData Entity erstellen
         * 3. Datensatz speichern
         *
         * Diese Methode wird sowohl von der REST API
         * als auch vom MQTT Handler verwendet.
         *
         * @param temperature aktuelle Temperatur
         * @param energyConsumption aktueller Energieverbrauch
         * @param running Maschinenstatus
         * @param errorCode optionaler Fehlercode
         * @param machineId zugehörige Maschine
         */
        public SensorData createSensorData(
                        double temperature,
                        double energyConsumption,
                        boolean running,
                        String errorCode,
                        Long machineId) {


                // Maschine anhand der ID laden
                Machine machine = machineRepository.findById(machineId)

                                .orElseThrow(() -> new RuntimeException(
                                                "Machine not found"));



                // Neue Sensormessung mit Maschinenreferenz erstellen
                SensorData data = new SensorData(
                                temperature,
                                energyConsumption,
                                running,
                                errorCode,
                                machine);



                // Speichern in PostgreSQL
                return sensorDataRepository.save(data);

        }




        /**
         * Liefert alle Messwerte einer bestimmten Maschine.
         *
         * Wird beispielsweise für Diagramme im Dashboard genutzt.
         *
         * @param machineId ID der Maschine
         */
        public List<SensorData> getSensorDataByMachine(Long machineId) {

                return sensorDataRepository.findByMachineId(machineId);

        }




        /**
         * Liefert den aktuellsten Messwert einer Maschine.
         *
         * Wird benötigt, um beim Öffnen des Dashboards
         * den aktuellen Zustand einer Maschine anzuzeigen.
         *
         * @param machineId ID der Maschine
         */
        public SensorData getLatestSensorData(Long machineId) {


                return sensorDataRepository
                                .findTopByMachineIdOrderByTimestampDesc(machineId)

                                .orElseThrow(() -> new RuntimeException(
                                                "No sensor data found for machine"));

        }

}