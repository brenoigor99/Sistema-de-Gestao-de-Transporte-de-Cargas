package model;

/** Base comum de quem participa do sistema como pessoa/organização. */
public abstract class Pessoa {

    private int id;
    private final String nome;
    private final String documento;
    private final String email;
    private final String telefone;

    protected Pessoa(int id, String nome, String documento, String email, String telefone) {
        this.id = id;
        this.nome = nome;
        this.documento = documento;
        this.email = email;
        this.telefone = telefone;
    }

    public abstract String getPerfil();

    public String exibirDados() {
        return getPerfil() + " #" + id + " - " + nome + " (" + documento + ")";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public String getDocumento() { return documento; }
    public String getEmail() { return email; }
    public String getTelefone() { return telefone; }
}
