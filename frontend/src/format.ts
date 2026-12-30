/**
 * Einheitliche Darstellung von Messwerten und Zeiten (de-DE).
 */

export function formatNumber(value: number, digits: number) {
    return value.toLocaleString("de-DE", {
        minimumFractionDigits: digits,
        maximumFractionDigits: digits
    });
}

/** 23.07.2026 */
export function formatDate(value: string | number | Date) {
    return new Date(value).toLocaleDateString("de-DE", {
        day: "2-digit",
        month: "2-digit",
        year: "numeric"
    });
}

/** 15:49:05 bzw. ohne Sekunden 15:49 */
export function formatTime(value: string | number | Date, seconds = true) {
    return new Date(value).toLocaleTimeString("de-DE", {
        hour: "2-digit",
        minute: "2-digit",
        second: seconds ? "2-digit" : undefined
    });
}

export function formatDateTime(value: string | number | Date) {
    return `${formatDate(value)} ${formatTime(value)}`;
}

/** 23.07.2026 15:49 */
export function formatMinute(value: string | number | Date) {
    return `${formatDate(value)} ${formatTime(value, false)}`;
}
