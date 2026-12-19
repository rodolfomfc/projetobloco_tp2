# CampusLab - TP2

Aluno: Rodolfo Cerello
Disciplina: PB (Projeto de Bloco de Engenharia de Software)
Linguagem: Java (JDK 21)
Repositorio GitHub: https://github.com/rodolfomfc/projetobloco_tp2

## Estrutura do repositorio

- `docs/`: diagramas UML atualizados em Draw.io (casos de uso do TP1, diagrama de classes, tres diagramas de sequencia e tres diagramas de comunicacao), relatorio de rastreabilidade e PDF consolidado (`Rodolfo_Cerello_PB_TP2.pdf`).
- `src/`: implementacao orientada a objetos em Java (`model`, `service`, `exception` e `Main.java`).

## Compilacao e execucao

```bash
javac --release 21 -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out Main
```

## Usuarios cadastrados na carga inicial

- `LAB001`: Carlos Mendes (Responsavel pelo Laboratorio, Ativo)
- `ALU101`: Lucas Pereira (Solicitante Aluno, Ativo)
- `PROF204`: Ana Paula Lima (Solicitante Professor, Ativo)
- `ALU102`: Carla Souza (Solicitante Aluno, Ativo, possui emprestimo em atraso para teste da RN02)
- `ALU103`: Marcos Silva (Solicitante Aluno, Inativo)
