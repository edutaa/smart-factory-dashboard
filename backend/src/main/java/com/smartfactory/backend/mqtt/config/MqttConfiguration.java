package com.smartfactory.backend.mqtt.config;

import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Konfiguration für die MQTT-Verbindung des Backends.
 *
 * Erstellt die Verbindungsoptionen für den MQTT Client,
 * der Sensordaten vom Mosquitto Broker empfängt.
 */
@Configuration
public class MqttConfiguration {

    /**
     * Erstellt die MQTT Verbindungsoptionen.
     *
     *
     * @return konfigurierte MQTT Verbindungseinstellungen
     */
    @Bean
    public MqttConnectOptions mqttConnectOptions() {

        MqttConnectOptions options = new MqttConnectOptions();


        /*
         * Adresse des MQTT Brokers.
         *
         * Docker Compose stellt Mosquitto unter diesem Namen
         * im gemeinsamen Netzwerk bereit.
         */
        options.setServerURIs(new String[]{
                "tcp://mosquitto:1883"
        });


        /*
         * Bei kurzzeitigen Verbindungsabbrüchen versucht
         * der Client automatisch erneut zu verbinden.
         */
        options.setAutomaticReconnect(true);


        /*
         * Nach einem Neustart wird keine alte MQTT Session
         * wiederhergestellt.
         *
         * Für Sensordaten ist eine frische Verbindung sinnvoll,
         * da immer aktuelle Werte verarbeitet werden sollen.
         */
        options.setCleanSession(true);


        return options;
    }
}