package model;

public abstract class Usuario {

    private String matricula;
    private String nome;
    private String email;
    private boolean ativo;

    public Usuario(String matricula, String nome, String email, boolean ativo) {
        if (matricula == null || matricula.isBlank()) {
            throw new IllegalArgumentException("Matricula obrigatoria.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome obrigatorio.");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Email invalido.");
        }
        this.matricula = matricula.trim();
        this.nome = nome.trim();
        this.email = email.trim();
        this.ativo = ativo;
    }

    public String getMatricula() {
        return matricula;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public abstract String getPerfil();

    public abstract boolean podeSolicitar();

    public abstract boolean podeGerenciar();

    @Override
    public String toString() {
        return nome + " (" + matricula + ") - " + getPerfil() + (ativo ? " [Ativo]" : " [Inativo]");
    }
}
