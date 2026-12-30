 /**
  * Datenmodell einer Maschine.
  *
  * Entspricht der Backend Entity:
  *
  * com.smartfactory.backend.machine.Machine
  *
  * Die Daten werden vom Spring Boot Backend
  * über die REST API geladen und in React
  * als TypeScript-Typ verwendet.
  */
export interface Machine {


    /**
     * Eindeutige ID der Maschine.
     *
     * Wird im Backend automatisch über
     * die Datenbank generiert.
     *
     * Beispiel:
     * 1
     */
    id: number;



    /**
     * Name bzw. Kennung der Maschine.
     *
     * Wird auch zur Zuordnung der MQTT Topics verwendet.
     *
     * Beispiel:
     * CNC-01
     */
    name: string;



    /**
     * Standort der Maschine.
     *
     * Kann beispielsweise Halle,
     * Produktionslinie oder Bereich sein.
     *
     * Beispiel:
     * "Halle 1"
     */
    location: string;



    /**
     * Aktueller Status der Maschine.
     *
     * Mögliche Werte aus dem Backend:
     *
     * RUNNING
     * WARNING
     * ERROR
     * STOPPED
     *
     * Der Status wird durch
     * MachineStatusEvaluator berechnet.
     */
    status: string;

}