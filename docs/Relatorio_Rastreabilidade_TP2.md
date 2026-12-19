# Relatorio de rastreabilidade do CampusLab (TP2)

Aluno: Rodolfo Cerello
Disciplina: PB (Projeto de Bloco de Engenharia de Software) - TP2
Linguagem: Java (JDK 21)
Repositorio GitHub: https://github.com/rodolfomfc/projetobloco_tp2

## 1. Objetivo

Este relatorio liga cada classe, enumeracao e excecao do diagrama de classes do CampusLab ao seu arquivo correspondente na pasta `src/`. Ele tambem registra as divergencias identificadas durante a programacao e como foram resolvidas.

## 2. Correspondencia entre o diagrama de classes e o codigo

| Elemento no diagrama | Papel no modelo | Arquivo em `src/` | Casos de uso do TP1 |
|---|---|---|---|
| `Usuario` | Classe abstrata base (heranca e polimorfismo) | `model/Usuario.java` | UC01 a UC09 |
| `Solicitante` | Subclasse de `Usuario` | `model/Solicitante.java` | UC01, UC02, UC03, UC04 |
| `ResponsavelLaboratorio` | Subclasse de `Usuario` | `model/ResponsavelLaboratorio.java` | UC01, UC05 a UC09 |
| `Equipamento` | Entidade de inventario e array `CATEGORIAS` | `model/Equipamento.java` | UC01, UC02, UC05 a UC08 |
| `Emprestimo` | Entidade de movimentacao e prazos | `model/Emprestimo.java` | UC02 a UC07, UC09 |
| `StatusEquipamento` | Enumeracao de situacao do equipamento | `model/StatusEquipamento.java` | UC01, UC02, UC06 a UC08 |
| `StatusEmprestimo` | Enumeracao de situacao do emprestimo | `model/StatusEmprestimo.java` | UC02 a UC07, UC09 |
| `SistemaCampusLab` | Servico com colecoes `ArrayList` e regras | `service/SistemaCampusLab.java` | UC01 a UC09 |
| `CampusLabException` | Excecao para regras de negocio e estados | `exception/CampusLabException.java` | UC02 a UC09 |
| `Main` | Interface de console e carga de teste | `Main.java` | Execucao geral |

## 3. Correspondencia dos diagramas de sequencia e comunicacao

Os tres cenarios especificados no TP1 contam com um diagrama de sequencia e um diagrama de comunicacao equivalente em `docs/`:

1. Cenario 01 (UC02, solicitar emprestimo): `Diagrama_Sequencia_UC02.drawio` e `Diagrama_Comunicacao_UC02.drawio`. Representa a chamada `solicitarEmprestimo(sol, codigoPatrimonio)`, as checagens `possuiAtraso` (RN02) e `contarEmAndamento` (RN01), a reserva do item (`reservar`, RN04) e a criacao de `Emprestimo`.
2. Cenario 02 (UC05 e UC06, analisar solicitacao e registrar retirada): `Diagrama_Sequencia_UC05_UC06.drawio` e `Diagrama_Comunicacao_UC05_UC06.drawio`. Representa `listarPendentes(resp)`, a autorizacao com calculo de 7 dias corridos (`autorizarRetirada`, RN03) e o fluxo alternativo de rejeicao (`rejeitarSolicitacao`).
3. Cenario 03 (UC07, registrar devolucao): `Diagrama_Sequencia_UC07.drawio` e `Diagrama_Comunicacao_UC07.drawio`. Representa `registrarDevolucao(resp, codigoPatrimonio, dataDevolucao)`, a busca do emprestimo ativo, a finalizacao preservando o historico e o alerta quando nao existe pendencia ativa.

## 4. Divergencias encontradas e decisoes tomadas

Durante a implementacao a partir do primeiro modelo, identifiquei tres pontos e atualizei o diagrama antes de consolidar o codigo:

1. Inclusao de `listarUsuarios()` e `consultarEquipamentos(filtro)` em `SistemaCampusLab`. Na montagem do menu precisei listar as contas disponiveis no login e permitir filtrar o inventario por nome, categoria ou status para atender ao requisito RF04 do TP1. Os dois metodos foram incluidos primeiro no `Diagrama_Classes_CampusLab.drawio` e depois implementados no Java.
2. Array `CATEGORIAS` movido para `Equipamento`. Inicialmente a lista fixa de categorias estava apenas no `Main`. Para manter a validacao de categorias dentro do proprio dominio junto com as colecoes `ArrayList` de `SistemaCampusLab`, movi `CATEGORIAS: String[]` para `Equipamento` no diagrama de classes e no codigo.
3. Metodos privados auxiliares omitidos do diagrama de classes. Em `SistemaCampusLab` (`validarSolicitante`, `validarResponsavel`, `buscarPorProtocolo`, `buscarEmprestimoAtivo`) e em `Main` (`lerEntrada`, `listarEquipamentos`, `exibirEmprestimos`, `carregarDadosIniciais`), mantive metodos privados auxiliares apenas no codigo para evitar repeticao sem poluir as caixas publicas do diagrama de classes. O metodo `buscarEmprestimoAtivo` foi representado nos diagramas de interacao do UC07 por fazer parte da logica central da devolucao.
