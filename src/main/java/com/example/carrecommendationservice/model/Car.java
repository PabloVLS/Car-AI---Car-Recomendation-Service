package com.example.carrecommendationservice.model;

public class Car {
    private double tamanhoMotor;
    private double cavalos;
    private double tempo0a100;
    private double torque;
    private int ano;
    private double preco;

    public Car() {
    }

    public double getTamanhoMotor() {
        return tamanhoMotor;
    }

    public void setTamanhoMotor(double tamanhoMotor) {
        this.tamanhoMotor = tamanhoMotor;
    }

    public double getCavalos() {
        return cavalos;
    }

    public void setCavalos(double cavalos) {
        this.cavalos = cavalos;
    }

    public double getTempo0a100() {
        return tempo0a100;
    }

    public void setTempo0a100(double tempo0a100) {
        this.tempo0a100 = tempo0a100;
    }

    public double getTorque() {
        return torque;
    }

    public void setTorque(double torque) {
        this.torque = torque;
    }

    public int getAno() {
        return ano;
    }

    public void setAno(int ano) {
        this.ano = ano;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        this.preco = preco;
    }
}