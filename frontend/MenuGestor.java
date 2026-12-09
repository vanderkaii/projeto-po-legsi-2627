package frontend;

import backend.Colonia;
import backend.Descoberta;
import backend.GestorColonia;
import backend.Habitante;
import backend.ListaColonias;
import backend.ListaDescobertas;
import backend.ListaMissoes;
import backend.ListaUtilizadores;
import backend.Missao;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MenuGestor extends MenuBase
{
  MenuGestor(Consola consola, ListaColonias listaColonias, ListaMissoes listaMissoes,
      ListaDescobertas listaDescobertas, ListaUtilizadores listaUtilizadores)
  {
    super(consola, listaColonias, listaMissoes, listaDescobertas, listaUtilizadores);
  }

  public void iniciar(GestorColonia gestor)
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
      consola.escreverErro(erro.getMessage());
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
      consola.escreverErro(erro.getMessage());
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
          consola.escreverErro(erro.getMessage());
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
        consola.escreverErro(erro.getMessage());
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
      consola.escreverErro(erro.getMessage());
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
      consola.escreverErro(erro.getMessage());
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
}
