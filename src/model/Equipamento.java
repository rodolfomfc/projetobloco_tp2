package model;

import exception.CampusLabException;

public class Equipamento {

    public static final String[] CATEGORIAS = {
        "Informatica", "Audiovisual", "Fotografia", "Audio", "Outros"
    };

    private String codigoPatrimonio;
    private String nome;
    private String descricao;
    private String categoria;
    private StatusEquipamento status;

    public Equipamento(String codigoPatrimonio, String nome, String descricao, String categoria) {
        if (codigoPatrimonio == null || codigoPatrimonio.isBlank()) {
            throw new IllegalArgumentException("Codigo de patrimonio obrigatorio.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome do equipamento obrigatorio.");
        }
        if (categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException("Categoria obrigatoria.");
        }
        String categoriaValida = null;
        for (int i = 0; i < CATEGORIAS.length; i++) {
            if (CATEGORIAS[i].equalsIgnoreCase(categoria.trim())) {
                categoriaValida = CATEGORIAS[i];
                break;
            }
        }
        if (categoriaValida == null) {
            throw new IllegalArgumentException("Categoria invalida: " + categoria);
        }
        this.codigoPatrimonio = codigoPatrimonio.trim().toUpperCase();
        this.nome = nome.trim();
        this.descricao = (descricao == null || descricao.isBlank()) ? "Sem descricao" : descricao.trim();
        this.categoria = categoriaValida;
        this.status = StatusEquipamento.DISPONIVEL;
    }

    public String getCodigoPatrimonio() {
        return codigoPatrimonio;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCategoria() {
        return categoria;
    }

    public StatusEquipamento getStatus() {
        return status;
    }

    public boolean isDisponivel() {
        return status == StatusEquipamento.DISPONIVEL;
    }

    public void reservar() throws CampusLabException {
        if (status != StatusEquipamento.DISPONIVEL) {
            throw new CampusLabException("O equipamento " + codigoPatrimonio + " nao esta disponivel para reserva.");
        }
        status = StatusEquipamento.RESERVADO;
    }

    public void marcarEmprestado() throws CampusLabException {
        if (status != StatusEquipamento.RESERVADO) {
            throw new CampusLabException("O equipamento " + codigoPatrimonio + " precisa estar reservado para retirada.");
        }
        status = StatusEquipamento.EMPRESTADO;
    }

    public void devolver() throws CampusLabException {
        if (status != StatusEquipamento.RESERVADO && status != StatusEquipamento.EMPRESTADO) {
            throw new CampusLabException("Nao e possivel liberar o equipamento " + codigoPatrimonio + " no status atual.");
        }
        status = StatusEquipamento.DISPONIVEL;
    }

    public void enviarManutencao() throws CampusLabException {
        if (status != StatusEquipamento.DISPONIVEL) {
            throw new CampusLabException("Somente equipamentos disponiveis podem ir para manutencao.");
        }
        status = StatusEquipamento.EM_MANUTENCAO;
    }

    public void concluirManutencao() throws CampusLabException {
        if (status != StatusEquipamento.EM_MANUTENCAO) {
            throw new CampusLabException("O equipamento " + codigoPatrimonio + " nao esta em manutencao.");
        }
        status = StatusEquipamento.DISPONIVEL;
    }
}
