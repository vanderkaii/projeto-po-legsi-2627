package frontend;

import backend.IEspecializado;
import backend.Habitante;
import backend.Missao;
import backend.Persistencia;
import backend.Sistema;
import backend.SistemaException;
import java.util.List;

public class MenuHabitante extends MenuBase
{
  MenuHabitante(Consola consola, Sistema sistema, Persistencia persistencia)
  {
    super(consola, sistema, persistencia);
  }

  public void iniciar(Habitante habitante)
  {
    while (true)
    {
      consola.limparEcra();
      consola.escreverTitulo("Habitante: " + habitante.getNome());
      int opcao = consola.lerInteiro(new String[] {
          "Visão geral", "Missões", "Descobertas", "Os meus dados", "Terminar sessão"
      });
      try
      {
        switch (opcao)
        {
          case 1:
            mostrarAreaPessoal(habitante);
            break;
          case 2:
            menuMissoesHabitante(habitante);
            break;
          case 3:
            listarDescobertas(sistema.getDescobertasDoHabitante(habitante), "Ainda não tens descobertas registadas.");
            break;
          case 4:
            editarDadosPessoais(habitante);
            break;
          case 5:
            return;
          default:
            throw new IllegalStateException("Opção de habitante inesperada.");
        }
      } catch (SistemaException erro)
      {
        // Rede de segurança: um erro do utilizador que escape a uma ação não fecha o programa.
        // Os erros de programação (IllegalArgumentException, etc.) não são apanhados, para se verem.
        consola.escreverErro(erro.getMessage());
      }
      gravar();
      consola.esperarEnter();
    }
  }

  private void mostrarAreaPessoal(Habitante habitante)
  {
    consola.escrever("ID: " + habitante.getId());
    consola.escrever("Nome: " + habitante.getNome());
    consola.escrever("Email: " + habitante.getEmail());
    consola.escrever("Profissão: " + habitante.getProfissao());
    if (habitante instanceof IEspecializado)
    {
      IEspecializado especializado = (IEspecializado) habitante;
      consola.escrever(especializado.getNomeEspecializacao() + ": " + especializado.getEspecializacao());
    }
    consola.escrever("Colónia: "
        + (habitante.getColonia() == null ? "sem colónia" : habitante.getColonia().getNome()));
    consola.escrever("Missões realizadas: " + sistema.getNumeroMissoesRealizadas(habitante));
    consola.escrever("Missões concluídas: " + sistema.getNumeroMissoesConcluidas(habitante));
    consola.escrever("Descobertas registadas: " + sistema.getNumeroDescobertasRegistadas(habitante));
  }

  private void menuMissoesHabitante(Habitante habitante)
  {
    int opcao = consola.lerInteiro(
        new String[] { "Todas", "Planeadas", "Em curso", "Concluídas", "Voltar" });
    if (opcao == 5)
      return;

    List<Missao> missoes = sistema.getMissoesDoHabitante(habitante);
    if (opcao == 2)
      missoes = sistema.getMissoesPorEstado(missoes, Missao.EstadoMissao.Planeada);
    else if (opcao == 3)
      missoes = sistema.getMissoesPorEstado(missoes, Missao.EstadoMissao.EmCurso);
    else if (opcao == 4)
      missoes = sistema.getMissoesPorEstado(missoes, Missao.EstadoMissao.Concluida);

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
    String campoEspecifico = lerNovaEspecializacao(habitante);

    try
    {
      if (!email.isBlank())
        sistema.alterarEmail(habitante, email);
      if (!nome.isBlank())
        habitante.setNome(nome);
      if (!password.isBlank())
        habitante.setPassword(password);
      if (habitante instanceof IEspecializado && !campoEspecifico.isBlank())
        ((IEspecializado) habitante).setEspecializacao(campoEspecifico);

      boolean alterou = !email.isBlank() || !nome.isBlank() || !password.isBlank() || !campoEspecifico.isBlank();
      consola.escrever(alterou ? "Dados atualizados." : "Nenhuma alteração feita.");
    } catch (SistemaException erro)
    {
      consola.escreverErro(erro.getMessage());
    }
  }
}
