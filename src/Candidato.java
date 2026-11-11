public class Candidato {
    private int id_candidato;
    private String numero, nome,caminho_foto;
    private boolean ativo;

    public Candidato(int id_candidato, String numero, String nome, String caminho_foto, boolean ativo) {
        this.id_candidato = id_candidato;
        this.numero = numero;
        this.nome = nome;
        this.caminho_foto = caminho_foto;
        this.ativo = ativo;
    }

    public int getId_candidato() {
        return id_candidato;
    }

    public void setId_candidato(int id_candidato) {
        this.id_candidato = id_candidato;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCaminho_foto() {
        return caminho_foto;
    }

    public void setCaminho_foto(String caminho_foto) {
        this.caminho_foto = caminho_foto;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }
    
}
