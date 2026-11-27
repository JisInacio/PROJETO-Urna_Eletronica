package model;

public class Vice {

    private String nome;
    private String caminho_foto;

    public Vice(String nome, String caminho_foto) {
        this.nome = nome;
        this.caminho_foto = caminho_foto;
    }

    public String getNome() {
        return nome;
    }

    public String getCaminho_foto() {
        return caminho_foto;
    }
}