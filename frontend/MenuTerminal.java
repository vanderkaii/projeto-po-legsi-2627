package frontend;

import backend.Administrador;
import backend.Cientista;
import backend.Colonia;
import backend.Descoberta;
import backend.Engenheiro;
import backend.Explorador;
import backend.GestorColonia;
import backend.Habitante;
import backend.ListaColonias;
import backend.ListaDescobertas;
import backend.ListaMissoes;
import backend.ListaUtilizadores;
import backend.Login;
import backend.Missao;
import backend.Utilizador;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MenuTerminal
{
  private final Consola consola;
  private final ListaColonias listaColonias;
  private final ListaMissoes listaMissoes;
  private final ListaDescobertas listaDescobertas;
  private final ListaUtilizadores listaUtilizadores;
  private final Login login;

  public MenuTerminal(Consola consola, ListaColonias listaColonias, ListaMissoes listaMissoes,
      ListaDescobertas listaDescobertas, ListaUtilizadores listaUtilizadores, Login login)
  {
    if (consola == null || listaColonias == null || listaMissoes == null || listaDescobertas == null
        || listaUtilizadores == null || login == null)
      throw new IllegalArgumentException("Os serviços da aplicação são inválidos.");

    this.consola = consola;
    this.listaColonias = listaColonias;
    this.listaMissoes = listaMissoes;
    this.listaDescobertas = listaDescobertas;
    this.listaUtilizadores = listaUtilizadores;
    this.login = login;
  }

  public void iniciar()
  {
    consola.escrever("Sistema de Gestão de Colónias");
    consola.escrever("Conta inicial de administrador: admin@exemplo.pt / senhaAdmin");

    while (true)
    {
      int opcao = consola.lerInteiro(new String[] { "Iniciar sessão", "Sair" });
      if (opcao == 2)
        return;

      String email = consola.lerString("Email institucional:");
      String password = consola.lerString("Palavra-passe:");
      if (email.isBlank() || password.isBlank())
      {
        consola.escreverErro("Preencha o email e a palavra-passe.");
        continue;
      }

      Utilizador utilizador;
      try
      {
        utilizador = login.autenticar(email, password);
      } catch (IllegalArgumentException erro)
      {
        consola.escreverErro(erro.getMessage());
        continue;
      }

      if (utilizador == null)
      {
        consola.escreverErro("Email ou palavra-passe incorretos.");
        continue;
      }

      abrirMenu(utilizador);
    }
  }

  private void abrirMenu(Utilizador utilizador)
  {
    if (utilizador instanceof Administrador)
      menuAdministrador((Administrador) utilizador);
    else if (utilizador instanceof GestorColonia)
      menuGestor((GestorColonia) utilizador);
    else if (utilizador instanceof Habitante)
      menuHabitante((Habitante) utilizador);
    else
      consola.escreverErro("O tipo de conta não tem um menu associado.");
  }

  private void menuAdministrador(Administrador administrador)
  {
    consola.escrever("Sessão iniciada como administrador: " + administrador.getNome());

    while (true)
    {
      int opcao = consola.lerInteiro(
          new String[] { "Visão geral", "Colónias", "Habitantes e gestores", "Missões", "Terminar sessão" });
      switch (opcao)
      {
        case 1:
          mostrarPainelAdministrador();
          break;
        case 2:
          menuColonias(administrador);
          break;
        case 3:
          menuPessoas(administrador);
          break;
        case 4:
          listarMissoes(listaMissoes.getMissoes());
          break;
        case 5:
          return;
        default:
          throw new IllegalStateException("Opção de administrador inesperada.");
      }
    }
  }

  private void mostrarPainelAdministrador()
  {
    int habitantes = obterHabitantes().size();
    int gestores = obterGestores().size();
    int missoesEmCurso = 0;
    for (Missao missao : listaMissoes.getMissoes())
    {
      if (missao.getEstado() == Missao.EstadoMissao.EmCurso)
        missoesEmCurso++;
    }

    consola.escrever("Colónias: " + listaColonias.getColonias().size());
    consola.escrever("Habitantes: " + habitantes);
    consola.escrever("Gestores: " + gestores);
    consola.escrever("Missões em curso: " + missoesEmCurso);
    listarMissoes(listaMissoes.getMissoes());
  }

  private void menuColonias(Administrador administrador)
  {
    while (true)
    {
      int opcao = consola.lerInteiro(
          new String[] { "Listar colónias", "Criar colónia", "Editar colónia", "Remover colónia", "Voltar" });
      switch (opcao)
      {
        case 1:
          listarColonias();
          break;
        case 2:
          criarColonia(administrador);
          break;
        case 3:
          editarColonia(administrador);
          break;
        case 4:
          removerColonia(administrador);
          break;
        case 5:
          return;
        default:
          throw new IllegalStateException("Opção de colónias inesperada.");
      }
    }
  }

  private void listarColonias()
  {
    if (listaColonias.getColonias().isEmpty())
    {
      consola.escrever("Ainda não existem colónias.");
      return;
    }

    for (Colonia colonia : listaColonias.getColonias())
    {
      int missoesConcluidas = 0;
      for (Missao missao : listaMissoes.getMissoes())
      {
        if (missao.getColonia() == colonia && missao.getEstado() == Missao.EstadoMissao.Concluida)
          missoesConcluidas++;
      }

      consola.escrever(colonia.getId() + " | " + colonia.getNome() + " | " + colonia.getPlaneta()
          + " | habitantes: " + colonia.getHabitantes().size()
          + " | missões concluídas: " + missoesConcluidas);
    }
  }

  private void criarColonia(Administrador administrador)
  {
    String nome = consola.lerString("Nome da colónia:");
    String planeta = consola.lerString("Planeta:");
    try
    {
      administrador.criarColonia(nome, planeta);
    } catch (IllegalArgumentException | IllegalStateException erro)
    {
      mostrarErro(erro);
    }
  }

  private void editarColonia(Administrador administrador)
  {
    Colonia colonia = escolherColonia("Selecione a colónia:", listaColonias.getColonias());
    if (colonia == null)
      return;

    String nome = consola.lerString("Novo nome:");
    try
    {
      administrador.renomearColonia(colonia, nome);
    } catch (IllegalArgumentException | IllegalStateException erro)
    {
      mostrarErro(erro);
    }
  }

  private void removerColonia(Administrador administrador)
  {
    Colonia colonia = escolherColonia("Selecione a colónia:", listaColonias.getColonias());
    if (colonia == null)
      return;

    if (!confirmar("Remover " + colonia.getNome() + "?"))
      return;

    try
    {
      administrador.removerColonia(colonia);
    } catch (IllegalArgumentException | IllegalStateException erro)
    {
      mostrarErro(erro);
    }
  }

  private void menuPessoas(Administrador administrador)
  {
    while (true)
    {
      int opcao = consola.lerInteiro(
          new String[] { "Listar habitantes e gestores", "Adicionar pessoa", "Editar pessoa", "Remover pessoa", "Voltar" });
      switch (opcao)
      {
        case 1:
          listarPessoas();
          break;
        case 2:
          adicionarPessoa(administrador);
          break;
        case 3:
          editarPessoa(administrador);
          break;
        case 4:
          removerPessoa(administrador);
          break;
        case 5:
          return;
        default:
          throw new IllegalStateException("Opção de pessoas inesperada.");
      }
    }
  }

  private void listarPessoas()
  {
    List<Utilizador> pessoas = obterPessoasGeriveis();
    if (pessoas.isEmpty())
    {
      consola.escrever("Ainda não existem habitantes ou gestores.");
      return;
    }

    for (Utilizador utilizador : pessoas)
      consola.escrever(rotuloUtilizador(utilizador));
  }

  private void adicionarPessoa(Administrador administrador)
  {
    int tipo = consola.lerInteiro(new String[] { "Habitante", "Gestor", "Cancelar" });
    if (tipo == 3)
      return;

    String nome = consola.lerString("Nome completo:");
    String email = consola.lerString("Email institucional:");
    String password = consola.lerString("Palavra-passe:");

    if (tipo == 2)
    {
      try
      {
        administrador.adicionarGestor(new GestorColonia(nome, email, password, listaMissoes));
      } catch (IllegalArgumentException | IllegalStateException erro)
      {
        mostrarErro(erro);
      }
      return;
    }

    int profissao = consola.lerInteiro(new String[] { "Cientista", "Engenheiro", "Explorador" });
    String campoEspecifico = "";
    if (profissao == 1)
      campoEspecifico = consola.lerString("Área científica:");
    else if (profissao == 2)
      campoEspecifico = consola.lerString("Especialidade técnica:");

    Colonia colonia = escolherColonia("Selecione a colónia:", listaColonias.getColonias());
    if (colonia == null)
    {
      consola.escreverErro("Crie uma colónia antes de registar um habitante.");
      return;
    }

    String valorEspecifico = campoEspecifico;
    try
    {
      Habitante habitante;
      if (profissao == 1)
        habitante = new Cientista(nome, email, password, valorEspecifico);
      else if (profissao == 2)
        habitante = new Engenheiro(nome, email, password, valorEspecifico);
      else
        habitante = new Explorador(nome, email, password);
      administrador.adicionarHabitanteColonia(colonia, habitante);
    } catch (IllegalArgumentException | IllegalStateException erro)
    {
      mostrarErro(erro);
    }
  }

  private void editarPessoa(Administrador administrador)
  {
    Utilizador utilizador = escolherUtilizador("Selecione a pessoa:", obterPessoasGeriveis());
    if (utilizador == null)
      return;

    Colonia novaColonia = null;
    if (utilizador instanceof Habitante && confirmar("Alterar a colónia do habitante?"))
    {
      List<Colonia> coloniasDisponiveis = new ArrayList<>(listaColonias.getColonias());
      coloniasDisponiveis.remove(((Habitante) utilizador).getColonia());
      novaColonia = escolherColonia("Selecione a nova colónia:", coloniasDisponiveis);
      if (novaColonia == null)
        return;
    }

    String nome = consola.lerString("Novo nome (Enter para manter):");
    String email = consola.lerString("Novo email (Enter para manter):");
    String password = consola.lerString("Nova palavra-passe (Enter para manter):");
    String campoEspecifico = "";
    if (utilizador instanceof Cientista)
      campoEspecifico = consola.lerString("Nova área científica (Enter para manter):");
    else if (utilizador instanceof Engenheiro)
      campoEspecifico = consola.lerString("Nova especialidade técnica (Enter para manter):");

    Colonia coloniaSelecionada = novaColonia;
    String valorEspecifico = campoEspecifico;
    try
    {
      if (coloniaSelecionada != null)
      {
        Habitante habitante = (Habitante) utilizador;
        if (habitante.getColonia() == null)
          administrador.adicionarHabitanteColonia(coloniaSelecionada, habitante);
        else
          administrador.moverHabitanteColonia(habitante, coloniaSelecionada);
      }

      if (!email.isBlank())
        listaUtilizadores.alterarEmail(utilizador, email);
      if (!nome.isBlank())
        utilizador.setNome(nome);
      if (!password.isBlank())
        utilizador.setPassword(password);
      if (utilizador instanceof Cientista && !valorEspecifico.isBlank())
        ((Cientista) utilizador).setAreaCientifica(valorEspecifico);
      else if (utilizador instanceof Engenheiro && !valorEspecifico.isBlank())
        ((Engenheiro) utilizador).setEspecialidadeTecnica(valorEspecifico);
    } catch (IllegalArgumentException | IllegalStateException erro)
    {
      mostrarErro(erro);
    }
  }

  private void removerPessoa(Administrador administrador)
  {
    Utilizador utilizador = escolherUtilizador("Selecione a pessoa:", obterPessoasGeriveis());
    if (utilizador == null || !confirmar("Remover " + utilizador.getNome() + "?"))
      return;

    try
    {
      if (utilizador instanceof GestorColonia)
        administrador.removerGestor((GestorColonia) utilizador);
      else if (utilizador instanceof Habitante)
        administrador.removerHabitante((Habitante) utilizador);
    } catch (IllegalArgumentException | IllegalStateException erro)
    {
      mostrarErro(erro);
    }
  }

  private void menuGestor(GestorColonia gestor)
  {
    consola.escrever("Sessão iniciada como gestor: " + gestor.getNome());

    while (true)
    {
      int opcao = consola.lerInteiro(
          new String[] { "Visão geral", "Missões", "Habitantes", "Descobertas", "Terminar sessão" });
      switch (opcao)
      {
        case 1:
          mostrarPainelGestor(gestor);
          break;
        case 2:
          menuMissoesGestor(gestor);
          break;
        case 3:
          listarHabitantes();
          break;
        case 4:
          listarDescobertasGestor(gestor);
          break;
        case 5:
          return;
        default:
          throw new IllegalStateException("Opção de gestor inesperada.");
      }
    }
  }

  private void mostrarPainelGestor(GestorColonia gestor)
  {
    List<Missao> missoes = obterMissoesDoGestor(gestor);
    int emCurso = 0;
    int concluidas = 0;
    for (Missao missao : missoes)
    {
      if (missao.getEstado() == Missao.EstadoMissao.EmCurso)
        emCurso++;
      else if (missao.getEstado() == Missao.EstadoMissao.Concluida)
        concluidas++;
    }

    consola.escrever("Missões supervisionadas: " + missoes.size());
    consola.escrever("Em curso: " + emCurso);
    consola.escrever("Concluídas: " + concluidas);
    listarMissoes(missoes);
  }

  private void menuMissoesGestor(GestorColonia gestor)
  {
    while (true)
    {
      int opcao = consola.lerInteiro(new String[] {
          "Listar missões supervisionadas", "Criar missão", "Editar missão", "Gerir participantes",
          "Alterar estado", "Registar descoberta", "Voltar"
      });
      switch (opcao)
      {
        case 1:
          listarMissoes(obterMissoesDoGestor(gestor));
          break;
        case 2:
          criarMissao(gestor);
          break;
        case 3:
          editarMissao(gestor);
          break;
        case 4:
          gerirParticipantes(gestor);
          break;
        case 5:
          alterarEstadoMissao(gestor);
          break;
        case 6:
          registarDescoberta(gestor);
          break;
        case 7:
          return;
        default:
          throw new IllegalStateException("Opção de missões inesperada.");
      }
    }
  }

  private void criarMissao(GestorColonia gestor)
  {
    Colonia colonia = escolherColonia("Selecione a colónia:", listaColonias.getColonias());
    if (colonia == null)
      return;

    List<Habitante> candidatos = new ArrayList<>(colonia.getHabitantes());
    Habitante primeiroParticipante = escolherHabitante("Selecione pelo menos um participante:", candidatos);
    if (primeiroParticipante == null)
    {
      consola.escreverErro("A colónia precisa de ter habitantes para criar uma missão.");
      return;
    }

    String designacao = consola.lerString("Designação da missão:");
    String objetivo = consola.lerString("Objetivo da missão:");
    try
    {
      Missao missao = new Missao(designacao, objetivo, gestor, colonia, listaMissoes);
      gestor.adicionarParticipante(primeiroParticipante, missao);
      candidatos.remove(primeiroParticipante);

      while (!candidatos.isEmpty() && confirmar("Adicionar mais um participante?"))
      {
        Habitante participante = escolherHabitante("Selecione o participante:", candidatos);
        if (participante == null)
          break;
        gestor.adicionarParticipante(participante, missao);
        candidatos.remove(participante);
      }

      consola.escrever("Missão criada: " + rotuloMissao(missao));
    } catch (IllegalArgumentException | IllegalStateException erro)
    {
      mostrarErro(erro);
    }
  }

  private void editarMissao(GestorColonia gestor)
  {
    Missao missao = escolherMissao("Selecione a missão:", obterMissoesDoGestor(gestor));
    if (missao == null)
      return;

    String designacao = consola.lerString("Nova designação (Enter para manter):");
    String objetivo = consola.lerString("Novo objetivo (Enter para manter):");
    Colonia novaColonia = null;
    if (confirmar("Alterar a colónia da missão?"))
    {
      if (missao.getEstado() != Missao.EstadoMissao.Planeada)
      {
        consola.escreverErro("Só é possível alterar a colónia de uma missão planeada.");
        return;
      }

      List<Colonia> coloniasDisponiveis = new ArrayList<>(listaColonias.getColonias());
      coloniasDisponiveis.remove(missao.getColonia());
      novaColonia = escolherColonia("Selecione a nova colónia:", coloniasDisponiveis);
      if (novaColonia == null)
        return;

      if (!participantesValidos(missao).isEmpty()
          && !confirmar("A alteração remove os participantes atuais. Continuar?"))
        return;
    }

    Colonia coloniaAtualizada = novaColonia;
    try
    {
      if (!designacao.isBlank())
        gestor.mudarDesignacao(designacao, missao);
      if (!objetivo.isBlank())
        gestor.mudarObjetivo(objetivo, missao);
      if (coloniaAtualizada != null)
        gestor.mudarColoniaDaMissao(coloniaAtualizada, missao);
    } catch (IllegalArgumentException | IllegalStateException erro)
    {
      mostrarErro(erro);
    }
  }

  private void gerirParticipantes(GestorColonia gestor)
  {
    Missao missao = escolherMissao("Selecione a missão:", obterMissoesDoGestor(gestor));
    if (missao == null)
      return;

    int opcao = consola.lerInteiro(new String[] { "Adicionar participante", "Remover participante", "Voltar" });
    if (opcao == 3)
      return;

    if (opcao == 1)
    {
      List<Habitante> candidatos = new ArrayList<>();
      for (Habitante habitante : missao.getColonia().getHabitantes())
      {
        if (!missao.getEquipaParticipante().contains(habitante))
          candidatos.add(habitante);
      }

      Habitante habitante = escolherHabitante("Selecione o habitante:", candidatos);
      if (habitante != null)
      {
        try
        {
          gestor.adicionarParticipante(habitante, missao);
        } catch (IllegalArgumentException | IllegalStateException erro)
        {
          mostrarErro(erro);
        }
      }
      return;
    }

    List<Habitante> participantes = participantesValidos(missao);
    Habitante habitante = escolherHabitante("Selecione o participante:", participantes);
    if (habitante != null)
    {
      try
      {
        gestor.removerParticipante(habitante, missao);
      } catch (IllegalArgumentException | IllegalStateException erro)
      {
        mostrarErro(erro);
      }
    }
  }

  private void alterarEstadoMissao(GestorColonia gestor)
  {
    int opcao = consola.lerInteiro(new String[] { "Iniciar missão planeada", "Concluir missão em curso", "Voltar" });
    if (opcao == 3)
      return;

    List<Missao> elegiveis = new ArrayList<>();
    Missao.EstadoMissao estadoPretendido = opcao == 1
        ? Missao.EstadoMissao.Planeada
        : Missao.EstadoMissao.EmCurso;
    for (Missao missao : obterMissoesDoGestor(gestor))
    {
      if (missao.getEstado() == estadoPretendido)
        elegiveis.add(missao);
    }

    Missao missao = escolherMissao("Selecione a missão:", elegiveis);
    if (missao == null)
      return;

    try
    {
      if (opcao == 1)
        gestor.iniciarMissao(missao);
      else
        gestor.concluirMissao(missao);
      consola.escrever("Estado atualizado: " + missao.getEstado());
    } catch (IllegalArgumentException | IllegalStateException erro)
    {
      mostrarErro(erro);
    }
  }

  private void registarDescoberta(GestorColonia gestor)
  {
    List<Missao> emCurso = new ArrayList<>();
    for (Missao missao : obterMissoesDoGestor(gestor))
    {
      if (missao.getEstado() == Missao.EstadoMissao.EmCurso)
        emCurso.add(missao);
    }

    Missao missao = escolherMissao("Selecione a missão em curso:", emCurso);
    if (missao == null)
      return;

    Habitante responsavel = escolherHabitante("Selecione o habitante responsável:", participantesValidos(missao));
    if (responsavel == null)
      return;

    String tipo = consola.lerString("Tipo de descoberta:");
    String dataTexto = consola.lerString("Data (AAAA-MM-DD):");
    String descricao = consola.lerString("Descrição:");
    LocalDate data;
    try
    {
      data = LocalDate.parse(dataTexto);
    } catch (java.time.format.DateTimeParseException erro)
    {
      consola.escreverErro("Data inválida. Use o formato AAAA-MM-DD.");
      return;
    }

    LocalDate dataDescoberta = data;
    try
    {
      Descoberta descoberta = new Descoberta(missao, responsavel, tipo, dataDescoberta, descricao);
      listaDescobertas.adicionarDescoberta(descoberta);
      consola.escrever("Descoberta registada: " + descoberta.getId());
    } catch (IllegalArgumentException | IllegalStateException erro)
    {
      mostrarErro(erro);
    }
  }

  private void listarHabitantes()
  {
    List<Habitante> habitantes = obterHabitantes();
    if (habitantes.isEmpty())
    {
      consola.escrever("Ainda não existem habitantes.");
      return;
    }

    for (Habitante habitante : habitantes)
      consola.escrever(rotuloHabitante(habitante));
  }

  private void listarDescobertasGestor(GestorColonia gestor)
  {
    boolean encontrou = false;
    for (Descoberta descoberta : listaDescobertas.getDescobertas())
    {
      Missao missao = descoberta.getMissaoAssociada();
      if (missao != null && missao.getGestor() == gestor)
      {
        consola.escrever(descoberta.getId() + " | " + descoberta.getTipo() + " | "
            + descoberta.getData() + " | " + descoberta.getDescricao());
        encontrou = true;
      }
    }

    if (!encontrou)
      consola.escrever("Ainda não existem descobertas nas tuas missões.");
  }

  private void listarDescobertasHabitante(Habitante habitante)
  {
    boolean encontrou = false;
    for (Descoberta descoberta : listaDescobertas.getDescobertas())
    {
      if (descoberta.getHabitanteResponsavel() == habitante)
      {
        consola.escrever(descoberta.getId() + " | " + descoberta.getTipo() + " | "
            + descoberta.getData() + " | " + descoberta.getDescricao());
        encontrou = true;
      }
    }

    if (!encontrou)
      consola.escrever("Ainda não tens descobertas registadas.");
  }

  private void menuHabitante(Habitante habitante)
  {
    consola.escrever("Sessão iniciada como habitante: " + habitante.getNome());

    while (true)
    {
      int opcao = consola.lerInteiro(new String[] {
          "Visão geral", "Missões", "Descobertas", "Os meus dados", "Terminar sessão"
      });
      switch (opcao)
      {
        case 1:
          mostrarAreaPessoal(habitante);
          break;
        case 2:
          menuMissoesHabitante(habitante);
          break;
        case 3:
          listarDescobertasHabitante(habitante);
          break;
        case 4:
          editarDadosPessoais(habitante);
          break;
        case 5:
          return;
        default:
          throw new IllegalStateException("Opção de habitante inesperada.");
      }
    }
  }

  private void mostrarAreaPessoal(Habitante habitante)
  {
    int missoesParticipadas = 0;
    int missoesConcluidas = 0;
    int descobertas = 0;
    for (Missao missao : listaMissoes.getMissoes())
    {
      if (missao.getEquipaParticipante().contains(habitante))
      {
        missoesParticipadas++;
        if (missao.getEstado() == Missao.EstadoMissao.Concluida)
          missoesConcluidas++;
      }
    }
    for (Descoberta descoberta : listaDescobertas.getDescobertas())
    {
      if (descoberta.getHabitanteResponsavel() == habitante)
        descobertas++;
    }

    consola.escrever("ID: " + habitante.getId());
    consola.escrever("Nome: " + habitante.getNome());
    consola.escrever("Email: " + habitante.getEmail());
    consola.escrever("Profissão: " + habitante.getProfissao());
    if (habitante instanceof Cientista)
      consola.escrever("Área científica: " + ((Cientista) habitante).getAreaCientifica());
    else if (habitante instanceof Engenheiro)
      consola.escrever("Especialidade técnica: " + ((Engenheiro) habitante).getEspecialidadeTecnica());
    consola.escrever("Colónia: "
        + (habitante.getColonia() == null ? "sem colónia" : habitante.getColonia().getNome()));
    consola.escrever("Missões realizadas: " + missoesParticipadas);
    consola.escrever("Missões concluídas: " + missoesConcluidas);
    consola.escrever("Descobertas registadas: " + descobertas);
  }

  private void menuMissoesHabitante(Habitante habitante)
  {
    int opcao = consola.lerInteiro(
        new String[] { "Todas", "Planeadas", "Em curso", "Concluídas", "Voltar" });
    if (opcao == 5)
      return;

    List<Missao> missoes = new ArrayList<>();
    for (Missao missao : listaMissoes.getMissoes())
    {
      if (!missao.getEquipaParticipante().contains(habitante))
        continue;

      if (opcao == 1
          || (opcao == 2 && missao.getEstado() == Missao.EstadoMissao.Planeada)
          || (opcao == 3 && missao.getEstado() == Missao.EstadoMissao.EmCurso)
          || (opcao == 4 && missao.getEstado() == Missao.EstadoMissao.Concluida))
        missoes.add(missao);
    }

    listarMissoes(missoes);
  }

  private void editarDadosPessoais(Habitante habitante)
  {
    consola.escrever("ID: " + habitante.getId());
    consola.escrever("Nome: " + habitante.getNome());
    consola.escrever("Email: " + habitante.getEmail());
    consola.escrever("Tipo: " + habitante.getProfissao());

    String nome = consola.lerString("Novo nome (Enter para manter):");
    String email = consola.lerString("Novo email (Enter para manter):");
    String password = consola.lerString("Nova palavra-passe (Enter para manter):");
    String campoEspecifico = "";
    if (habitante instanceof Cientista)
      campoEspecifico = consola.lerString("Nova área científica (Enter para manter):");
    else if (habitante instanceof Engenheiro)
      campoEspecifico = consola.lerString("Nova especialidade técnica (Enter para manter):");

    String valorEspecifico = campoEspecifico;
    try
    {
      if (!email.isBlank())
        listaUtilizadores.alterarEmail(habitante, email);
      if (!nome.isBlank())
        habitante.setNome(nome);
      if (!password.isBlank())
        habitante.setPassword(password);
      if (habitante instanceof Cientista && !valorEspecifico.isBlank())
        ((Cientista) habitante).setAreaCientifica(valorEspecifico);
      else if (habitante instanceof Engenheiro && !valorEspecifico.isBlank())
        ((Engenheiro) habitante).setEspecialidadeTecnica(valorEspecifico);
    } catch (IllegalArgumentException | IllegalStateException erro)
    {
      mostrarErro(erro);
    }
  }

  private void listarMissoes(List<Missao> missoes)
  {
    if (missoes.isEmpty())
    {
      consola.escrever("Ainda não existem missões.");
      return;
    }

    for (Missao missao : missoes)
      consola.escrever(rotuloMissao(missao));
  }

  private List<Missao> obterMissoesDoGestor(GestorColonia gestor)
  {
    List<Missao> missoes = new ArrayList<>();
    for (Missao missao : listaMissoes.getMissoes())
    {
      if (missao.getGestor() == gestor)
        missoes.add(missao);
    }
    return missoes;
  }

  private List<Habitante> participantesValidos(Missao missao)
  {
    List<Habitante> participantes = new ArrayList<>();
    for (Habitante habitante : missao.getEquipaParticipante())
    {
      if (habitante != null)
        participantes.add(habitante);
    }
    return participantes;
  }

  private List<Habitante> obterHabitantes()
  {
    List<Habitante> habitantes = new ArrayList<>();
    for (Utilizador utilizador : listaUtilizadores.getUtilizadores())
    {
      if (utilizador instanceof Habitante)
        habitantes.add((Habitante) utilizador);
    }
    return habitantes;
  }

  private List<GestorColonia> obterGestores()
  {
    List<GestorColonia> gestores = new ArrayList<>();
    for (Utilizador utilizador : listaUtilizadores.getUtilizadores())
    {
      if (utilizador instanceof GestorColonia)
        gestores.add((GestorColonia) utilizador);
    }
    return gestores;
  }

  private List<Utilizador> obterPessoasGeriveis()
  {
    List<Utilizador> pessoas = new ArrayList<>();
    for (Utilizador utilizador : listaUtilizadores.getUtilizadores())
    {
      if (utilizador instanceof Habitante || utilizador instanceof GestorColonia)
        pessoas.add(utilizador);
    }
    return pessoas;
  }

  private String rotuloUtilizador(Utilizador utilizador)
  {
    String id = utilizador instanceof Habitante
        ? ((Habitante) utilizador).getId()
        : ((GestorColonia) utilizador).getId();
    String tipo = utilizador instanceof Habitante
        ? ((Habitante) utilizador).getProfissao()
        : "Gestor";
    return id + " | " + utilizador.getNome() + " | " + utilizador.getEmail() + " | " + tipo;
  }

  private String rotuloHabitante(Habitante habitante)
  {
    return habitante.getId() + " | " + habitante.getNome() + " | " + habitante.getProfissao();
  }

  private String rotuloColonia(Colonia colonia)
  {
    return colonia.getId() + " | " + colonia.getNome() + " | " + colonia.getPlaneta();
  }

  private String rotuloMissao(Missao missao)
  {
    String colonia = missao.getColonia() == null ? "sem colónia" : missao.getColonia().getNome();
    return missao.getId() + " | " + missao.getDesignacao() + " | " + colonia + " | "
        + missao.getEstado() + " | participantes: " + participantesValidos(missao).size();
  }

  private Colonia escolherColonia(String mensagem, List<Colonia> opcoes)
  {
    String[] descricoes = new String[opcoes.size()];
    for (int i = 0; i < opcoes.size(); i++)
      descricoes[i] = rotuloColonia(opcoes.get(i));

    int indice = escolherIndice(mensagem, descricoes);
    if (indice < 0)
      return null;
    return opcoes.get(indice);
  }

  private Utilizador escolherUtilizador(String mensagem, List<Utilizador> opcoes)
  {
    String[] descricoes = new String[opcoes.size()];
    for (int i = 0; i < opcoes.size(); i++)
      descricoes[i] = rotuloUtilizador(opcoes.get(i));

    int indice = escolherIndice(mensagem, descricoes);
    if (indice < 0)
      return null;
    return opcoes.get(indice);
  }

  private Habitante escolherHabitante(String mensagem, List<Habitante> opcoes)
  {
    String[] descricoes = new String[opcoes.size()];
    for (int i = 0; i < opcoes.size(); i++)
      descricoes[i] = rotuloHabitante(opcoes.get(i));

    int indice = escolherIndice(mensagem, descricoes);
    if (indice < 0)
      return null;
    return opcoes.get(indice);
  }

  private Missao escolherMissao(String mensagem, List<Missao> opcoes)
  {
    String[] descricoes = new String[opcoes.size()];
    for (int i = 0; i < opcoes.size(); i++)
      descricoes[i] = rotuloMissao(opcoes.get(i));

    int indice = escolherIndice(mensagem, descricoes);
    if (indice < 0)
      return null;
    return opcoes.get(indice);
  }

  private int escolherIndice(String mensagem, String[] opcoes)
  {
    if (opcoes.length == 0)
    {
      consola.escreverErro("Não existem opções disponíveis.");
      return -1;
    }

    consola.escrever(mensagem);
    return consola.lerInteiro(opcoes) - 1;
  }

  private boolean confirmar(String mensagem)
  {
    consola.escrever(mensagem);
    return consola.lerInteiro(new String[] { "Sim", "Não" }) == 1;
  }

  private void mostrarErro(RuntimeException erro)
  {
    consola.escreverErro(erro.getMessage());
  }
}
