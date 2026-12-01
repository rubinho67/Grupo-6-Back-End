[01-requisitos-e-casos-de-uso.md](https://github.com/user-attachments/files/35656497/01-requisitos-e-casos-de-uso.md)
# Requisitos e Casos de Uso — Sistema de Liberação de Saída

> Rascunho inicial gerado junto com o projeto (barema 3.1 e 3.4). **A equipe deve revisar,
> corrigir e complementar** — sobretudo com as entrevistas reais com a secretaria, professores e portaria.

## 1. Atores

| Ator | Papel no sistema |
|---|---|
| **Admin** | Cadastra tudo: departamentos, cursos, turmas, horários, alunos, professores, secretaria e porteiros. Nenhum dado vem pré-cadastrado. |
| **Secretaria** | Emite a liberação de um aluno ou de uma turma inteira, com motivo/comprovação. |
| **Professor** | Autoriza ou recusa a saída de aluno individual (quando a regra exige). |
| **Porteiro** | Confere o documento e libera (ou nega) a saída na portaria. |

## 2. Requisitos funcionais

| ID | Requisito |
|---|---|
| RF01 | Cadastrar, listar, editar e excluir **departamentos**. |
| RF02 | Cadastrar, listar, editar e excluir **cursos**, cada um vinculado a um departamento. |
| RF03 | Cadastrar, listar, editar e excluir **turmas**, cada uma vinculada a um curso. |
| RF04 | Cadastrar a **grade de horários** (turma, dia, início, fim, disciplina, professor) e consultá-la por turma. |
| RF05 | Cadastrar, listar, editar e excluir **alunos** (matrícula, nome, nascimento, turma, responsável, telefone). |
| RF06 | Cadastrar **professores**, **atendentes da secretaria** e **porteiros** (com código, nome, contatos e departamento quando aplicável). |
| RF07 | Emitir **liberação individual** para um aluno (atendente, data, status inicial, motivo). |
| RF08 | Emitir **liberação de turma** com categoria, horário de saída, motivo e **comprovação** obrigatória. |
| RF09 | O sistema deve identificar, pela grade de horários, o **professor responsável** e as **aulas afetadas** pela saída. |
| RF10 | O professor deve **autorizar ou recusar** liberações que exigem a sua decisão. |
| RF11 | O porteiro deve **confirmar o documento e a autorização do professor** e liberar ou negar a saída, registrando quem decidiu. |
| RF12 | Consultar o **histórico** de liberações com filtro por **departamento** e por **status**. |
| RF13 | Listas de pendências separadas para o professor e para o porteiro, também filtráveis por departamento. |

## 3. Regras de negócio

| ID | Regra |
|---|---|
| RN01 | Matrícula de aluno e códigos de professor/atendente/porteiro são **únicos**. |
| RN02 | O aluno só pode ser cadastrado em uma **turma já existente** (pelo nome). |
| RN03 | Uma turma não pode ter **duas aulas sobrepostas** no mesmo dia. |
| RN04 | Um professor não pode ter **duas aulas ao mesmo tempo** em turmas diferentes. |
| RN05 | O departamento de uma liberação é o do **curso da turma** do aluno/turma liberada. |
| RN06 | Liberação **individual** sempre exige autorização do professor. |
| RN07 | Liberação de **turma** com categoria *Ausência do professor* **dispensa** o professor: nasce autorizada e vai direto para a portaria. As demais categorias exigem o professor. |
| RN08 | A portaria só libera a saída se as **duas confirmações** forem marcadas e um **porteiro responsável** for informado. |
| RN09 | Só se pode decidir uma etapa quando a liberação está **nessa etapa** (ex.: o porteiro não age antes do professor). |
| RN10 | Itens com **vínculos** (ex.: departamento com cursos) não podem ser excluídos. |

> **Ponto para validar com a escola:** a descrição original diz que a **secretaria** autoriza a saída.
> O protótipo de telas prevê também a autorização do **professor**. O projeto mantém as duas etapas
> (RN06/RN07). Se a escola preferir só a secretaria, basta mudar `exigeProfessor` no `LiberacaoService`.

## 4. Requisitos não funcionais

| ID | Requisito |
|---|---|
| RNF01 | Java 21, Spring Boot 3.5, Maven, JPA/Hibernate. |
| RNF02 | Banco H2 em arquivo (desenvolvimento) e MySQL (perfil `mysql`). |
| RNF03 | Interface em Thymeleaf reaproveitando o `style.css` do grupo (responsiva). |
| RNF04 | Arquitetura em camadas MVC: `controller` → `service` → `repository` → `model`, com `DTO` nos formulários. |
| RNF05 | Mensagens de erro de regra de negócio exibidas na própria tela. |
| RNF06 | *(Pendente)* Controle de acesso por perfil (login) — ver `PASSO_A_PASSO.md`. |

## 5. Casos de uso

| ID | Caso de uso | Ator | Resumo |
|---|---|---|---|
| UC01 | Gerenciar estrutura acadêmica | Admin | Departamentos, cursos, turmas e horários (RF01–RF04). |
| UC02 | Gerenciar pessoas | Admin | Alunos, professores, secretaria, porteiros (RF05–RF06). |
| UC03 | Emitir liberação individual | Secretaria | RF07, RF09. |
| UC04 | Emitir liberação de turma | Secretaria | RF08, RF09. |
| UC05 | Autorizar/recusar saída | Professor | RF10. |
| UC06 | Conferir e liberar saída | Porteiro | RF11. |
| UC07 | Consultar histórico | Admin / Secretaria | RF12. |

### UC03 — Emitir liberação individual (especificação textual)

- **Ator:** Secretaria. **Pré-condição:** aluno e atendente cadastrados.
- **Fluxo principal:**
  1. A secretaria abre *Emissão da Liberação*.
  2. Seleciona o aluno e o atendente, confere a data, escolhe o status inicial e escreve o motivo.
  3. Clica em *Emitir liberação*.
  4. O sistema valida os campos, identifica a turma do aluno, o professor da aula (pela grade) e grava a liberação como **Pendente**.
  5. O sistema volta ao histórico com a mensagem de sucesso e o número `DL-000X`.
- **Fluxos alternativos:** campo obrigatório vazio → a tela mostra o erro e mantém o formulário.
- **Pós-condição:** liberação aparece na fila do professor.

### UC04 — Emitir liberação de turma

- **Ator:** Secretaria. **Pré-condição:** turma e atendente cadastrados.
- **Fluxo principal:** escolhe turma, atendente, data, horário de saída, categoria, comprovação e motivo → o sistema grava.
  - Categoria *Ausência do professor* → status **Autorizada** (vai para a portaria).
  - Demais categorias → status **Pendente** (vai para o professor).

### UC05 — Autorizar/recusar saída

- **Ator:** Professor. **Pré-condição:** liberação *Pendente* ou *Em análise*.
- **Fluxo:** abre *Autorização do Professor* → seleciona *Analisar* → confere documento → *Autorizar saída* (status **Autorizada**) ou *Recusar autorização* (status **Recusada**).

### UC06 — Conferir e liberar saída

- **Ator:** Porteiro. **Pré-condição:** liberação **Autorizada**.
- **Fluxo:** abre *Autorização do Porteiro* → *Conferir* → seleciona o porteiro, marca as duas confirmações → *Autorizar saída* (**Saída liberada**) ou *Não liberar* (**Saída negada**).

## 6. Máquina de estados da liberação

```mermaid
stateDiagram-v2
    [*] --> PENDENTE : emissão (aluno / turma com professor)
    [*] --> AUTORIZADA : emissão de turma (ausência do professor)
    [*] --> EM_ANALISE : emissão com status "Em análise"
    PENDENTE --> AUTORIZADA : professor autoriza
    EM_ANALISE --> AUTORIZADA : professor autoriza
    PENDENTE --> RECUSADA : professor recusa
    EM_ANALISE --> RECUSADA : professor recusa
    AUTORIZADA --> SAIDA_LIBERADA : porteiro libera
    AUTORIZADA --> SAIDA_NEGADA : porteiro nega
```
