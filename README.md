# Gestão de Colónias

Projeto de grupo de **Programação com Objetos** (LEGSI, 2.º ano, 2026/2027), Turno PL2, Grupo 14.

Programa em Java, com interface em modo de texto, para gerir colónias humanas em diferentes planetas: os seus habitantes, as missões de exploração e as descobertas feitas nessas missões. Há três perfis de utilizador (administrador, gestor de colónia e habitante), cada um com o seu menu.

O relatório (`Relatorio.pdf`) tem a tabela de funcionalidades implementadas e não implementadas e a descrição das classes.

## Requisitos

- **Java 17 ou superior** (JDK, para compilar).

## Compilar e executar

Na pasta raiz do projeto (a que contém `backend/` e `frontend/`):

```
javac -encoding UTF-8 -d out backend/*.java frontend/*.java
java -cp out frontend.Main
```

Os comandos são os mesmos em Windows (PowerShell ou Linha de Comandos), Linux e macOS. Os ficheiros compilados ficam na pasta `out/`.

## Primeira utilização

Na primeira execução o sistema começa vazio, só com a conta de administrador:

| Email | Palavra-passe |
|---|---|
| `admin@colonias.pt` | `admin` |

A partir desta conta criam-se colónias, gestores e habitantes. Os gestores e habitantes entram depois com o email e a palavra-passe definidos pelo administrador.

Ordem sugerida para experimentar o programa:

1. **Administrador**: criar uma colónia, um gestor e alguns habitantes nessa colónia.
2. **Gestor**: criar uma missão, escolher os participantes, iniciá-la, registar descobertas e concluí-la.
3. **Habitante**: consultar a área pessoal, as missões e as descobertas.

Os menus usam-se escrevendo o número da opção e carregando em Enter. Nos campos de edição, deixar em branco (só Enter) mantém o valor atual.

## Perfis e funcionalidades

**Administrador**
- Visão geral: número de colónias, habitantes, gestores e missões em curso.
- Colónias: listar, criar, renomear e remover.
- Habitantes e gestores: listar, adicionar, editar (incluindo mudar um habitante de colónia) e remover.
- Missões: consultar todas as missões do sistema.
- Os meus dados: alterar nome, email e palavra-passe.

**Gestor de colónia**
- Visão geral: missões supervisionadas, em curso e concluídas.
- Missões: listar, ver detalhes, criar, editar, gerir participantes, iniciar e concluir, registar descobertas.
- Consultar todos os habitantes e as descobertas das missões que supervisiona.
- Os meus dados.

**Habitante** (Cientista, Engenheiro ou Explorador)
- Área pessoal com estatísticas: missões realizadas e descobertas registadas.
- Missões em que participa, com filtro por estado.
- As suas descobertas.
- Os meus dados (no Cientista e no Engenheiro, também a área científica ou a especialidade técnica).

## Regras principais

- Os IDs são gerados automaticamente (`C1`, `G1`, `H1`, `M1`, `D1`, ...).
- O email é único no sistema. Não distingue maiúsculas de minúsculas e não pode ter espaços.
- Uma missão passa por três estados: **Planeada → Em curso → Concluída**.
  - A equipa só pode ser alterada enquanto a missão está planeada, e só com habitantes da colónia da missão.
  - Uma missão só pode ser iniciada com pelo menos um participante.
  - As descobertas só são registadas em missões em curso, e o responsável tem de fazer parte da equipa.
  - Uma missão concluída já não pode ser editada.
- Cada gestor só gere as missões que supervisiona.
- Não é possível remover habitantes, gestores ou colónias envolvidos em missões planeadas ou em curso. As missões concluídas ficam como histórico, mesmo depois de se removerem as pessoas ou a colónia.
- Ao remover uma colónia com habitantes, o programa pede confirmação e remove-os também.

## Dados

- O estado do sistema é gravado no ficheiro `dados.dat`, na pasta a partir da qual o programa é executado. É gravado depois de cada ação e ao sair, e carregado automaticamente no arranque.
- **Para começar do zero, basta apagar o `dados.dat`.**
- Se o ficheiro não puder ser lido, o programa muda-lhe o nome (`dados.dat.invalido-...`), para não o perder, e começa sem dados.

## Estrutura do projeto

```
backend/    Lógica do sistema: utilizadores, colónias, missões, descobertas,
            regras de negócio, exceções e gravação em ficheiro (Sistema é a classe central).
frontend/   Interface em modo de texto: Main (ponto de entrada), Consola e um menu por perfil.
uml.puml        Diagrama de classes (código-fonte PlantUML).
uml_final.png   Diagrama de classes (imagem).
uml_final.svg   Diagrama de classes (vetorial; abre no browser e permite zoom).
Relatorio.pdf   Relatório do projeto.
```

O `backend` não depende do `frontend`: toda a leitura e escrita no ecrã está no `frontend`, e os erros do utilizador chegam aos menus como exceções (`SistemaException` e subclasses), que os menus apanham e mostram.
