import { useMemo } from "react";
import type { SensorUpdate } from "../models/SensorUpdate";
import { formatNumber, formatTime } from "../format";
import { TEMPERATURE_LIMIT } from "../limits";
import { useSensorHistory } from "./useSensorHistory";
import "./MachineCard.css";

import TemperatureChart from "./TemperatureChart";
import EnergyChart from "./EnergyChart";


interface Props {

    /** Aktuelle Sensordaten aus dem WebSocket-Stream */
    machine: SensorUpdate;

    /** true, wenn die Verbindung steht und die Werte aktuell sind */
    live: boolean;

}


/**
 * Länge der Trendanzeige in Messpunkten.
 * Bei einem Messwert alle 5 Sekunden sind das 2 Stunden.
 */
const TREND_POINTS = 1440;


/** Anzeigetext und CSS-Klasse je Maschinenstatus */
const STATUS: Record<string, { label: string; className: string }> = {
    RUNNING: { label: "Betrieb", className: "status-running" },
    WARNING: { label: "Warnung", className: "status-warning" },
    ERROR: { label: "Störung", className: "status-error" },
    STOPPED: { label: "Halt", className: "status-stopped" }
};


/**
 * Klartextmeldung zum aktuellen Zustand.
 * Im Normalbetrieb gibt es nichts zu melden.
 */
function getMessage(machine: SensorUpdate) {

    switch (machine.status) {

        case "WARNING":
            return `Temperatur über Grenzwert ${TEMPERATURE_LIMIT} °C`;

        case "ERROR":
            return machine.running
                ? "Maschine läuft mit Fehler"
                : "Maschine ausgefallen";

        case "STOPPED":
            return "Maschine gestoppt";

        default:
            return "Keine Meldung";

    }

}


/**
 * Maschinenfeld: links Status und Messwerte, rechts die Trends.
 */
function MachineCard({ machine, live }: Props) {

    const { readings: history, state: historyState } =
        useSensorHistory(machine, live);


    const statistics = useMemo(() => {

        if (history.length === 0) {
            return null;
        }

        let sum = 0;
        let max = -Infinity;

        for (const reading of history) {
            sum += reading.temperature;
            max = Math.max(max, reading.temperature);
        }

        return { average: sum / history.length, max };

    }, [history]);


    const trend = useMemo(
        () => history.slice(-TREND_POINTS),
        [history]
    );


    const emptyText = {
        loading: "Historie wird geladen",
        loaded: "Keine Messwerte gespeichert",
        failed: "Historie nicht abrufbar"
    }[historyState];

    const status = STATUS[machine.status]
        ?? { label: machine.status, className: "status-stopped" };


    return (

        <article className={live ? "machine" : "machine machine-stale"}>

            <div className="machine-data">

                <header className="machine-header">

                    <h2>{machine.machine}</h2>

                    <span>ID {machine.machineId ?? "–"}</span>

                </header>

                <div className={"machine-status " + status.className}>

                    <strong>{status.label}</strong>

                    <span>{getMessage(machine)}</span>

                    {machine.errorCode && (
                        <span>Fehlercode {machine.errorCode}</span>
                    )}

                </div>

                <table className="values">

                    <tbody>

                        <tr className="value-live">
                            <th scope="row">Temperatur</th>
                            <td>{formatNumber(machine.temperature, 1)}</td>
                            <td>°C</td>
                        </tr>

                        <tr className="value-live">
                            <th scope="row">Leistung</th>
                            <td>{formatNumber(machine.energyConsumption, 0)}</td>
                            <td>W</td>
                        </tr>

                        <tr>
                            <th scope="row">Temperatur Mittel</th>
                            <td>{statistics ? formatNumber(statistics.average, 1) : "–"}</td>
                            <td>°C</td>
                        </tr>

                        <tr>
                            <th scope="row">Temperatur Max.</th>
                            <td>{statistics ? formatNumber(statistics.max, 1) : "–"}</td>
                            <td>°C</td>
                        </tr>

                        <tr>
                            <th scope="row">Letzter Messwert</th>
                            <td>{machine.timestamp ? formatTime(machine.timestamp) : "–"}</td>
                            <td></td>
                        </tr>

                    </tbody>

                </table>

            </div>

            <TemperatureChart data={trend} emptyText={emptyText} />

            <EnergyChart data={trend} emptyText={emptyText} />

        </article>

    );

}


export default MachineCard;
