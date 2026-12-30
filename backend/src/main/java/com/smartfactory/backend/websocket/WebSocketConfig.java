package com.smartfactory.backend.websocket;


import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;


/**
 * Konfiguration für die WebSocket-Kommunikation.
 *
 * Das Backend verwendet STOMP über WebSocket,
 * um Sensordaten in Echtzeit an verbundene Clients
 * (z.B. das React Dashboard) zu senden.
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig 
        implements WebSocketMessageBrokerConfigurer {



    /**
     * Konfiguriert den internen Nachrichtenbroker.
     *
     * Der Simple Broker verteilt Nachrichten an alle
     * Clients, die ein entsprechendes Topic abonniert haben.
     *
     * Beispiel:
     *
     * Backend sendet:
     * /topic/sensors
     *
     * React Client empfängt:
     * subscribe("/topic/sensors")
     */
    @Override
    public void configureMessageBroker(
            MessageBrokerRegistry registry) {


        // Aktiviert den eingebauten Spring Message Broker
        // für alle Topics unterhalb von /topic
        registry.enableSimpleBroker("/topic");


        // Prefix für Nachrichten, die vom Client
        // zum Backend gesendet werden.
        //
        // Aktuell nutzt das Projekt hauptsächlich
        // Backend -> Frontend Kommunikation.
        registry.setApplicationDestinationPrefixes("/app");

    }




    /**
     * Registriert den WebSocket-Endpunkt.
     *
     * React verbindet sich über diesen Pfad:
     *
     * ws://localhost:8080/ws
     *
     * Danach wird die STOMP-Verbindung aufgebaut.
     */
    @Override
    public void registerStompEndpoints(
            StompEndpointRegistry registry) {


        registry.addEndpoint("/ws")

                /*
                 * Erlaubt Verbindungen von beliebigen Origins.
                 *
                 * Für Entwicklung praktisch,
                 * für Produktion sollte hier nur die
                 * tatsächliche Frontend-Adresse erlaubt werden.
                 */
                .setAllowedOriginPatterns("*");

    }

}