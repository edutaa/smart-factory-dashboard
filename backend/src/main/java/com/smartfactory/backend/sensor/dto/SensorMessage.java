package com.smartfactory.backend.sensor.dto;


public class SensorMessage {


    private double temperature;

    private double energyConsumption;

    private boolean running;

    private String errorCode;



    public SensorMessage() {

    }



    public double getTemperature() {

        return temperature;

    }


    public void setTemperature(double temperature) {

        this.temperature = temperature;

    }



    public double getEnergyConsumption() {

        return energyConsumption;

    }


    public void setEnergyConsumption(double energyConsumption) {

        this.energyConsumption = energyConsumption;

    }



    public boolean isRunning() {

        return running;

    }


    public void setRunning(boolean running) {

        this.running = running;

    }



    public String getErrorCode() {

        return errorCode;

    }


    public void setErrorCode(String errorCode) {

        this.errorCode = errorCode;

    }

}