package com.smartfactory.backend.websocket;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;


/**
 * Service für die Übertragung von Echtzeitdaten
 * über WebSocket an verbundene Clients.
 *
 * Der Service kapselt die Kommunikation mit dem
 * Spring STOMP Message Broker.
 *
 * Dadurch muss die MQTT-Verarbeitung nicht direkt
 * mit der WebSocket-Technik gekoppelt sein.
 */
@Service
public class WebSocketService {


    /**
     * Spring-Komponente zum Senden von Nachrichten
     * an STOMP Topics.
     */
    private final SimpMessagingTemplate messagingTemplate;



    /**
     * Konstruktor-Injection des Messaging-Templates.
     */
    public WebSocketService(
            SimpMessagingTemplate messagingTemplate) {

        this.messagingTemplate = messagingTemplate;

    }



    /**
     * Sendet ein neues Maschinen-Update an alle
     * verbundenen Dashboard-Clients.
     *
     * Ablauf:
     *
     * MQTT Nachricht
     *       |
     *       v
     * MqttHandlerConfiguration
     *       |
     *       v
     * SensorUpdateMessage
     *       |
     *       v
     * WebSocketService
     *       |
     *       v
     * /topic/sensors
     *
     *
     * React Clients, die dieses Topic abonniert haben,
     * erhalten die Daten sofort ohne Polling.
     *
     * @param data aktuelle Sensordaten der Maschine
     */
    public void sendSensorUpdate(
            SensorUpdateMessage data) {


        messagingTemplate.convertAndSend(

                /*
                 * STOMP Topic, auf das sich
                 * Frontend-Clients abonnieren.
                 */
                "/topic/sensors",

                data);

    }

}