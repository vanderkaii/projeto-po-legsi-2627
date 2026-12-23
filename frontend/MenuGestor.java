package frontend;

import backend.Colonia;
import backend.Descoberta;
import backend.GestorColonia;
import backend.Habitante;
import backend.Missao;
import backend.Persistencia;
import backend.Sistema;
import backend.SistemaException;
import java.util.ArrayList;
import java.util.List;

public class MenuGestor extends MenuBase
{
  MenuGestor(Consola consola, Sistema sistema, Persistencia persistencia)
  {
    super(consola, sistema, persistencia);
  }

  public void iniciar(GestorColonia gestor)
  {
    while (true)
    {
      consola.limparEcra();
      consola.escreverTitulo("Gestor: " + gestor.getNome());
      int opcao = consola.lerInteiro(
          new String[] { "Visão geral", "Missões", "Habitantes", "Descobertas", "Os meus dados", "Terminar sessão" });

      // Depois de uma ação espera-se por Enter, para dar tempo de ler o resultado.
      // Ao voltar de um submenu não é preciso, porque não há nada novo no ecrã.
      boolean esperar = true;
      try
      {
        switch (opcao)
        {
          case 1:
            mostrarPainelGestor(gestor);
            break;
          case 2:
            menuMissoesGestor(gestor);
            esperar = false;
            break;
          case 3:
            listarHabitantes();
            break;
          case 4:
            listarDescobertas(sistema.getDescobertasDoGestor(gestor), "Ainda não existem descobertas nas tuas missões.");
            break;
          case 5:
            editarDadosPessoais(gestor);
            break;
          case 6:
            return;
          default:
            throw new IllegalStateException("Opção de gestor inesperada.");
        }
      } catch (SistemaException erro)
      {
        // Rede de segurança: um erro do utilizador que escape a uma ação não fecha o programa.
        // Os erros de programação (IllegalArgumentException, etc.) não são apanhados, para se verem.
        consola.escreverErro(erro.getMessage());
        esperar = true;
      }
      gravar();
      if (esperar)
        consola.esperarEnter();
    }
  }

  private void mostrarPainelGestor(GestorColonia gestor)
  {
    List<Missao> missoes = sistema.getMissoesDoGestor(gestor);

    consola.escrever("Missões supervisionadas: " + sistema.getNumeroMissoesSupervisionadas(gestor));
    consola.escrever("Em curso: " + sistema.getMissoesPorEstado(missoes, Missao.EstadoMissao.EmCurso).size());
    consola.escrever("Concluídas: " + sistema.getMissoesPorEstado(missoes, Missao.EstadoMissao.Concluida).size());
    listarMissoes(missoes);
  }

  private void menuMissoesGestor(GestorColonia gestor)
  {
    while (true)
    {
      consola.limparEcra();
      consola.escreverTitulo("Gestor > Missões");
      int opcao = consola.lerInteiro(new String[] {
          "Listar missões supervisionadas", "Ver detalhes da missão", "Criar missão", "Editar missão",
          "Gerir participantes", "Alterar estado", "Registar descoberta", "Voltar"
      });
      try
      {
        switch (opcao)
        {
          case 1:
            listarMissoes(sistema.getMissoesDoGestor(gestor));
            break;
          case 2:
            verDetalhesMissao(gestor);
            break;
          case 3:
            criarMissao(gestor);
            break;
          case 4:
            editarMissao(gestor);
            break;
          case 5:
            gerirParticipantes(gestor);
            break;
          case 6:
            alterarEstadoMissao(gestor);
            break;
          case 7:
            registarDescoberta(gestor);
            break;
          case 8:
            return;
          default:
            throw new IllegalStateException("Opção de missões inesperada.");
        }
      } catch (SistemaException erro)
      {
        consola.escreverErro(erro.getMessage());
      }
      gravar();
      consola.esperarEnter();
    }
  }

  private void verDetalhesMissao(GestorColonia gestor)
  {
    Missao missao = escolherMissao("Selecione a missão:", sistema.getMissoesDoGestor(gestor));
    if (missao != null)
      mostrarDetalhesMissao(missao);
  }

  // Ordem: dados da missão, colónia e só depois os participantes. Assim, se a designação ou o
  // objetivo forem inválidos, o erro aparece antes de se perder tempo a escolher a equipa.
  private void criarMissao(GestorColonia gestor)
  {
    String designacao = consola.lerString("Designação da missão:");
    String objetivo = consola.lerString("Objetivo da missão:");

    Colonia colonia = escolherColonia("Selecione a colónia:", sistema.getColonias());
    if (colonia == null)
      return;

    if (colonia.getHabitantes().isEmpty())
    {
      consola.escreverErro("A colónia precisa de ter habitantes para criar uma missão.");
      return;
    }

    try
    {
      Missao missao = sistema.criarMissao(gestor, designacao, objetivo, colonia);

      List<Habitante> candidatos = new ArrayList<>(colonia.getHabitantes());
      Habitante primeiroParticipante = escolherHabitante("Selecione pelo menos um participante:", candidatos);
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
    } catch (SistemaException erro)
    {
      consola.escreverErro(erro.getMessage());
    }
  }

