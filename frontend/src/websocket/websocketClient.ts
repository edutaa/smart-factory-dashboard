import { Client } from "@stomp/stompjs";
import type { SensorUpdate } from "../models/SensorUpdate";


/**
 * Zustand der Verbindung zum Backend,
 * wird in der Kopfzeile angezeigt.
 */
export type ConnectionState =
    "connecting" | "connected" | "disconnected";



/**
 * Globale STOMP WebSocket Instanz.
 *
 * Wird verwendet, um die Verbindung
 * zum Spring Boot WebSocket Server
 * aufzubauen und zu verwalten.
 *
 * null bedeutet:
 * Es existiert aktuell keine Verbindung.
 */
let client: Client | null = null;





/**
 * Baut eine WebSocket Verbindung zum Backend auf.
 *
 * Das Backend stellt einen STOMP Endpoint bereit:
 *
 * Spring Boot:
 * /ws
 *
 * Die Sensordaten werden über das Topic:
 *
 * /topic/sensors
 *
 * verteilt.
 *
 * @param onMessage Callback-Funktion,
 * welche bei jeder neuen Sensornachricht
 * aufgerufen wird.
 *
 * @param onStateChange Callback-Funktion,
 * welche bei Verbindungsaufbau und
 * Verbindungsverlust aufgerufen wird.
 */
export function connectWebSocket(
    onMessage: (data: SensorUpdate) => void,
    onStateChange: (state: ConnectionState) => void
) {



    /*
     * STOMP Client konfigurieren.
     *
     * STOMP ist ein Nachrichtenprotokoll,
     * das auf WebSockets aufsetzt.
     */
    const current = new Client({



        /**
         * WebSocket Endpoint des Spring Boot Backends.
         *
         * Lokal:
         * localhost:8080
         *
         * Im Docker-Netzwerk wäre später:
         * backend:8080
         */
        brokerURL: "ws://localhost:8080/ws",





        /**
         * Automatischer Wiederverbindungsversuch.
         *
         * Falls Backend oder Netzwerk kurz ausfallen,
         * versucht der Client nach 5 Sekunden
         * erneut eine Verbindung aufzubauen.
         */
        reconnectDelay: 5000,





        /**
         * Wird ausgeführt,
         * sobald die STOMP Verbindung erfolgreich steht.
         */
        onConnect: () => {


            console.log(
                "WebSocket connected"
            );


            onStateChange("connected");



            /*
             * Anmeldung am Sensor Topic.
             *
             * Jede neue Nachricht,
             * die Spring Boot sendet,
             * landet hier.
             */
            current.subscribe(

                "/topic/sensors",


                message => {



                    console.log(
                        "WebSocket message:",
                        message.body
                    );



                    /*
                     * STOMP liefert den Inhalt
                     * als String.
                     *
                     * Umwandlung in JavaScript Objekt.
                     *
                     * Beispiel:
                     *
                     * {
                     *   machine: "CNC-01",
                     *   temperature: 85.4,
                     *   status: "WARNING"
                     * }
                     */
                    const data = JSON.parse(

                        message.body

                    );



                    /*
                     * Daten an React weitergeben.
                     *
                     * Die aufrufende Komponente
                     * entscheidet dann,
                     * was damit passiert.
                     */
                    onMessage(data);


                }

            );


        },





        /**
         * Wird aufgerufen,
         * wenn die WebSocket Verbindung
         * beendet wurde.
         */
        onDisconnect: () => {


            console.log(

                "WebSocket disconnected"

            );


        },





        /**
         * Wird bei jedem Verbindungsende aufgerufen,
         * auch bei Netzwerkausfall oder
         * nicht erreichbarem Backend.
         */
        onWebSocketClose: () => {


            // Bereits ersetzte Verbindungen ignorieren
            if (client === current) {

                onStateChange("disconnected");

            }


        },





        /**
         * Fehlerbehandlung für STOMP.
         *
         * Typische Ursachen:
         *
         * - Backend nicht erreichbar
         * - falscher Endpoint
         * - Fehler im STOMP Broker
         */
        onStompError: frame => {


            console.error(

                "STOMP error",

                frame

            );


        }


    });





    /*
     * Verbindung tatsächlich starten.
     *
     * Ohne activate() bleibt der Client
     * nur konfiguriert.
     */
    client = current;

    client.activate();


}





/**
 * Beendet die WebSocket Verbindung.
 *
 * Wird beispielsweise beim Verlassen
 * der Anwendung benötigt.
 */
export function disconnectWebSocket() {


    client?.deactivate();

    client = null;


}