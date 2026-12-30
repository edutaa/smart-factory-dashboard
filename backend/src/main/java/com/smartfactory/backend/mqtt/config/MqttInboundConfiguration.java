package com.smartfactory.backend.mqtt.config;

import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.support.DefaultPahoMessageConverter;
import org.springframework.messaging.MessageChannel;


/**
 * Konfiguration des MQTT-Eingangs für die Kommunikation
 * zwischen dem MQTT-Broker (Mosquitto) und dem Backend.
 *
 * Das Backend verbindet sich mit dem MQTT-Broker,
 * abonniert Sensordaten der Maschinen und leitet
 * eingehende Nachrichten an den MQTT-Handler weiter.
 */
@Configuration
public class MqttInboundConfiguration {


    /**
     * Erstellt die MQTT Client Factory.
     *
     * Die Factory verwendet die Verbindungseinstellungen
     * aus MqttConnectOptions und erzeugt MQTT-Clients,
     * die sich mit dem Broker verbinden können.
     *
     * @param mqttConnectOptions MQTT-Verbindungskonfiguration
     * @return konfigurierte MQTT Client Factory
     */
    @Bean
    public DefaultMqttPahoClientFactory mqttClientFactory(
            MqttConnectOptions mqttConnectOptions) {


        DefaultMqttPahoClientFactory factory =
                new DefaultMqttPahoClientFactory();


        // Übergibt die Broker-Adresse,
        // Reconnect-Einstellungen usw.
        // an den MQTT Client.
        factory.setConnectionOptions(mqttConnectOptions);


        return factory;
    }



    /**
     * Erstellt den MQTT Message Adapter.
     *
     * Dieser Adapter stellt die Verbindung zum Broker her
     * und hört auf definierte MQTT Topics.
     *
     * Eingehende Nachrichten werden anschließend
     * an den Spring Integration MessageChannel weitergeleitet.
     *
     * @param factory MQTT Client Factory
     * @param mqttInputChannel interner Kanal für eingehende Nachrichten
     * @return MQTT Message Adapter
     */
    @Bean
    public MqttPahoMessageDrivenChannelAdapter mqttInbound(
            DefaultMqttPahoClientFactory factory,
            MessageChannel mqttInputChannel) {



        /*
         * MQTT Client für das Backend erstellen.
         *
         * Der Clientname erscheint später im Mosquitto-Log.
         *
         * Das Topic:
         *
         * factory/machine/+/data
         *
         * bedeutet:
         *
         * factory/machine/CNC-01/data
         * factory/machine/CNC-02/data
         *
         * werden beide empfangen.
         *
         * Das '+' ist ein MQTT Wildcard-Level
         * und steht für beliebige Maschinennamen.
         */
        MqttPahoMessageDrivenChannelAdapter adapter =
                new MqttPahoMessageDrivenChannelAdapter(
                        "smartfactory-backend",
                        factory,
                        "factory/machine/+/data"
                );



        /*
         * Maximale Wartezeit für MQTT-Kommunikation.
         *
         * Falls der Broker nicht antwortet,
         * wird nach dieser Zeit ein Timeout ausgelöst.
         */
        adapter.setCompletionTimeout(5000);



        /*
         * Standard-Konverter für MQTT Nachrichten.
         *
         * MQTT Payloads kommen als Byte/String an.
         * Der Converter macht daraus Spring Messages,
         * die im Handler verarbeitet werden können.
         */
        adapter.setConverter(
                new DefaultPahoMessageConverter()
        );



        /*
         * Weiterleitung der empfangenen MQTT Nachrichten
         * an den internen Spring MessageChannel.
         *
         * Der eigentliche Verarbeitungs-Code befindet sich
         * in MqttHandlerConfiguration.
         */
        adapter.setOutputChannel(mqttInputChannel);



        return adapter;
    }

}