package model;

import exception.CampusLabException;
import java.time.LocalDate;

public class Emprestimo {

    public static final int PRAZO_DIAS = 7;

    private int protocolo;
    private Solicitante solicitante;
    private Equipamento equipamento;
    private ResponsavelLaboratorio responsavel;
    private LocalDate dataSolicitacao;
    private LocalDate dataRetirada;
    private LocalDate dataPrevistaDevolucao;
    private LocalDate dataDevolucao;
    private StatusEmprestimo status;

    public Emprestimo(int protocolo, Solicitante solicitante, Equipamento equipamento) {
        if (protocolo <= 0 || solicitante == null || equipamento == null) {
            throw new IllegalArgumentException("Dados invalidos para criar o emprestimo.");
        }
        this.protocolo = protocolo;
        this.solicitante = solicitante;
        this.equipamento = equipamento;
        this.dataSolicitacao = LocalDate.now();
        this.status = StatusEmprestimo.PENDENTE;
    }

    public void autorizarRetirada(ResponsavelLaboratorio responsavel, LocalDate dataRetirada) throws CampusLabException {
        if (responsavel == null) {
            throw new IllegalArgumentException("Responsavel obrigatorio.");
        }
        if (status != StatusEmprestimo.PENDENTE) {
            throw new CampusLabException("Apenas solicitacoes pendentes podem ser autorizadas.");
        }
        equipamento.marcarEmprestado();
        this.responsavel = responsavel;
        this.dataRetirada = (dataRetirada != null) ? dataRetirada : LocalDate.now();
        if (this.dataRetirada.isBefore(this.dataSolicitacao)) {
            this.dataSolicitacao = this.dataRetirada;
        }
        this.dataPrevistaDevolucao = this.dataRetirada.plusDays(PRAZO_DIAS);
        this.status = StatusEmprestimo.ATIVO;
    }

    public void rejeitar(ResponsavelLaboratorio responsavel) throws CampusLabException {
        if (responsavel == null) {
            throw new IllegalArgumentException("Responsavel obrigatorio.");
        }
        if (status != StatusEmprestimo.PENDENTE) {
            throw new CampusLabException("Apenas solicitacoes pendentes podem ser rejeitadas.");
        }
        equipamento.devolver();
        this.responsavel = responsavel;
        this.status = StatusEmprestimo.REJEITADO;
    }

    public void cancelar() throws CampusLabException {
        if (status != StatusEmprestimo.PENDENTE) {
            throw new CampusLabException("Nao e permitido cancelar uma solicitacao ja retirada ou encerrada.");
        }
        equipamento.devolver();
        this.status = StatusEmprestimo.CANCELADO;
    }

    public void registrarDevolucao(LocalDate dataDevolucao) throws CampusLabException {
        if (status != StatusEmprestimo.ATIVO) {
            throw new CampusLabException("Somente emprestimos ativos podem receber devolucao.");
        }
        LocalDate data = (dataDevolucao != null) ? dataDevolucao : LocalDate.now();
        if (dataRetirada != null && data.isBefore(dataRetirada)) {
            throw new CampusLabException("A data de devolucao nao pode ser anterior a data de retirada.");
        }
        equipamento.devolver();
        this.dataDevolucao = data;
        this.status = StatusEmprestimo.FINALIZADO;
    }

    public boolean estaEmAndamento() {
        return status == StatusEmprestimo.PENDENTE || status == StatusEmprestimo.ATIVO;
    }

    public boolean estaAtrasado() {
        if (status != StatusEmprestimo.ATIVO || dataPrevistaDevolucao == null) {
            return false;
        }
        return LocalDate.now().isAfter(dataPrevistaDevolucao);
    }

    public int getProtocolo() {
        return protocolo;
    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    public Equipamento getEquipamento() {
        return equipamento;
    }

    public ResponsavelLaboratorio getResponsavel() {
        return responsavel;
    }

    public LocalDate getDataSolicitacao() {
        return dataSolicitacao;
    }

    public LocalDate getDataRetirada() {
        return dataRetirada;
    }

    public LocalDate getDataPrevistaDevolucao() {
        return dataPrevistaDevolucao;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public StatusEmprestimo getStatus() {
        return status;
    }
}
