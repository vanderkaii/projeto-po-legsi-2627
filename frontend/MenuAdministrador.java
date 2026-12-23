package frontend;

import backend.Administrador;
import backend.Colonia;
import backend.IEspecializado;
import backend.GestorColonia;
import backend.Habitante;
import backend.Missao;
import backend.Persistencia;
import backend.Sistema;
import backend.SistemaException;
import backend.Utilizador;
import java.util.ArrayList;
import java.util.List;

public class MenuAdministrador extends MenuBase
{
  MenuAdministrador(Consola consola, Sistema sistema, Persistencia persistencia)
  {
    super(consola, sistema, persistencia);
  }

  public void iniciar(Administrador administrador)
  {
    while (true)
    {
      consola.limparEcra();
      consola.escreverTitulo("Administrador: " + administrador.getNome());
      int opcao = consola.lerInteiro(
          new String[] { "Visão geral", "Colónias", "Habitantes e gestores", "Missões", "Os meus dados",
              "Terminar sessão" });

      // Depois de uma ação espera-se por Enter, para dar tempo de ler o resultado.
      // Ao voltar de um submenu não é preciso, porque não há nada novo no ecrã.
      boolean esperar = true;
      try
      {
        switch (opcao)
        {
          case 1:
            mostrarPainelAdministrador();
            break;
          case 2:
            menuColonias();
            esperar = false;
            break;
          case 3:
            menuPessoas();
            esperar = false;
            break;
          case 4:
            listarMissoes(sistema.getMissoes());
            break;
          case 5:
            editarDadosPessoais(administrador);
            break;
          case 6:
            return;
          default:
            throw new IllegalStateException("Opção de administrador inesperada.");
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

  private void mostrarPainelAdministrador()
  {
    int missoesEmCurso = sistema.getMissoesPorEstado(sistema.getMissoes(), Missao.EstadoMissao.EmCurso).size();

    consola.escrever("Colónias: " + sistema.getColonias().size());
    consola.escrever("Habitantes: " + sistema.getHabitantes().size());
    consola.escrever("Gestores: " + sistema.getGestores().size());
    consola.escrever("Missões em curso: " + missoesEmCurso);
    listarMissoes(sistema.getMissoes());
  }

  private void menuColonias()
  {
    while (true)
    {
      consola.limparEcra();
      consola.escreverTitulo("Administrador > Colónias");
      int opcao = consola.lerInteiro(
          new String[] { "Listar colónias", "Criar colónia", "Editar colónia", "Remover colónia", "Voltar" });
      try
      {
        switch (opcao)
        {
          case 1:
            listarColonias();
            break;
          case 2:
            criarColonia();
            break;
          case 3:
            editarColonia();
            break;
          case 4:
            removerColonia();
            break;
          case 5:
            return;
          default:
            throw new IllegalStateException("Opção de colónias inesperada.");
        }
      } catch (SistemaException erro)
      {
        consola.escreverErro(erro.getMessage());
      }
      gravar();
      consola.esperarEnter();
    }
  }

  private void listarColonias()
  {
    if (sistema.getColonias().isEmpty())
    {
      consola.escrever("Ainda não existem colónias.");
      return;
    }

    for (Colonia colonia : sistema.getColonias())
    {
      consola.escrever(colonia.getId() + " | " + colonia.getNome() + " | " + colonia.getPlaneta()
          + " | habitantes: " + colonia.getHabitantes().size()
          + " | missões concluídas: " + sistema.getNumeroMissoesConcluidas(colonia));
    }
  }

  private void criarColonia()
  {
    String nome = consola.lerString("Nome da colónia:");
    String planeta = consola.lerString("Planeta:");
    try
    {
      Colonia colonia = sistema.criarColonia(nome, planeta);
      consola.escrever("Colónia criada: " + rotuloColonia(colonia));
    } catch (SistemaException erro)
    {
      consola.escreverErro(erro.getMessage());
    }
  }

  private void editarColonia()
  {
    Colonia colonia = escolherColonia("Selecione a colónia:", sistema.getColonias());
    if (colonia == null)
      return;

    String nome = consola.lerString("Novo nome:");
    try
    {
      sistema.renomearColonia(colonia, nome);
      consola.escrever("Colónia atualizada: " + rotuloColonia(colonia));
    } catch (SistemaException erro)
    {
      consola.escreverErro(erro.getMessage());
    }
  }

  private void removerColonia()
  {
    Colonia colonia = escolherColonia("Selecione a colónia:", sistema.getColonias());
    if (colonia == null)
      return;

    int numeroHabitantes = colonia.getHabitantes().size();
    if (numeroHabitantes == 0 && !confirmar("Remover " + colonia.getNome() + "?"))
      return;

    if (numeroHabitantes > 0 && !confirmar("A colónia " + colonia.getNome() + " tem " + numeroHabitantes
        + " habitante(s). Remover a colónia e apagar todos os seus habitantes do sistema?"))
      return;

    try
    {
      if (numeroHabitantes == 0)
        sistema.removerColonia(colonia);
      else
        sistema.removerColoniaComHabitantes(colonia);
      consola.escrever("Colónia removida: " + colonia.getNome()
          + (numeroHabitantes > 0 ? " (" + numeroHabitantes + " habitante(s) apagado(s))" : ""));
    } catch (SistemaException erro)
    {
      consola.escreverErro(erro.getMessage());
    }
  }

  private void menuPessoas()
  {
    while (true)
    {
      consola.limparEcra();
      consola.escreverTitulo("Administrador > Habitantes e gestores");
      int opcao = consola.lerInteiro(
          new String[] { "Listar habitantes e gestores", "Adicionar pessoa", "Editar pessoa", "Remover pessoa", "Voltar" });
      try
      {
        switch (opcao)
        {
          case 1:
            listarPessoas();
            break;
          case 2:
            adicionarPessoa();
            break;
          case 3:
            editarPessoa();
            break;
          case 4:
            removerPessoa();
            break;
          case 5:
            return;
          default:
            throw new IllegalStateException("Opção de pessoas inesperada.");
        }
      } catch (SistemaException erro)
      {
        consola.escreverErro(erro.getMessage());
      }
      gravar();
      consola.esperarEnter();
    }
  }

  private void listarPessoas()
  {
    List<Utilizador> pessoas = sistema.getPessoasGeriveis();
    if (pessoas.isEmpty())
    {
      consola.escrever("Ainda não existem habitantes ou gestores.");
      return;
    }

    for (Utilizador utilizador : pessoas)
      consola.escrever(rotuloUtilizador(utilizador));
  }

  private void adicionarPessoa()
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
        GestorColonia gestor = sistema.registarGestor(nome, email, password);
        consola.escrever("Gestor registado: " + rotuloUtilizador(gestor));
      } catch (SistemaException erro)
      {
        consola.escreverErro(erro.getMessage());
      }
      return;
    }

    int profissao = consola.lerInteiro(new String[] { "Cientista", "Engenheiro", "Explorador" });
    String campoEspecifico = "";
    if (profissao == 1)
      campoEspecifico = consola.lerString("Área científica:");
    else if (profissao == 2)
      campoEspecifico = consola.lerString("Especialidade técnica:");

    Colonia colonia = escolherColonia("Selecione a colónia:", sistema.getColonias());
    if (colonia == null)
    {
      consola.escreverErro("Crie uma colónia antes de registar um habitante.");
      return;
    }

    try
    {
      Habitante habitante;
      if (profissao == 1)
        habitante = sistema.registarCientista(nome, email, password, campoEspecifico, colonia);
      else if (profissao == 2)
        habitante = sistema.registarEngenheiro(nome, email, password, campoEspecifico, colonia);
      else
        habitante = sistema.registarExplorador(nome, email, password, colonia);
      consola.escrever("Habitante registado: " + rotuloUtilizador(habitante) + " | " + colonia.getNome());
    } catch (SistemaException erro)
    {
      consola.escreverErro(erro.getMessage());
    }
  }

  private void editarPessoa()
  {
    Utilizador utilizador = escolherUtilizador("Selecione a pessoa:", sistema.getPessoasGeriveis());
    if (utilizador == null)
      return;

    Colonia novaColonia = null;
    if (utilizador instanceof Habitante && confirmar("Alterar a colónia do habitante?"))
    {
      List<Colonia> coloniasDisponiveis = new ArrayList<>(sistema.getColonias());
      coloniasDisponiveis.remove(((Habitante) utilizador).getColonia());
      novaColonia = escolherColonia("Selecione a nova colónia:", coloniasDisponiveis);
      if (novaColonia == null)
        return;
    }

    String nome = consola.lerString("Novo nome (Enter para manter):");
    String email = consola.lerString("Novo email (Enter para manter):");
    String password = consola.lerString("Nova palavra-passe (Enter para manter):");
    String campoEspecifico = lerNovaEspecializacao(utilizador);

    try
    {
      if (novaColonia != null)
        sistema.moverHabitante((Habitante) utilizador, novaColonia);
      if (!email.isBlank())
        sistema.alterarEmail(utilizador, email);
      if (!nome.isBlank())
        utilizador.setNome(nome);
      if (!password.isBlank())
        utilizador.setPassword(password);
      if (utilizador instanceof IEspecializado && !campoEspecifico.isBlank())
        ((IEspecializado) utilizador).setEspecializacao(campoEspecifico);

      boolean alterou = novaColonia != null || !email.isBlank() || !nome.isBlank() || !password.isBlank()
          || !campoEspecifico.isBlank();
      consola.escrever(alterou ? "Dados atualizados: " + rotuloUtilizador(utilizador) : "Nenhuma alteração feita.");
    } catch (SistemaException erro)
    {
      consola.escreverErro(erro.getMessage());
    }
  }

  private void removerPessoa()
  {
    Utilizador utilizador = escolherUtilizador("Selecione a pessoa:", sistema.getPessoasGeriveis());
    if (utilizador == null || !confirmar("Remover " + utilizador.getNome() + "?"))
      return;

    try
    {
      if (utilizador instanceof GestorColonia)
        sistema.removerGestor((GestorColonia) utilizador);
      else if (utilizador instanceof Habitante)
        sistema.removerHabitante((Habitante) utilizador);
      consola.escrever("Removido: " + utilizador.getNome());
    } catch (SistemaException erro)
    {
      consola.escreverErro(erro.getMessage());
    }
  }
}
