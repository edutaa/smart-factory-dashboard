
const API_URL = "http://localhost:8080";


/**
 * Lädt die komplette Sensorhistorie einer Maschine.
 *
 * Die Daten kommen aus der Datenbank über die
 * Spring Boot REST-Schnittstelle.
 *
 * Backend Endpoint:
 *
 * GET /api/sensors/machine/{machineId}
 *
 * Verwendung:
 * - Historische Diagramme
 * - Temperaturverläufe
 * - Energieverbrauch über Zeit
 *
 * @param machineId ID der Maschine
 */
export async function getSensorHistory(
    machineId: number
) {


    // Anfrage an das Backend senden
    const response = await fetch(

        `${API_URL}/api/sensors/machine/${machineId}`

    );



    /*
     * Prüfen, ob das Backend erfolgreich
     * geantwortet hat.
     */
    if (!response.ok) {

        throw new Error(
            "Failed to load sensor history"
        );

    }



    /*
     * JSON Antwort zurückgeben.
     *
     * Erwartetes Format:
     *
     * [
     *   {
     *      temperature: 75.5,
     *      energyConsumption: 363,
     *      running: true,
     *      timestamp: "2026-07-23T15:10:20"
     *   }
     * ]
     */
    return response.json();

}





/**
 * Lädt den aktuellsten Messwert einer Maschine.
 *
 * Wird verwendet, wenn das Dashboard
 * den aktuellen Zustand einer Maschine anzeigen muss.
 *
 * Backend Endpoint:
 *
 * GET /api/sensors/machine/{machineId}/latest
 *
 * @param machineId ID der Maschine
 */
export async function getLatestSensorData(
    machineId: number
) {


    // REST Anfrage für letzten Messwert
    const response =
        await fetch(

            `${API_URL}/api/sensors/machine/${machineId}/latest`

        );



    /*
     * Fehler behandeln, falls keine Daten
     * gefunden wurden oder Backend nicht erreichbar ist.
     */
    if (!response.ok) {


        throw new Error(
            "Could not load latest sensor data"
        );

    }



    /*
     * Aktuellen Sensordatensatz zurückgeben.
     */
    return response.json();

}