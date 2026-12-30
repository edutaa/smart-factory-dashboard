import {
    LineChart,
    Line,
    XAxis,
    YAxis,
    CartesianGrid,
    ReferenceLine,
    Tooltip,
    ResponsiveContainer
} from "recharts";
import type { SensorReading } from "../models/SensorReading";
import { formatDateTime, formatMinute, formatNumber, formatTime } from "../format";


interface Props {

    title: string;

    unit: string;

    digits: number;

    dataKey: "temperature" | "energyConsumption";

    data: SensorReading[];

    /** Text, falls keine Messwerte vorliegen */
    emptyText: string;

    /** Optionaler Grenzwert, wird als gestrichelte Linie dargestellt */
    limit?: number;

}


const AXIS = "#6b7074";
const GRID = "#d3d6d8";
const INK = "#1d2124";
const PEN = "#1f4e79";


/**
 * Trendanzeige für einen Messwert.
 *
 * Die Messpunkte werden gerade verbunden (keine Glättung)
 * und ohne Animation gezeichnet, damit die Kurve nur zeigt,
 * was tatsächlich gemessen wurde.
 */
function TrendChart({
    title,
    unit,
    digits,
    dataKey,
    data,
    emptyText,
    limit
}: Props) {

    const first = data[0];
    const last = data[data.length - 1];

    return (

        <section className="trend">

            <header className="trend-header">

                <h3>{title} [{unit}]</h3>

                {first && limit !== undefined && (
                    <span className="trend-limit">
                        Grenzwert {limit} {unit}
                    </span>
                )}

                {first && (
                    <span className="trend-period">
                        {formatMinute(first.timestamp)} bis {formatMinute(last.timestamp)}
                    </span>
                )}

            </header>

            {!first ? (

                <p className="trend-empty">{emptyText}</p>

            ) : (

                <div className="trend-plot">

                    <ResponsiveContainer>

                        <LineChart
                            data={data}
                            margin={{ top: 16, right: 24, bottom: 0, left: 0 }}
                        >

                            <CartesianGrid stroke={GRID} />

                            <XAxis
                                dataKey="timestamp"
                                tick={{ fill: INK, fontSize: 12 }}
                                tickLine={{ stroke: AXIS }}
                                axisLine={{ stroke: AXIS }}
                                minTickGap={32}
                                tickFormatter={value => formatTime(value, false)}
                            />

                            <YAxis
                                width={48}
                                tick={{ fill: INK, fontSize: 12 }}
                                tickLine={{ stroke: AXIS }}
                                axisLine={{ stroke: AXIS }}
                                tickFormatter={value => formatNumber(value, 0)}
                            />

                            <Tooltip
                                isAnimationActive={false}
                                cursor={{ stroke: INK }}
                                contentStyle={{
                                    background: "#ffffff",
                                    border: `1px solid ${AXIS}`,
                                    borderRadius: 0,
                                    padding: "4px 8px",
                                    fontSize: 13
                                }}
                                labelStyle={{ color: INK }}
                                itemStyle={{ color: INK, padding: 0 }}
                                labelFormatter={value => formatDateTime(String(value))}
                                formatter={value => [
                                    `${formatNumber(Number(value), digits)} ${unit}`,
                                    title
                                ]}
                            />

                            {limit !== undefined && (
                                <ReferenceLine
                                    y={limit}
                                    ifOverflow="extendDomain"
                                    stroke={INK}
                                    strokeDasharray="6 4"
                                />
                            )}

                            <Line
                                type="linear"
                                dataKey={dataKey}
                                stroke={PEN}
                                strokeWidth={1.5}
                                dot={false}
                                activeDot={{ r: 3 }}
                                isAnimationActive={false}
                            />

                        </LineChart>

                    </ResponsiveContainer>

                </div>

            )}

        </section>

    );

}


export default TrendChart;
