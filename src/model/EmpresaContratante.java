package model;

/** Empresa que contrata o transporte (a "empresa A" do contexto do sistema). */
public class EmpresaContratante extends Pessoa {

    private final String razaoSocial;

    public EmpresaContratante(int id, String nome, String documento, String email,
                              String telefone, String razaoSocial) {
        super(id, nome, documento, email, telefone);
        this.razaoSocial = razaoSocial;
    }

    @Override
    public String getPerfil() {
        return "Empresa contratante";
    }

    public String getRazaoSocial() { return razaoSocial; }
}
