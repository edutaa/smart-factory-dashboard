import type { Machine } from "../models/Machine";



/**
 * Lädt alle Maschinen vom Backend.
 *
 * Die Daten werden über die REST-Schnittstelle
 * von Spring Boot abgefragt.
 *
 * Backend Endpoint:
 *
 * GET http://localhost:8080/api/machines
 *
 * Rückgabe:
 * Array mit allen Maschinenobjekten.
 */
export async function getMachines(): Promise<Machine[]> {


    // HTTP GET Anfrage an das Spring Boot Backend senden
    const response =
        await fetch(
            "http://localhost:8080/api/machines"
        );



    /*
     * Prüfen, ob die Anfrage erfolgreich war.
     *
     * response.ok ist true bei HTTP Statuscodes
     * im Bereich 200-299.
     */
    if (!response.ok) {


        throw new Error(
            "Could not load machines"
        );

    }



    /*
     * JSON Antwort des Backends in ein
     * JavaScript/TypeScript Objekt umwandeln.
     *
     * Erwartetes Format:
     *
     * [
     *   {
     *      id: 1,
     *      name: "CNC-01",
     *      location: "Halle 1",
     *      status: "RUNNING"
     *   }
     * ]
     */
    return response.json();

}