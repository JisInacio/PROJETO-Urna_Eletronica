package model;

public class Eleicao {
    private int id_eleicao;
    private String descricao,status_eleicao,data_inicio,data_fim;

    public Eleicao(int id_eleicao, String descricao, String status_eleicao, String data_inicio, String data_fim) {
        this.id_eleicao = id_eleicao;
        this.descricao = descricao;
        this.status_eleicao = status_eleicao;
        this.data_inicio = data_inicio;
        this.data_fim = data_fim;
    }

    public int getId_eleicao() {
        return id_eleicao;
    }

    public void setId_eleicao(int id_eleicao) {
        this.id_eleicao = id_eleicao;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getStatus_eleicao() {
        return status_eleicao;
    }

    public void setStatus_eleicao(String status_eleicao) {
        this.status_eleicao = status_eleicao;
    }

    public String getData_inicio() {
        return data_inicio;
    }

    public void setData_inicio(String data_inicio) {
        this.data_inicio = data_inicio;
    }

    public String getData_fim() {
        return data_fim;
    }

    public void setData_fim(String data_fim) {
        this.data_fim = data_fim;
    }
    
}
