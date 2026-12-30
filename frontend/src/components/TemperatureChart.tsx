import type { SensorReading } from "../models/SensorReading";
import { TEMPERATURE_LIMIT } from "../limits";
import TrendChart from "./TrendChart";


interface Props {

    data: SensorReading[];

    emptyText: string;

}


function TemperatureChart({ data, emptyText }: Props) {

    return (
        <TrendChart
            title="Temperatur"
            unit="°C"
            digits={1}
            dataKey="temperature"
            data={data}
            emptyText={emptyText}
            limit={TEMPERATURE_LIMIT}
        />
    );

}


export default TemperatureChart;
