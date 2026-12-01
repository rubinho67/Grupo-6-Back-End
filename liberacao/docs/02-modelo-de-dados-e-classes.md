# Modelo de Dados (DER) e Diagrama de Classes

> Os diagramas abaixo estão em **Mermaid**: o GitHub renderiza automaticamente, e você também
> pode colar em <https://mermaid.live> para exportar PNG/SVG para o relatório.
> Eles refletem exatamente as entidades JPA do pacote `br.com.ifmt.liberacao.model`.

## 1. DER (modelo relacional)

```mermaid
erDiagram
    DEPARTAMENTO ||--o{ CURSO : "possui"
    CURSO ||--o{ TURMA : "possui"
    TURMA ||--o{ ALUNO : "tem"
    TURMA ||--o{ HORARIO : "tem grade"
    PROFESSOR |o--o{ HORARIO : "leciona"
    DEPARTAMENTO |o--o{ PROFESSOR : "lota"
    DEPARTAMENTO |o--o{ SECRETARIA : "lota"
    TURMA |o--o{ PROFESSOR : "turma principal"
    TURMA ||--o{ LIBERACAO : "recebe"
    ALUNO |o--o{ LIBERACAO : "individual"
    SECRETARIA ||--o{ LIBERACAO : "emite"
    PROFESSOR |o--o{ LIBERACAO : "responsavel"
    PORTEIRO |o--o{ LIBERACAO : "confere"

    DEPARTAMENTO {
        bigint id PK
        varchar nome UK
        varchar sigla
    }
    CURSO {
        bigint id PK
        varchar nome
        bigint departamento_id FK
    }
    TURMA {
        bigint id PK
        varchar nome UK
        varchar turno
        bigint curso_id FK
    }
    ALUNO {
        bigint id PK
        varchar matricula UK
        varchar nome
        date data_nascimento
        varchar responsavel
        varchar telefone
        bigint turma_id FK
    }
    PROFESSOR {
        bigint id PK
        varchar codigo UK
        varchar nome
        varchar disciplina
        varchar email
        bigint turma_principal_id FK
        bigint departamento_id FK
    }
    SECRETARIA {
        bigint id PK
        varchar codigo UK
        varchar nome
        varchar cargo
        varchar telefone
        varchar email
        bigint departamento_id FK
    }
    PORTEIRO {
        bigint id PK
        varchar codigo UK
        varchar nome
        varchar cargo
        varchar telefone
    }
    HORARIO {
        bigint id PK
        varchar dia_semana
        time hora_inicio
        time hora_fim
        varchar disciplina
        bigint turma_id FK
        bigint professor_id FK
    }
    LIBERACAO {
        bigint id PK
        varchar tipo
        varchar categoria
        date data_emissao
        time horario_saida
        varchar motivo
        varchar comprovacao
        varchar status
        boolean exige_professor
        datetime professor_decisao_em
        datetime porteiro_decisao_em
        datetime criado_em
        bigint aluno_id FK
        bigint turma_id FK
        bigint atendente_id FK
        bigint professor_responsavel_id FK
        bigint porteiro_id FK
    }
```

**Script DDL:** o Hibernate gera as tabelas (`spring.jpa.hibernate.ddl-auto=update`). Para entregar o
script ao professor, suba o projeto uma vez e, no **H2 Console** (`/h2-console`), execute
`SCRIPT TO 'ddl.sql'` — ou copie o SQL que aparece no terminal (`show-sql=true`). Commite o arquivo em `docs/`.

## 2. Diagrama de classes de domínio

```mermaid
classDiagram
    class Departamento { Long id; String nome; String sigla }
    class Curso { Long id; String nome }
    class Turma { Long id; String nome; Turno turno }
    class Aluno { Long id; String matricula; String nome; LocalDate dataNascimento; String responsavel; String telefone }
    class Professor { Long id; String codigo; String nome; String disciplina; String email }
    class Secretaria { Long id; String codigo; String nome; String cargo; String telefone; String email }
    class Porteiro { Long id; String codigo; String nome; String cargo; String telefone }
    class Horario { Long id; DiaSemana diaSemana; LocalTime horaInicio; LocalTime horaFim; String disciplina }
    class Liberacao {
        Long id
        TipoLiberacao tipo
        CategoriaLiberacao categoria
        LocalDate dataEmissao
        LocalTime horarioSaida
        String motivo
        String comprovacao
        StatusLiberacao status
        boolean exigeProfessor
    }

    Departamento "1" --> "*" Curso
    Curso "1" --> "*" Turma
    Turma "1" --> "*" Aluno
    Turma "1" --> "*" Horario
    Professor "0..1" --> "*" Horario
    Departamento "0..1" --> "*" Professor
    Departamento "0..1" --> "*" Secretaria
    Turma "1" --> "*" Liberacao
    Aluno "0..1" --> "*" Liberacao
    Secretaria "1" --> "*" Liberacao : atendente
    Professor "0..1" --> "*" Liberacao : responsavel
    Porteiro "0..1" --> "*" Liberacao : conferiu
```

## 3. Arquitetura em camadas (apostila, cap. 4)

```mermaid
flowchart LR
    V[Thymeleaf<br/>templates/*.html] --> C[Controller<br/>@Controller]
    C --> S[Service<br/>@Service<br/>regras de negócio]
    S --> R[Repository<br/>JpaRepository]
    R --> M[(Model / @Entity<br/>H2 ou MySQL)]
    C -. usa .-> D[DTO<br/>dados do formulário]
    S -. converte .-> D
```

| Camada | Pacote | O que faz neste projeto |
|---|---|---|
| Model | `model` | Entidades JPA e enums (`StatusLiberacao`, `DiaSemana`...). |
| Repository | `repository` | Interfaces `JpaRepository` com consultas derivadas (`findByMatricula`...). |
| Service | `service` | Validações, regras (conflito de horários, fluxo da liberação). |
| DTO | `DTO` | Objetos dos formulários (`AlunoDTO`, `LiberacaoDTO`...) e `ListaView` (tabelas). |
| Controller | `controller` | Rotas HTTP; chamam o Service e devolvem a View. |
| View | `resources/templates` | HTML com Thymeleaf; CSS em `resources/static`. |
