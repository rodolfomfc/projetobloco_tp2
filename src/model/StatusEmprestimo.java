package model;

public enum StatusEmprestimo {
    PENDENTE("Pendente"),
    ATIVO("Ativo"),
    FINALIZADO("Finalizado"),
    REJEITADO("Rejeitado"),
    CANCELADO("Cancelado");

    private final String descricao;

    StatusEmprestimo(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