  private void editarMissao(GestorColonia gestor)
  {
    List<Missao> editaveis = sistema.getMissoesDoGestor(gestor);
    editaveis.removeAll(sistema.getMissoesPorEstado(editaveis, Missao.EstadoMissao.Concluida));

    Missao missao = escolherMissao("Selecione a missão (as concluídas não podem ser editadas):", editaveis);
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

      List<Colonia> coloniasDisponiveis = new ArrayList<>(sistema.getColonias());
      coloniasDisponiveis.remove(missao.getColonia());
      novaColonia = escolherColonia("Selecione a nova colónia:", coloniasDisponiveis);
      if (novaColonia == null)
        return;

      if (!missao.getEquipaParticipante().isEmpty()
          && !confirmar("A alteração remove os participantes atuais. Continuar?"))
        return;
    }

    try
    {
      if (!designacao.isBlank())
        gestor.mudarDesignacao(designacao, missao);
      if (!objetivo.isBlank())
        gestor.mudarObjetivo(objetivo, missao);
      if (novaColonia != null)
        gestor.mudarColoniaDaMissao(novaColonia, missao);

      boolean alterou = !designacao.isBlank() || !objetivo.isBlank() || novaColonia != null;
      consola.escrever(alterou ? "Missão atualizada: " + rotuloMissao(missao) : "Nenhuma alteração feita.");
    } catch (SistemaException erro)
    {
      consola.escreverErro(erro.getMessage());
    }
  }

  private void gerirParticipantes(GestorColonia gestor)
  {
    Missao missao = escolherMissao("Selecione a missão:", sistema.getMissoesDoGestor(gestor));
    if (missao == null)
      return;

    int opcao = consola.lerInteiro(new String[] { "Adicionar participante", "Remover participante", "Voltar" });
    if (opcao == 3)
      return;

    List<Habitante> opcoes;
    if (opcao == 1)
    {
      opcoes = new ArrayList<>(missao.getColonia().getHabitantes());
      opcoes.removeAll(missao.getEquipaParticipante());
    } else
    {
      opcoes = missao.getEquipaParticipante();
    }

    Habitante habitante = escolherHabitante("Selecione o habitante:", opcoes);
    if (habitante == null)
      return;

    try
    {
      if (opcao == 1)
      {
        gestor.adicionarParticipante(habitante, missao);
        consola.escrever(habitante.getNome() + " adicionado(a) à missão " + missao.getId() + ".");
      } else
      {
        gestor.removerParticipante(habitante, missao);
        consola.escrever(habitante.getNome() + " removido(a) da missão " + missao.getId() + ".");
      }
    } catch (SistemaException erro)
    {
      consola.escreverErro(erro.getMessage());
    }
  }

  private void alterarEstadoMissao(GestorColonia gestor)
  {
    int opcao = consola.lerInteiro(new String[] { "Iniciar missão planeada", "Concluir missão em curso", "Voltar" });
    if (opcao == 3)
      return;

    Missao.EstadoMissao estadoAtual = opcao == 1
        ? Missao.EstadoMissao.Planeada
        : Missao.EstadoMissao.EmCurso;
    List<Missao> elegiveis = sistema.getMissoesPorEstado(sistema.getMissoesDoGestor(gestor), estadoAtual);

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
    } catch (SistemaException erro)
    {
      consola.escreverErro(erro.getMessage());
    }
  }

  private void registarDescoberta(GestorColonia gestor)
  {
    List<Missao> emCurso = sistema.getMissoesPorEstado(sistema.getMissoesDoGestor(gestor),
        Missao.EstadoMissao.EmCurso);

    Missao missao = escolherMissao("Selecione a missão em curso:", emCurso);
    if (missao == null)
      return;

    Habitante responsavel = escolherHabitante("Selecione o habitante responsável:", missao.getEquipaParticipante());
    if (responsavel == null)
      return;

    String tipo = consola.lerString("Tipo de descoberta:");
    String descricao = consola.lerString("Descrição:");
    try
    {
      Descoberta descoberta = sistema.registarDescoberta(gestor, missao, responsavel, tipo, descricao);
      consola.escrever("Descoberta registada: " + rotuloDescoberta(descoberta));
    } catch (SistemaException erro)
    {
      consola.escreverErro(erro.getMessage());
    }
  }

  private void listarHabitantes()
  {
    List<Habitante> habitantes = sistema.getHabitantes();
    if (habitantes.isEmpty())
    {
      consola.escrever("Ainda não existem habitantes.");
      return;
    }

    for (Habitante habitante : habitantes)
      consola.escrever(rotuloHabitante(habitante));
  }
}
