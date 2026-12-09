package frontend;

import backend.Administrador;
import backend.Cientista;
import backend.Colonia;
import backend.Engenheiro;
import backend.Explorador;
import backend.GestorColonia;
import backend.Habitante;
import backend.ListaColonias;
import backend.ListaDescobertas;
import backend.ListaMissoes;
import backend.ListaUtilizadores;
import backend.Missao;
import backend.Utilizador;
import java.util.ArrayList;
import java.util.List;

public class MenuAdministrador extends MenuBase
{
  MenuAdministrador(Consola consola, ListaColonias listaColonias, ListaMissoes listaMissoes,
      ListaDescobertas listaDescobertas, ListaUtilizadores listaUtilizadores)
  {
    super(consola, listaColonias, listaMissoes, listaDescobertas, listaUtilizadores);
  }

  public void iniciar(Administrador administrador)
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
      consola.escreverErro(erro.getMessage());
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
      consola.escreverErro(erro.getMessage());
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
      consola.escreverErro(erro.getMessage());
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
      consola.escreverErro(erro.getMessage());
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
      consola.escreverErro(erro.getMessage());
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
      consola.escreverErro(erro.getMessage());
    }
  }
}
