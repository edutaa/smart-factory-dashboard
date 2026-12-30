import os
import paho.mqtt.client as mqtt
import json
import time
import random


BROKER = os.getenv("MQTT_HOST", "mosquitto")
PORT = int(os.getenv("MQTT_PORT", "1883"))


machines = {

    "CNC-01": {
        "temperature": 60,
        "running": True,
        "errorCode": None
    },

    "CNC-02": {
        "temperature": 75,
        "running": True,
        "errorCode": None
    }

}


client = mqtt.Client(
    mqtt.CallbackAPIVersion.VERSION2
)


print(f"Connecting to MQTT broker {BROKER}:{PORT}")

client.connect(
    BROKER,
    PORT,
    60
)

print("MQTT connected")


def calculate_energy(temperature):

    return int(
        250 + temperature * 1.5
    )



def simulate_machine(machine):

    data = machines[machine]


    if random.random() < 0.02:

        data["running"] = False
        data["errorCode"] = "MOTOR_STOP"


    elif random.random() < 0.05:

        data["running"] = True
        data["errorCode"] = None



    if data["running"]:

        data["temperature"] += random.uniform(
            -2,
            2
        )


        if random.random() < 0.05:

            data["temperature"] += random.randint(
                30,
                50
            )


    else:

        data["temperature"] -= random.uniform(
            1,
            3
        )


    temperature = round(
        data["temperature"],
        1
    )


    energy = calculate_energy(
        temperature
    )


    payload = {

        "temperature": temperature,

        "energyConsumption": energy,

        "running": data["running"],

        "errorCode": data["errorCode"]

    }


    return payload



while True:

    for machine in machines:

        payload = simulate_machine(
            machine
        )


        topic = (
            f"factory/machine/{machine}/data"
        )


        client.publish(
            topic,
            json.dumps(payload)
        )


        print(
            topic,
            payload
        )


    time.sleep(5)