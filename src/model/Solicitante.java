package model;

public class Solicitante extends Usuario {

    private String tipo;

    public Solicitante(String matricula, String nome, String email, boolean ativo, String tipo) {
        super(matricula, nome, email, ativo);
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("Tipo de solicitante obrigatorio.");
        }
        this.tipo = tipo.trim();
    }

    public String getTipo() {
        return tipo;
    }

    @Override
    public String getPerfil() {
        return "Solicitante (" + tipo + ")";
    }

    @Override
    public boolean podeSolicitar() {
        return isAtivo();
    }

    @Override
    public boolean podeGerenciar() {
        return false;
    }
}
