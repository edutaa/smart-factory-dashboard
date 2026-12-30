/**
 * Historischer Messwert einer Maschine.
 *
 * Wird über die REST API geladen:
 * GET /api/sensors/machine/{machineId}
 */
export interface SensorReading {

    /** Temperatur in °C */
    temperature: number;

    /** Leistungsaufnahme in W */
    energyConsumption: number;

    /** Zeitpunkt der Messung (ISO Datum) */
    timestamp: string;

}
