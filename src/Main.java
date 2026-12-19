import exception.CampusLabException;
import model.Emprestimo;
import model.Equipamento;
import model.ResponsavelLaboratorio;
import model.Solicitante;
import model.Usuario;
import service.SistemaCampusLab;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DateTimeFormatter formatador = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        SistemaCampusLab sistema = new SistemaCampusLab();
        carregarDadosIniciais(sistema);

        Usuario usuarioAtual = null;
        boolean executando = true;

        System.out.println("==========================================================");
        System.out.println("                    SISTEMA CAMPUSLAB                     ");
        System.out.println("==========================================================");

        while (executando) {
            if (usuarioAtual == null) {
                System.out.println("\n--- ENTRAR NO SISTEMA ---");
                for (Usuario u : sistema.listarUsuarios()) {
                    System.out.println("  " + u);
                }
                String mat = lerEntrada(scanner, "Informe a matricula (ou 0 para sair): ");
                if (mat.equals("0")) {
                    executando = false;
                    continue;
                }
                try {
                    usuarioAtual = sistema.autenticar(mat);
                    System.out.println("Logado como: " + usuarioAtual);
                } catch (CampusLabException e) {
                    System.out.println("[Erro] " + e.getMessage());
                }
                continue;
            }

            System.out.println("\n--- MENU PRINCIPAL (" + usuarioAtual.getPerfil() + ") ---");
            System.out.println("1. Consultar equipamentos");
            if (usuarioAtual instanceof Solicitante) {
                System.out.println("2. Solicitar emprestimo");
                System.out.println("3. Cancelar solicitacao pendente");
                System.out.println("4. Consultar meu historico");
            }
            if (usuarioAtual.podeGerenciar()) {
                System.out.println("5. Analisar solicitacao e confirmar retirada");
                System.out.println("6. Registrar devolucao");
                System.out.println("7. Cadastrar novo equipamento");
                System.out.println("8. Enviar ou retirar de manutencao");
                System.out.println("9. Consultar historico geral");
            }
            System.out.println("T. Trocar usuario");
            System.out.println("0. Sair");

            String opcao = lerEntrada(scanner, "Opcao: ").toUpperCase();
            System.out.println();

            try {
                switch (opcao) {
                    case "1":
                        String filtro = lerEntrada(scanner, "Filtrar por nome, categoria ou status (Enter para todos): ");
                        listarEquipamentos(sistema.consultarEquipamentos(filtro));
                        break;

                    case "2":
                        String codSolic = lerEntrada(scanner, "Codigo de patrimonio: ");
                        Emprestimo novo = sistema.solicitarEmprestimo(usuarioAtual, codSolic);
                        System.out.println("[Sucesso] Solicitacao #" + novo.getProtocolo()
                                + " registrada. Equipamento " + novo.getEquipamento().getCodigoPatrimonio() + " reservado.");
                        break;

                    case "3":
                        int protCanc = Integer.parseInt(lerEntrada(scanner, "Numero do protocolo: "));
                        sistema.cancelarSolicitacao(usuarioAtual, protCanc);
                        System.out.println("[Sucesso] Solicitacao #" + protCanc + " cancelada.");
                        break;

                    case "4":
                        exibirEmprestimos(sistema.listarHistoricoPessoal(usuarioAtual), formatador);
                        break;

                    case "5":
                        ArrayList<Emprestimo> pendentes = sistema.listarPendentes(usuarioAtual);
                        if (pendentes.isEmpty()) {
                            System.out.println("Nenhuma solicitacao pendente.");
                            break;
                        }
                        for (Emprestimo p : pendentes) {
                            System.out.println("Protocolo #" + p.getProtocolo()
                                    + " | Patrimonio: " + p.getEquipamento().getCodigoPatrimonio()
                                    + " (" + p.getEquipamento().getNome() + ")"
                                    + " | Solicitante: " + p.getSolicitante().getNome());
                        }
                        int protAnalise = Integer.parseInt(lerEntrada(scanner, "Numero do protocolo: "));
                        String decisao = lerEntrada(scanner, "Autorizar retirada (A) ou Rejeitar (R)? ").toUpperCase();
                        if (decisao.equals("A")) {
                            Emprestimo autorizado = sistema.autorizarRetirada(usuarioAtual, protAnalise, LocalDate.now());
                            System.out.println("[Sucesso] Retirada confirmada em "
                                    + autorizado.getDataRetirada().format(formatador)
                                    + ". Devolver ate: " + autorizado.getDataPrevistaDevolucao().format(formatador));
                        } else if (decisao.equals("R")) {
                            sistema.rejeitarSolicitacao(usuarioAtual, protAnalise);
                            System.out.println("[Sucesso] Solicitacao rejeitada e equipamento liberado.");
                        } else {
                            System.out.println("Operacao cancelada.");
                        }
                        break;

                    case "6":
                        String codDev = lerEntrada(scanner, "Codigo de patrimonio devolvido: ");
                        Emprestimo devolvido = sistema.registrarDevolucao(usuarioAtual, codDev, LocalDate.now());
                        System.out.println("[Sucesso] Devolucao do protocolo #" + devolvido.getProtocolo()
                                + " registrada em " + devolvido.getDataDevolucao().format(formatador)
                                + ". Equipamento disponivel novamente.");
                        break;

                    case "7":
                        String codNovo = lerEntrada(scanner, "Codigo de patrimonio: ");
                        String nomeNovo = lerEntrada(scanner, "Nome do equipamento: ");
                        String descNova = lerEntrada(scanner, "Descricao: ");
                        System.out.println("Categorias:");
                        for (int i = 0; i < Equipamento.CATEGORIAS.length; i++) {
                            System.out.println((i + 1) + ". " + Equipamento.CATEGORIAS[i]);
                        }
                        int idxCat = Integer.parseInt(lerEntrada(scanner, "Escolha a categoria: ")) - 1;
                        if (idxCat < 0 || idxCat >= Equipamento.CATEGORIAS.length) {
                            throw new IllegalArgumentException("Categoria invalida.");
                        }
                        sistema.cadastrarEquipamento(usuarioAtual, codNovo, nomeNovo, descNova, Equipamento.CATEGORIAS[idxCat]);
                        System.out.println("[Sucesso] Equipamento cadastrado como disponivel.");
                        break;

                    case "8":
                        String codMan = lerEntrada(scanner, "Codigo de patrimonio: ");
                        String msg = sistema.alterarManutencao(usuarioAtual, codMan);
                        System.out.println("[Sucesso] " + msg);
                        break;

                    case "9":
                        exibirEmprestimos(sistema.listarHistoricoGeral(usuarioAtual), formatador);
                        break;

                    case "T":
                        usuarioAtual = null;
                        break;

                    case "0":
                        executando = false;
                        System.out.println("Saindo do sistema.");
                        break;

                    default:
                        System.out.println("Opcao invalida.");
                        break;
                }
            } catch (CampusLabException e) {
                System.out.println("[Erro] " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("[Erro] Valor informado nao e um numero valido.");
            } catch (IllegalArgumentException e) {
                System.out.println("[Erro] " + e.getMessage());
            }
        }

        scanner.close();
    }

    private static String lerEntrada(Scanner scanner, String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            return "0";
        }
        return scanner.nextLine().trim();
    }

    private static void listarEquipamentos(ArrayList<Equipamento> lista) {
        if (lista.isEmpty()) {
            System.out.println("Nenhum equipamento encontrado.");
            return;
        }
        System.out.println("Patrimonio | Equipamento                  | Categoria   | Situacao");
        System.out.println("-----------+------------------------------+-------------+---------------");
        for (Equipamento e : lista) {
            System.out.printf("%-10s | %-28s | %-11s | %s%n",
                    e.getCodigoPatrimonio(), e.getNome(), e.getCategoria(), e.getStatus().getDescricao());
        }
    }

    private static void exibirEmprestimos(ArrayList<Emprestimo> lista, DateTimeFormatter fmt) {
        if (lista.isEmpty()) {
            System.out.println("Nenhum registro encontrado.");
            return;
        }
        for (Emprestimo e : lista) {
            String solic = e.getDataSolicitacao().format(fmt);
            String ret = (e.getDataRetirada() != null) ? e.getDataRetirada().format(fmt) : "-";
            String prazo = (e.getDataPrevistaDevolucao() != null) ? e.getDataPrevistaDevolucao().format(fmt) : "-";
            String dev = (e.getDataDevolucao() != null) ? e.getDataDevolucao().format(fmt) : "-";
            String atraso = e.estaAtrasado() ? " [ATRASADO]" : "";
            System.out.println("Protocolo #" + e.getProtocolo()
                    + " | Item: " + e.getEquipamento().getCodigoPatrimonio() + " (" + e.getEquipamento().getNome() + ")"
                    + " | Solicitante: " + e.getSolicitante().getNome()
                    + " | Status: " + e.getStatus().getDescricao() + atraso
                    + " | Pedido: " + solic
                    + " | Retirada: " + ret
                    + " | Prazo: " + prazo
                    + " | Devolucao: " + dev);
        }
    }

    private static void carregarDadosIniciais(SistemaCampusLab sistema) {
        try {
            ResponsavelLaboratorio resp = new ResponsavelLaboratorio(
                    "LAB001", "Carlos Mendes", "carlos.mendes@campuslab.edu.br", true, "Lab de Tecnologia");
            Solicitante aluno = new Solicitante(
                    "ALU101", "Lucas Pereira", "lucas.pereira@campuslab.edu.br", true, "Aluno");
            Solicitante prof = new Solicitante(
                    "PROF204", "Ana Paula Lima", "ana.lima@campuslab.edu.br", true, "Professor");
            Solicitante comAtraso = new Solicitante(
                    "ALU102", "Carla Souza", "carla.souza@campuslab.edu.br", true, "Aluno");
            Solicitante inativo = new Solicitante(
                    "ALU103", "Marcos Silva", "marcos.silva@campuslab.edu.br", false, "Aluno");

            sistema.cadastrarUsuario(resp);
            sistema.cadastrarUsuario(aluno);
            sistema.cadastrarUsuario(prof);
            sistema.cadastrarUsuario(comAtraso);
            sistema.cadastrarUsuario(inativo);

            sistema.cadastrarEquipamento(resp, "EQP-101", "Notebook Dell Inspiron 15", "Core i7, 16GB RAM", "Informatica");
            sistema.cadastrarEquipamento(resp, "EQP-102", "Notebook Dell Inspiron 15", "Core i7, 16GB RAM (Unid. 2)", "Informatica");
            sistema.cadastrarEquipamento(resp, "EQP-201", "Projetor Epson HD", "3600 lumens HDMI", "Audiovisual");
            sistema.cadastrarEquipamento(resp, "EQP-301", "Camera Canon EOS Rebel", "DSLR 24MP com lente 18-55mm", "Fotografia");
            sistema.cadastrarEquipamento(resp, "EQP-401", "Microfone USB Condensador", "Microfone de mesa com tripe", "Audio");

            Emprestimo empAtrasado = sistema.solicitarEmprestimo(comAtraso, "EQP-301");
            sistema.autorizarRetirada(resp, empAtrasado.getProtocolo(), LocalDate.now().minusDays(10));
        } catch (CampusLabException e) {
            System.out.println("Erro ao inicializar dados: " + e.getMessage());
        }
    }
}
