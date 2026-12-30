import { useEffect, useState } from "react";
import {
    connectWebSocket,
    disconnectWebSocket,
    type ConnectionState
} from "./websocket/websocketClient";
import type { SensorUpdate } from "./models/SensorUpdate";
import MachineCard from "./components/MachineCard";
import Clock from "./components/Clock";


const CONNECTION_TEXT: Record<ConnectionState, string> = {
    connecting: "Verbindung wird aufgebaut",
    connected: "Verbunden",
    disconnected: "Keine Verbindung"
};


/** Reihenfolge der Zähler in der Kopfzeile, Abweichungen zuerst */
const COUNTERS = [
    { status: "ERROR", label: "Störung", className: "status-error" },
    { status: "WARNING", label: "Warnung", className: "status-warning" },
    { status: "STOPPED", label: "Halt", className: "status-stopped" },
    { status: "RUNNING", label: "Betrieb", className: "status-running" }
];


/**
 * Hauptkomponente des Smart Factory Dashboards.
 *
 * Verantwortlichkeiten:
 *
 * - WebSocket Verbindung starten und deren Zustand anzeigen
 * - eingehende Sensordaten verwalten
 * - Maschinenfelder in fester Reihenfolge darstellen
 */
function App() {

    const [machines, setMachines] = useState<SensorUpdate[]>([]);

    const [connection, setConnection] =
        useState<ConnectionState>("connecting");


    useEffect(() => {

        connectWebSocket(

            data => {

                /*
                 * Vorhandenen Datensatz der Maschine ersetzen.
                 *
                 * Sortierung nach Name: jede Maschine behält ihren Platz,
                 * unabhängig davon, welche sich zuerst meldet.
                 */
                setMachines(previous =>
                    [
                        ...previous.filter(
                            machine => machine.machine !== data.machine
                        ),
                        data
                    ].sort((a, b) =>
                        a.machine.localeCompare(b.machine, "de", {
                            numeric: true
                        })
                    )
                );

            },

            setConnection

        );

        return disconnectWebSocket;

    }, []);


    const live = connection === "connected";


    return (

        <>

            <header className="topbar">

                <h1>Maschinenübersicht</h1>

                <ul className="counters">

                    {COUNTERS.map(({ status, label, className }) => {

                        const count = machines.filter(
                            machine => machine.status === status
                        ).length;

                        return (
                            <li
                                key={status}
                                className={live && count > 0 ? className : undefined}
                            >
                                {label} <strong>{count}</strong>
                            </li>
                        );

                    })}

                </ul>

                <span
                    role="status"
                    className={
                        connection === "disconnected"
                            ? "connection connection-lost"
                            : "connection"
                    }
                >
                    {CONNECTION_TEXT[connection]}
                    {connection === "disconnected" && machines.length > 0
                        && ", Werte nicht aktuell"}
                </span>

                <Clock />

            </header>

            <main className="machines">

                {machines.length === 0 ? (

                    <p className="machines-empty">
                        {live
                            ? "Noch keine Sensordaten empfangen."
                            : "Keine Sensordaten. Verbindung zum Backend wird alle 5 Sekunden neu versucht."}
                    </p>

                ) : (

                    machines.map(machine => (
                        <MachineCard
                            key={machine.machine}
                            machine={machine}
                            live={live}
                        />
                    ))

                )}

            </main>

        </>

    );

}


export default App;
