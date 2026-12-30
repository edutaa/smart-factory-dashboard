import { useEffect, useMemo, useState } from "react";
import { getSensorHistory } from "../api/sensorApi";
import type { SensorReading } from "../models/SensorReading";
import type { SensorUpdate } from "../models/SensorUpdate";


/**
 * Das Backend vergibt beim Speichern und beim Senden je einen
 * eigenen Zeitstempel. Derselbe Messwert kommt live daher minimal
 * später an als in der Historie. Innerhalb dieser Toleranz (ms)
 * gilt er als bereits enthalten.
 */
const DUPLICATE_TOLERANCE = 1000;


/**
 * Messwerte einer Maschine: gespeicherte Historie,
 * laufend ergänzt um die Live-Daten.
 *
 * Die Historie wird beim Start und nach jeder Wiederverbindung
 * geladen. So schließen sich Lücken aus der Zeit ohne Verbindung.
 */
export function useSensorHistory(machine: SensorUpdate, live: boolean) {

    const { machineId } = machine;

    const [stored, setStored] = useState<SensorReading[]>([]);

    const [received, setReceived] = useState<SensorReading[]>([]);

    const [state, setState] =
        useState<"loading" | "loaded" | "failed">("loading");


    /*
     * Jede neue Live-Nachricht genau einmal übernehmen.
     */
    const [latest, setLatest] = useState<SensorUpdate | null>(null);

    if (machine !== latest) {

        setLatest(machine);

        if (machine.timestamp) {

            const reading: SensorReading = {
                temperature: machine.temperature,
                energyConsumption: machine.energyConsumption,
                timestamp: machine.timestamp
            };

            setReceived(previous => [...previous, reading]);

        }

    }


    useEffect(() => {

        if (!machineId || !live) {
            return;
        }

        let cancelled = false;

        getSensorHistory(machineId)

            .then((data: SensorReading[]) => {

                if (cancelled) {
                    return;
                }

                // Das Backend garantiert keine Reihenfolge
                setStored(
                    [...data].sort((a, b) =>
                        a.timestamp.localeCompare(b.timestamp)
                    )
                );

                setState("loaded");

            })

            .catch(error => {

                console.error("Could not load sensor history:", error);

                if (!cancelled) {
                    setState("failed");
                }

            });

        return () => {
            cancelled = true;
        };

    }, [machineId, live]);


    const readings = useMemo(() => {

        if (stored.length === 0) {
            return received;
        }

        const end =
            Date.parse(stored[stored.length - 1].timestamp)
            + DUPLICATE_TOLERANCE;

        return [
            ...stored,
            ...received.filter(
                reading => Date.parse(reading.timestamp) > end
            )
        ];

    }, [stored, received]);


    return { readings, state };

}
