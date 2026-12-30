import type { SensorReading } from "../models/SensorReading";
import TrendChart from "./TrendChart";


interface Props {

    data: SensorReading[];

    emptyText: string;

}


function EnergyChart({ data, emptyText }: Props) {

    return (
        <TrendChart
            title="Leistung"
            unit="W"
            digits={0}
            dataKey="energyConsumption"
            data={data}
            emptyText={emptyText}
        />
    );

}


export default EnergyChart;
