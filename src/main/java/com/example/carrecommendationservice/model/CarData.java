package com.example.carrecommendationservice.model;

public class CarData {

    // Atributos que eram da classe Car
    private double tamanhoMotor;
    private double cavalos;
    private double tempo0a100;
    private double torque;
    private int ano;
    private double preco;

    // Atributos que já eram de CarData
    private String nome;
    private String cluster;
    private String link;

    // Construtor vazio
    public CarData() {
    }

    // Getters e Setters para TODOS os campos

    public double getTamanhoMotor() { return tamanhoMotor; }
    public void setTamanhoMotor(double tamanhoMotor) { this.tamanhoMotor = tamanhoMotor; }

    public double getCavalos() { return cavalos; }
    public void setCavalos(double cavalos) { this.cavalos = cavalos; }

    public double getTempo0a100() { return tempo0a100; }
    public void setTempo0a100(double tempo0a100) { this.tempo0a100 = tempo0a100; }

    public double getTorque() { return torque; }
    public void setTorque(double torque) { this.torque = torque; }



    public int getAno() { return ano; }
    public void setAno(int ano) { this.ano = ano; }

    public double getPreco() { return preco; }
    public void setPreco(double preco) { this.preco = preco; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCluster() { return cluster; }
    public void setCluster(String cluster) { this.cluster = cluster; }

    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }
}