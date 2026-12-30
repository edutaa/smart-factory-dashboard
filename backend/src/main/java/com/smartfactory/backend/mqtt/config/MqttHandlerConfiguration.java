package com.smartfactory.backend.mqtt.config;

import com.smartfactory.backend.machine.Machine;
import com.smartfactory.backend.machine.MachineRepository;
import com.smartfactory.backend.machine.MachineStatusEvaluator;
import com.smartfactory.backend.sensor.SensorDataService;
import com.smartfactory.backend.sensor.dto.SensorMessage;

import java.time.LocalDateTime;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.endpoint.EventDrivenConsumer;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.messaging.MessageHandler;

import tools.jackson.databind.ObjectMapper;

import com.smartfactory.backend.websocket.WebSocketService;
import com.smartfactory.backend.websocket.SensorUpdateMessage;


/**
 * Verarbeitet eingehende MQTT Sensordaten.
 *
 * Der MQTT Broker liefert Nachrichten vom Format:
 *
 * factory/machine/{machineName}/data
 *
 * Beispiel:
 *
 * factory/machine/CNC-01/data
 *
 * Der Handler:
 *
 * 1. liest MQTT Nachricht
 * 2. extrahiert Maschineninformationen aus dem Topic
 * 3. wandelt JSON in Java Objekt um
 * 4. berechnet Maschinenstatus
 * 5. speichert Sensordaten
 * 6. sendet Live-Update über WebSocket an das Frontend
 */
@Configuration
public class MqttHandlerConfiguration {


        private final SensorDataService sensorDataService;

        private final ObjectMapper objectMapper;

        private final MachineRepository machineRepository;

        private final WebSocketService webSocketService;

        private final MachineStatusEvaluator statusEvaluator;


        public MqttHandlerConfiguration(
                        SensorDataService sensorDataService,
                        ObjectMapper objectMapper,
                        MachineRepository machineRepository,
                        WebSocketService webSocketService,
                        MachineStatusEvaluator statusEvaluator) {

                this.sensorDataService = sensorDataService;
                this.objectMapper = objectMapper;
                this.machineRepository = machineRepository;
                this.webSocketService = webSocketService;
                this.statusEvaluator = statusEvaluator;
        }


        /**
         * Erstellt den MessageHandler für eingehende MQTT Nachrichten.
         *
         * Jede Nachricht vom MQTT Broker wird hier verarbeitet.
         */
        @Bean
        public MessageHandler mqttMessageHandler() {


                return message -> {


                        try {


                                /*
                                 * MQTT Payload enthält die eigentlichen Sensordaten
                                 * als JSON String.
                                 *
                                 * Beispiel:
                                 *
                                 * {
                                 *   "temperature": 80,
                                 *   "energyConsumption": 350,
                                 *   "running": true
                                 * }
                                 */
                                String payload = message.getPayload().toString();



                                /*
                                 * Das MQTT Topic enthält Informationen über
                                 * die Maschine.
                                 *
                                 * Beispiel:
                                 *
                                 * factory/machine/CNC-01/data
                                 */
                                String topic = message.getHeaders()
                                                .get("mqtt_receivedTopic")
                                                .toString();



                                System.out.println(
                                                "MQTT Topic: " + topic);



                                /*
                                 * Maschinenname aus Topic extrahieren.
                                 */
                                String machineName = extractMachineName(topic);



                                System.out.println(
                                                "Machine: " + machineName);



                                /*
                                 * JSON Payload wird in ein Java DTO umgewandelt.
                                 */
                                SensorMessage sensor = objectMapper.readValue(
                                                payload,
                                                SensorMessage.class);



                                System.out.println(
                                                "Temperature: "
                                                                + sensor.getTemperature());

                                System.out.println(
                                                "Energy: "
                                                                + sensor.getEnergyConsumption());



                                /*
                                 * Maschine aus Datenbank laden.
                                 *
                                 * Sensordaten werden über die Maschinen-ID
                                 * miteinander verknüpft.
                                 */
                                Machine machine = machineRepository.findByName(machineName)
                                                .orElseThrow(() ->
                                                        new RuntimeException(
                                                                "Machine not found: "
                                                                        + machineName));



                                /*
                                 * Aus Sensordaten wird ein verständlicher
                                 * Maschinenstatus erzeugt.
                                 *
                                 * Beispiel:
                                 *
                                 * Temperatur > Grenzwert
                                 *      -> WARNING
                                 *
                                 * Fehlercode vorhanden
                                 *      -> ERROR
                                 */
                                String status = statusEvaluator.evaluate(

                                                sensor.getTemperature(),

                                                sensor.isRunning(),

                                                sensor.getErrorCode()

                                );



                                System.out.println(
                                                "Calculated status: "
                                                                + status);



                                /*
                                 * Speicherung der historischen Sensordaten
                                 * in PostgreSQL.
                                 */
                                sensorDataService.createSensorData(
                                                sensor.getTemperature(),
                                                sensor.getEnergyConsumption(),
                                                sensor.isRunning(),
                                                sensor.getErrorCode(),
                                                machine.getId());



                                /*
                                 * Live Nachricht für das React Frontend.
                                 *
                                 * Die Datenbank enthält die Historie,
                                 * WebSocket liefert die Echtzeitansicht.
                                 */
                                SensorUpdateMessage update =
                                                new SensorUpdateMessage(
                                                        machine.getId(),
                                                        machine.getName(),
                                                        sensor.getTemperature(),
                                                        sensor.getEnergyConsumption(),
                                                        LocalDateTime.now(),
                                                        status,
                                                        sensor.isRunning(),
                                                        sensor.getErrorCode());


                                webSocketService.sendSensorUpdate(update);



                                System.out.println(
                                                "Sensor data saved!");



                        } catch (Exception e) {


                                /*
                                 * Fehler beim Verarbeiten einer MQTT Nachricht
                                 * dürfen den Listener nicht stoppen.
                                 */
                                e.printStackTrace();

                        }

                };

        }



        /**
         * Verbindet den MQTT Input Channel mit dem MessageHandler.
         *
         * Spring Integration ruft den Handler automatisch auf,
         * sobald eine MQTT Nachricht eingeht.
         */
        @Bean
        public EventDrivenConsumer mqttConsumer(
                        DirectChannel mqttInputChannel,
                        MessageHandler mqttMessageHandler) {


                return new EventDrivenConsumer(
                                mqttInputChannel,
                                mqttMessageHandler);

        }



        /**
         * Extrahiert den Maschinennamen aus dem MQTT Topic.
         *
         * Erwartetes Format:
         *
         * factory/machine/{machineName}/data
         *
         * Beispiel:
         *
         * factory/machine/CNC-01/data
         *
         * Ergebnis:
         *
         * CNC-01
         */
        private String extractMachineName(String topic) {


                String[] parts = topic.split("/");



                if (parts.length < 4) {


                        throw new IllegalArgumentException(
                                        "Invalid MQTT topic: " + topic);

                }


                return parts[2];

        }

}