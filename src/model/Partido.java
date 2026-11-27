package model;

public class Partido {
    private int id_partido, numero_partido;
    private String sigla,nome_partido;

    public Partido(int id_partido, int numero_partido, String sigla, String nome_partido) {
        this.id_partido = id_partido;
        this.numero_partido = numero_partido;
        this.sigla = sigla;
        this.nome_partido = nome_partido;
    }

    public int getId_partido() {
        return id_partido;
    }

    public void setId_partido(int id_partido) {
        this.id_partido = id_partido;
    }

    public int getNumero_partido() {
        return numero_partido;
    }

    public void setNumero_partido(int numero_partido) {
        this.numero_partido = numero_partido;
    }

    public String getSigla() {
        return sigla;
    }

    public void setSigla(String sigla) {
        this.sigla = sigla;
    }

    public String getNome_partido() {
        return nome_partido;
    }

    public void setNome_partido(String nome_partido) {
        this.nome_partido = nome_partido;
    }
    
}
