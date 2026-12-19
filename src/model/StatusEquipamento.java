package model;

public enum StatusEquipamento {
    DISPONIVEL("Disponivel"),
    RESERVADO("Reservado"),
    EMPRESTADO("Emprestado"),
    EM_MANUTENCAO("Em Manutencao");

    private final String descricao;

    StatusEquipamento(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
