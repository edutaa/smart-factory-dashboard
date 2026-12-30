 /**
  * Datenmodell für Live-Sensordaten einer Maschine.
  *
  * Diese Struktur entspricht dem Backend DTO:
  *
  * SensorUpdateMessage.java
  *
  * Die Daten werden nicht über REST geladen,
  * sondern kommen über die WebSocket-Verbindung:
  *
  * Backend:
  * /topic/sensors
  *
  * Frontend:
  * websocketClient.ts
  */
export interface SensorUpdate {



    /**
     * Eindeutige ID der Maschine.
     *
     * Wird benötigt, um die Live-Daten
     * einer bestimmten Maschine zuzuordnen.
     *
     * Beispiel:
     * 1
     */
    machineId: number;



    /**
     * Name der Maschine.
     *
     * Kommt aus dem MQTT Topic:
     *
     * factory/machine/CNC-01/data
     *
     * Beispiel:
     * "CNC-01"
     */
    machine: string;



    /**
     * Aktuelle Temperatur der Maschine.
     *
     * Einheit:
     * Grad Celsius (°C)
     *
     * Beispiel:
     * 85.4
     */
    temperature: number;



    /**
     * Aktueller Energieverbrauch.
     *
     * Einheit:
     * Watt (W)
     *
     * Wird vom Simulator berechnet
     * und über MQTT übertragen.
     *
     * Beispiel:
     * 360
     */
    energyConsumption: number;



    /**
     * Zeitpunkt der Messung.
     *
     * Optional, da beim ersten Laden
     * oder bei unvollständigen Nachrichten
     * eventuell kein Timestamp vorhanden ist.
     *
     * Format:
     * ISO Datum
     *
     * Beispiel:
     * "2026-07-23T15:10:30"
     */
    timestamp?: string;



    /**
     * Berechneter Maschinenstatus.
     *
     * Wird im Backend durch:
     *
     * MachineStatusEvaluator
     *
     * ermittelt.
     *
     * Mögliche Werte:
     *
     * RUNNING
     * WARNING
     * ERROR
     * STOPPED
     */
    status: string;



    /**
     * Gibt an, ob die Maschine aktuell läuft.
     *
     * true:
     * Maschine produziert
     *
     * false:
     * Maschine steht
     */
    running: boolean;



    /**
     * Fehlercode der Maschine.
     *
     * null:
     * Kein Fehler vorhanden
     *
     * Beispiel:
     *
     * "MOTOR_STOP"
     */
    errorCode: string | null;

}