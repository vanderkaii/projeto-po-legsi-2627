package frontend;

import backend.Colonia;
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

abstract class MenuBase
{
  protected final Consola consola;
  protected final ListaColonias listaColonias;
  protected final ListaMissoes listaMissoes;
  protected final ListaDescobertas listaDescobertas;
  protected final ListaUtilizadores listaUtilizadores;

  protected MenuBase(Consola consola, ListaColonias listaColonias, ListaMissoes listaMissoes,
      ListaDescobertas listaDescobertas, ListaUtilizadores listaUtilizadores)
  {
    if (consola == null || listaColonias == null || listaMissoes == null || listaDescobertas == null
        || listaUtilizadores == null)
      throw new IllegalArgumentException("Os serviços da aplicação são inválidos.");

    this.consola = consola;
    this.listaColonias = listaColonias;
    this.listaMissoes = listaMissoes;
    this.listaDescobertas = listaDescobertas;
    this.listaUtilizadores = listaUtilizadores;
  }
  protected void listarMissoes(List<Missao> missoes)
  {
    if (missoes.isEmpty())
    {
      consola.escrever("Ainda não existem missões.");
      return;
    }

    for (Missao missao : missoes)
      consola.escrever(rotuloMissao(missao));
  }

  protected List<Missao> obterMissoesDoGestor(GestorColonia gestor)
  {
    List<Missao> missoes = new ArrayList<>();
    for (Missao missao : listaMissoes.getMissoes())
    {
      if (missao.getGestor() == gestor)
        missoes.add(missao);
    }
    return missoes;
  }

  protected List<Habitante> participantesValidos(Missao missao)
  {
    List<Habitante> participantes = new ArrayList<>();
    for (Habitante habitante : missao.getEquipaParticipante())
    {
      if (habitante != null)
        participantes.add(habitante);
    }
    return participantes;
  }

  protected List<Habitante> obterHabitantes()
  {
    List<Habitante> habitantes = new ArrayList<>();
    for (Utilizador utilizador : listaUtilizadores.getUtilizadores())
    {
      if (utilizador instanceof Habitante)
        habitantes.add((Habitante) utilizador);
    }
    return habitantes;
  }

  protected List<GestorColonia> obterGestores()
  {
    List<GestorColonia> gestores = new ArrayList<>();
    for (Utilizador utilizador : listaUtilizadores.getUtilizadores())
    {
      if (utilizador instanceof GestorColonia)
        gestores.add((GestorColonia) utilizador);
    }
    return gestores;
  }

  protected List<Utilizador> obterPessoasGeriveis()
  {
    List<Utilizador> pessoas = new ArrayList<>();
    for (Utilizador utilizador : listaUtilizadores.getUtilizadores())
    {
      if (utilizador instanceof Habitante || utilizador instanceof GestorColonia)
        pessoas.add(utilizador);
    }
    return pessoas;
  }

  protected String rotuloUtilizador(Utilizador utilizador)
  {
    String id = utilizador instanceof Habitante
        ? ((Habitante) utilizador).getId()
        : ((GestorColonia) utilizador).getId();
    String tipo = utilizador instanceof Habitante
        ? ((Habitante) utilizador).getProfissao()
        : "Gestor";
    return id + " | " + utilizador.getNome() + " | " + utilizador.getEmail() + " | " + tipo;
  }

  protected String rotuloHabitante(Habitante habitante)
  {
    return habitante.getId() + " | " + habitante.getNome() + " | " + habitante.getProfissao();
  }

  protected String rotuloColonia(Colonia colonia)
  {
    return colonia.getId() + " | " + colonia.getNome() + " | " + colonia.getPlaneta();
  }

  protected String rotuloMissao(Missao missao)
  {
    String colonia = missao.getColonia() == null ? "sem colónia" : missao.getColonia().getNome();
    return missao.getId() + " | " + missao.getDesignacao() + " | " + colonia + " | "
        + missao.getEstado() + " | participantes: " + participantesValidos(missao).size();
  }

  protected Colonia escolherColonia(String mensagem, List<Colonia> opcoes)
  {
    String[] descricoes = new String[opcoes.size()];
    for (int i = 0; i < opcoes.size(); i++)
      descricoes[i] = rotuloColonia(opcoes.get(i));

    int indice = escolherIndice(mensagem, descricoes);
    if (indice < 0)
      return null;
    return opcoes.get(indice);
  }

  protected Utilizador escolherUtilizador(String mensagem, List<Utilizador> opcoes)
  {
    String[] descricoes = new String[opcoes.size()];
    for (int i = 0; i < opcoes.size(); i++)
      descricoes[i] = rotuloUtilizador(opcoes.get(i));

    int indice = escolherIndice(mensagem, descricoes);
    if (indice < 0)
      return null;
    return opcoes.get(indice);
  }

  protected Habitante escolherHabitante(String mensagem, List<Habitante> opcoes)
  {
    String[] descricoes = new String[opcoes.size()];
    for (int i = 0; i < opcoes.size(); i++)
      descricoes[i] = rotuloHabitante(opcoes.get(i));

    int indice = escolherIndice(mensagem, descricoes);
    if (indice < 0)
      return null;
    return opcoes.get(indice);
  }

  protected Missao escolherMissao(String mensagem, List<Missao> opcoes)
  {
    String[] descricoes = new String[opcoes.size()];
    for (int i = 0; i < opcoes.size(); i++)
      descricoes[i] = rotuloMissao(opcoes.get(i));

    int indice = escolherIndice(mensagem, descricoes);
    if (indice < 0)
      return null;
    return opcoes.get(indice);
  }

  protected int escolherIndice(String mensagem, String[] opcoes)
  {
    if (opcoes.length == 0)
    {
      consola.escreverErro("Não existem opções disponíveis.");
      return -1;
    }

    consola.escrever(mensagem);
    return consola.lerInteiro(opcoes) - 1;
  }

  protected boolean confirmar(String mensagem)
  {
    consola.escrever(mensagem);
    return consola.lerInteiro(new String[] { "Sim", "Não" }) == 1;
  }
}
