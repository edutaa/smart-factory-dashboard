import { useEffect, useState } from "react";
import { formatDateTime } from "../format";


/**
 * Datum und Uhrzeit in der Kopfzeile.
 *
 * Eigene Komponente, damit der Sekundentakt
 * nicht die gesamte Seite neu rendert.
 */
function Clock() {

    const [now, setNow] = useState(() => new Date());

    useEffect(() => {

        const timer = setInterval(() => setNow(new Date()), 1000);

        return () => clearInterval(timer);

    }, []);

    return <time className="clock">{formatDateTime(now)}</time>;

}


export default Clock;
