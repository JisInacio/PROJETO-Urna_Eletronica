package model;

public class Eleitor {
    private int id_eleitor;
    private String nome,cpf_titulo,zona,secao;
    private boolean status_voto;

    public Eleitor(int id_eleitor, String nome, String cpf_titulo, String zona, String secao, boolean status_voto) {
        this.id_eleitor = id_eleitor;
        this.nome = nome;
        this.cpf_titulo = cpf_titulo;
        this.zona = zona;
        this.secao = secao;
        this.status_voto = status_voto;
    }

    public int getId_eleitor() {
        return id_eleitor;
    }

    public void setId_eleitor(int id_eleitor) {
        this.id_eleitor = id_eleitor;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf_titulo() {
        return cpf_titulo;
    }

    public void setCpf_titulo(String cpf_titulo) {
        this.cpf_titulo = cpf_titulo;
    }

    public String getZona() {
        return zona;
    }

    public void setZona(String zona) {
        this.zona = zona;
    }

    public String getSecao() {
        return secao;
    }

    public void setSecao(String secao) {
        this.secao = secao;
    }

    public boolean isStatus_voto() {
        return status_voto;
    }

    public void setStatus_voto(boolean status_voto) {
        this.status_voto = status_voto;
    }
    
}
