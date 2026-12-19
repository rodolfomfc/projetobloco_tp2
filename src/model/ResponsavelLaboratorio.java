package model;

public class ResponsavelLaboratorio extends Usuario {

    private String setor;

    public ResponsavelLaboratorio(String matricula, String nome, String email, boolean ativo, String setor) {
        super(matricula, nome, email, ativo);
        if (setor == null || setor.isBlank()) {
            throw new IllegalArgumentException("Setor obrigatorio.");
        }
        this.setor = setor.trim();
    }

    public String getSetor() {
        return setor;
    }

    @Override
    public String getPerfil() {
        return "Responsavel (" + setor + ")";
    }

    @Override
    public boolean podeSolicitar() {
        return false;
    }

    @Override
    public boolean podeGerenciar() {
        return isAtivo();
    }
}
