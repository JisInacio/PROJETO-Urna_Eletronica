
package model;

public class Candidato {

    private int id_candidato, id_partido, id_cargo;
    private String numero, nome, cpf, caminho_foto;
    private boolean ativo;
    private Vice vice;

    public Candidato(int id_candidato, String numero, String nome, String cpf, int id_partido, int id_cargo, String caminho_foto, Vice vice, boolean ativo) {
        this.id_candidato = id_candidato;
        this.numero = numero;
        this.nome = nome;
        this.cpf = cpf;
        this.id_partido = id_partido;
        this.id_cargo = id_cargo;
        this.caminho_foto = caminho_foto;
        this.vice = vice;
        this.ativo = ativo;
    }

    public int getId_candidato() {
        return id_candidato;
    }

    public String getNumero() {
        return numero;
    }

    public String getNome() {
        return nome;
    }

    public String getCpf() {
        return cpf;
    }

    public int getId_partido() {
        return id_partido;
    }

    public int getId_cargo() {
        return id_cargo;
    }

    public String getCaminho_foto() {
        return caminho_foto;
    }

    public Vice getVice() {
        return vice;
    }

    public boolean isAtivo() {
        return ativo;
    }
}
