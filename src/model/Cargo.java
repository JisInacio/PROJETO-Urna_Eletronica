package model;

public class Cargo {
   private int id_cargo,qtd_digitos,ordem_votacao;
   private String nome;

    public Cargo(int id_cargo, int qtd_digitos, int ordem_votacao, String nome) {
        this.id_cargo = id_cargo;
        this.qtd_digitos = qtd_digitos;
        this.ordem_votacao = ordem_votacao;
        this.nome = nome;
    }

    public int getId_cargo() {
        return id_cargo;
    }

    public void setId_cargo(int id_cargo) {
        this.id_cargo = id_cargo;
    }

    public int getQtd_digitos() {
        return qtd_digitos;
    }

    public void setQtd_digitos(int qtd_digitos) {
        this.qtd_digitos = qtd_digitos;
    }

    public int getOrdem_votacao() {
        return ordem_votacao;
    }

    public void setOrdem_votacao(int ordem_votacao) {
        this.ordem_votacao = ordem_votacao;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
   
}
