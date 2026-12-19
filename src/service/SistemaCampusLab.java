package service;

import exception.CampusLabException;
import model.Emprestimo;
import model.Equipamento;
import model.ResponsavelLaboratorio;
import model.Solicitante;
import model.StatusEmprestimo;
import model.StatusEquipamento;
import model.Usuario;

import java.time.LocalDate;
import java.util.ArrayList;

public class SistemaCampusLab {

    public static final int LIMITE_SIMULTANEOS = 2;

    private ArrayList<Usuario> usuarios;
    private ArrayList<Equipamento> equipamentos;
    private ArrayList<Emprestimo> emprestimos;
    private int proximoProtocolo;

    public SistemaCampusLab() {
        this.usuarios = new ArrayList<>();
        this.equipamentos = new ArrayList<>();
        this.emprestimos = new ArrayList<>();
        this.proximoProtocolo = 1;
    }

    public void cadastrarUsuario(Usuario usuario) throws CampusLabException {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario obrigatorio.");
        }
        for (Usuario u : usuarios) {
            if (u.getMatricula().equalsIgnoreCase(usuario.getMatricula())) {
                throw new CampusLabException("Ja existe usuario com a matricula " + usuario.getMatricula() + ".");
            }
        }
        usuarios.add(usuario);
    }

    public Usuario autenticar(String matricula) throws CampusLabException {
        if (matricula == null || matricula.isBlank()) {
            throw new CampusLabException("Matricula nao informada.");
        }
        for (Usuario u : usuarios) {
            if (u.getMatricula().equalsIgnoreCase(matricula.trim())) {
                return u;
            }
        }
        throw new CampusLabException("Matricula nao encontrada.");
    }

    public ArrayList<Usuario> listarUsuarios() {
        return new ArrayList<>(usuarios);
    }

    public void cadastrarEquipamento(Usuario usuario, String codigo, String nome, String descricao, String categoria)
            throws CampusLabException {
        validarResponsavel(usuario);
        if (codigo == null || codigo.isBlank()) {
            throw new CampusLabException("Codigo de patrimonio obrigatorio.");
        }
        for (Equipamento e : equipamentos) {
            if (e.getCodigoPatrimonio().equalsIgnoreCase(codigo.trim())) {
                throw new CampusLabException("Codigo de patrimonio ja cadastrado: " + codigo.trim().toUpperCase());
            }
        }
        equipamentos.add(new Equipamento(codigo, nome, descricao, categoria));
    }

    public ArrayList<Equipamento> consultarEquipamentos(String filtro) {
        String termo = (filtro == null) ? "" : filtro.trim().toLowerCase();
        ArrayList<Equipamento> resultado = new ArrayList<>();
        for (Equipamento e : equipamentos) {
            if (termo.isEmpty()
                    || e.getCodigoPatrimonio().toLowerCase().contains(termo)
                    || e.getNome().toLowerCase().contains(termo)
                    || e.getCategoria().toLowerCase().contains(termo)
                    || e.getStatus().getDescricao().toLowerCase().contains(termo)) {
                resultado.add(e);
            }
        }
        return resultado;
    }

    public Equipamento buscarEquipamento(String codigo) throws CampusLabException {
        if (codigo == null || codigo.isBlank()) {
            throw new CampusLabException("Codigo de patrimonio obrigatorio.");
        }
        for (Equipamento e : equipamentos) {
            if (e.getCodigoPatrimonio().equalsIgnoreCase(codigo.trim())) {
                return e;
            }
        }
        throw new CampusLabException("Equipamento nao encontrado: " + codigo.trim().toUpperCase());
    }

    public Emprestimo solicitarEmprestimo(Usuario usuario, String codigoPatrimonio)
            throws CampusLabException {
        Solicitante solicitante = validarSolicitante(usuario);

        if (possuiAtraso(solicitante)) {
            throw new CampusLabException("Solicitacao bloqueada: existe devolucao em atraso.");
        }
        if (contarEmAndamento(solicitante) >= LIMITE_SIMULTANEOS) {
            throw new CampusLabException("Limite de 2 emprestimos simultaneos atingido.");
        }

        Equipamento equipamento = buscarEquipamento(codigoPatrimonio);
        equipamento.reservar();

        Emprestimo emp = new Emprestimo(proximoProtocolo++, solicitante, equipamento);
        emprestimos.add(emp);
        return emp;
    }

    public void cancelarSolicitacao(Usuario usuario, int protocolo) throws CampusLabException {
        Solicitante solicitante = validarSolicitante(usuario);
        Emprestimo emp = buscarPorProtocolo(protocolo);
        if (!emp.getSolicitante().getMatricula().equalsIgnoreCase(solicitante.getMatricula())) {
            throw new CampusLabException("Voce so pode cancelar suas proprias solicitacoes.");
        }
        emp.cancelar();
    }

    public ArrayList<Emprestimo> listarPendentes(Usuario usuario) throws CampusLabException {
        validarResponsavel(usuario);
        ArrayList<Emprestimo> pendentes = new ArrayList<>();
        for (Emprestimo emp : emprestimos) {
            if (emp.getStatus() == StatusEmprestimo.PENDENTE) {
                pendentes.add(emp);
            }
        }
        return pendentes;
    }

    public Emprestimo autorizarRetirada(Usuario usuario, int protocolo, LocalDate dataRetirada)
            throws CampusLabException {
        ResponsavelLaboratorio resp = validarResponsavel(usuario);
        Emprestimo emp = buscarPorProtocolo(protocolo);
        emp.autorizarRetirada(resp, dataRetirada);
        return emp;
    }

    public void rejeitarSolicitacao(Usuario usuario, int protocolo) throws CampusLabException {
        ResponsavelLaboratorio resp = validarResponsavel(usuario);
        Emprestimo emp = buscarPorProtocolo(protocolo);
        emp.rejeitar(resp);
    }

    public Emprestimo registrarDevolucao(Usuario usuario, String codigoPatrimonio, LocalDate dataDevolucao)
            throws CampusLabException {
        validarResponsavel(usuario);
        Emprestimo emp = buscarEmprestimoAtivo(codigoPatrimonio);
        emp.registrarDevolucao(dataDevolucao);
        return emp;
    }

    public String alterarManutencao(Usuario usuario, String codigoPatrimonio) throws CampusLabException {
        validarResponsavel(usuario);
        Equipamento equip = buscarEquipamento(codigoPatrimonio);
        if (equip.getStatus() == StatusEquipamento.DISPONIVEL) {
            equip.enviarManutencao();
            return "Equipamento " + equip.getCodigoPatrimonio() + " enviado para manutencao.";
        } else if (equip.getStatus() == StatusEquipamento.EM_MANUTENCAO) {
            equip.concluirManutencao();
            return "Manutencao concluida. Equipamento " + equip.getCodigoPatrimonio() + " disponivel novamente.";
        } else {
            throw new CampusLabException("Apenas equipamentos disponiveis podem ser enviados para manutencao.");
        }
    }

    public ArrayList<Emprestimo> listarHistoricoPessoal(Usuario usuario) throws CampusLabException {
        if (!(usuario instanceof Solicitante)) {
            throw new CampusLabException("Historico pessoal disponivel apenas para solicitantes.");
        }
        ArrayList<Emprestimo> lista = new ArrayList<>();
        for (Emprestimo emp : emprestimos) {
            if (emp.getSolicitante().getMatricula().equalsIgnoreCase(usuario.getMatricula())) {
                lista.add(emp);
            }
        }
        return lista;
    }

    public ArrayList<Emprestimo> listarHistoricoGeral(Usuario usuario) throws CampusLabException {
        validarResponsavel(usuario);
        return new ArrayList<>(emprestimos);
    }

    public int contarEmAndamento(Solicitante solicitante) {
        int total = 0;
        for (Emprestimo emp : emprestimos) {
            if (emp.getSolicitante().getMatricula().equalsIgnoreCase(solicitante.getMatricula())
                    && emp.estaEmAndamento()) {
                total++;
            }
        }
        return total;
    }

    public boolean possuiAtraso(Solicitante solicitante) {
        for (Emprestimo emp : emprestimos) {
            if (emp.getSolicitante().getMatricula().equalsIgnoreCase(solicitante.getMatricula())
                    && emp.estaAtrasado()) {
                return true;
            }
        }
        return false;
    }

    private Solicitante validarSolicitante(Usuario usuario) throws CampusLabException {
        if (!(usuario instanceof Solicitante)) {
            throw new CampusLabException("Operacao permitida apenas para solicitantes.");
        }
        if (!usuario.podeSolicitar()) {
            throw new CampusLabException("Usuario inativo nao pode realizar solicitacoes.");
        }
        return (Solicitante) usuario;
    }

    private ResponsavelLaboratorio validarResponsavel(Usuario usuario) throws CampusLabException {
        if (!(usuario instanceof ResponsavelLaboratorio) || !usuario.podeGerenciar()) {
            throw new CampusLabException("Operacao restrita a responsaveis ativos pelo laboratorio.");
        }
        return (ResponsavelLaboratorio) usuario;
    }

    private Emprestimo buscarPorProtocolo(int protocolo) throws CampusLabException {
        for (Emprestimo emp : emprestimos) {
            if (emp.getProtocolo() == protocolo) {
                return emp;
            }
        }
        throw new CampusLabException("Protocolo nao encontrado: #" + protocolo);
    }

    private Emprestimo buscarEmprestimoAtivo(String codigoPatrimonio) throws CampusLabException {
        if (codigoPatrimonio == null || codigoPatrimonio.isBlank()) {
            throw new CampusLabException("Informe o codigo de patrimonio.");
        }
        for (Emprestimo emp : emprestimos) {
            if (emp.getEquipamento().getCodigoPatrimonio().equalsIgnoreCase(codigoPatrimonio.trim())
                    && emp.getStatus() == StatusEmprestimo.ATIVO) {
                return emp;
            }
        }
        throw new CampusLabException("Nao ha emprestimo ativo para este patrimonio.");
    }
}
