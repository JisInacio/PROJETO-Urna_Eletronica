package model;


public class Voto {

    private int id_voto, id_eleicao, id_cargo;
    private String numero_votado, tipo_voto, data_hora, regiao;

    public Voto(int id_voto, int id_eleicao, int id_cargo, String numero_votado, String tipo_voto, String data_hora, String regiao) {

        this.id_voto = id_voto;
        this.id_eleicao = id_eleicao;
        this.id_cargo = id_cargo;
        this.numero_votado = numero_votado;
        this.tipo_voto = tipo_voto;
        this.regiao = regiao;
        this.data_hora = data_hora;
    }

    public String getRegiao() {
        return regiao;
    }

    public void setRegiao(String regiao) {
        this.regiao = regiao;
    }
    
    public int getId_voto() {
        return id_voto;
    }

    public void setId_voto(int id_voto) {
        this.id_voto = id_voto;
    }

    public int getId_eleicao() {
        return id_eleicao;
    }

    public void setId_eleicao(int id_eleicao) {
        this.id_eleicao = id_eleicao;
    }

    public int getId_cargo() {
        return id_cargo;
    }

    public void setId_cargo(int id_cargo) {
        this.id_cargo = id_cargo;
    }

    public String getNumero_votado() {
        return numero_votado;
    }

    public void setNumero_votado(String numero_votado) {
        this.numero_votado = numero_votado;
    }

    public String getTipo_voto() {
        return tipo_voto;
    }

    public void setTipo_voto(String tipo_voto) {
        this.tipo_voto = tipo_voto;
    }

    public String getData_hora() {
        return data_hora;
    }

    public void setData_hora(String data_hora) {
        this.data_hora = data_hora;
    }
}
