package backend;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Coordena o sistema: guarda as listas e os contadores de IDs, cria as entidades
 * e aplica as regras que envolvem mais do que um objeto (remoções, permissões, estatísticas).
 *
 * É o objeto gravado em ficheiro (ver Persistencia): ao gravá-lo, o Java grava também tudo
 * aquilo a que ele chega (listas, colónias, utilizadores, missões, descobertas).
 * Os contadores são campos do objeto (e não static) precisamente para serem gravados com ele.
 */
public class Sistema implements Serializable
{
  private static final long serialVersionUID = 1L;

  private final ListaColonias listaColonias = new ListaColonias();
  private final ListaMissoes listaMissoes = new ListaMissoes();
  private final ListaUtilizadores listaUtilizadores = new ListaUtilizadores();

  // Cada contador guarda o número do próximo ID e só avança quando a criação é bem-sucedida.
  private int contadorColonias = 1;
  private int contadorHabitantes = 1;
  private int contadorGestores = 1;
  private int contadorAdministradores = 1;
  private int contadorMissoes = 1;
  private int contadorDescobertas = 1;

  // ---------------------------------------------------------------- Consultas

  public ArrayList<Colonia> getColonias()
  {
    return this.listaColonias.getColonias();
  }

  public ArrayList<Missao> getMissoes()
  {
    return this.listaMissoes.getMissoes();
  }

  public List<Habitante> getHabitantes()
  {
    List<Habitante> habitantes = new ArrayList<>();
    for (Utilizador utilizador : this.listaUtilizadores.getUtilizadores())
    {
      if (utilizador instanceof Habitante)
        habitantes.add((Habitante) utilizador);
    }
    return habitantes;
  }

  public List<GestorColonia> getGestores()
  {
    List<GestorColonia> gestores = new ArrayList<>();
    for (Utilizador utilizador : this.listaUtilizadores.getUtilizadores())
    {
      if (utilizador instanceof GestorColonia)
        gestores.add((GestorColonia) utilizador);
    }
    return gestores;
  }

  /** Habitantes e gestores: as pessoas que o administrador pode gerir. */
  public List<Utilizador> getPessoasGeriveis()
  {
    List<Utilizador> pessoas = new ArrayList<>();
    for (Utilizador utilizador : this.listaUtilizadores.getUtilizadores())
    {
      if (utilizador instanceof Habitante || utilizador instanceof GestorColonia)
        pessoas.add(utilizador);
    }
    return pessoas;
  }

  public List<Missao> getMissoesDoGestor(GestorColonia gestor)
  {
    List<Missao> missoes = new ArrayList<>();
    for (Missao missao : this.listaMissoes.getMissoes())
    {
      if (missao.getGestor() == gestor)
        missoes.add(missao);
    }
    return missoes;
  }

  public List<Missao> getMissoesDoHabitante(Habitante habitante)
  {
    List<Missao> missoes = new ArrayList<>();
    for (Missao missao : this.listaMissoes.getMissoes())
    {
      if (missao.procurarHabitanteNaMissao(habitante))
        missoes.add(missao);
    }
    return missoes;
  }

  public List<Missao> getMissoesPorEstado(List<Missao> missoes, Missao.EstadoMissao estado)
  {
    List<Missao> resultado = new ArrayList<>();
    for (Missao missao : missoes)
    {
      if (missao.getEstado() == estado)
        resultado.add(missao);
    }
    return resultado;
  }

  /** Todas as descobertas, obtidas a partir das missões (que são a única fonte). */
  public List<Descoberta> getDescobertas()
  {
    List<Descoberta> descobertas = new ArrayList<>();
    for (Missao missao : this.listaMissoes.getMissoes())
      descobertas.addAll(missao.getDescobertas());
    return descobertas;
  }

  public List<Descoberta> getDescobertasDoHabitante(Habitante habitante)
  {
    List<Descoberta> descobertas = new ArrayList<>();
    for (Descoberta descoberta : getDescobertas())
    {
      if (descoberta.getHabitanteResponsavel() == habitante)
        descobertas.add(descoberta);
    }
    return descobertas;
  }

  public List<Descoberta> getDescobertasDoGestor(GestorColonia gestor)
  {
    List<Descoberta> descobertas = new ArrayList<>();
    for (Missao missao : getMissoesDoGestor(gestor))
      descobertas.addAll(missao.getDescobertas());
    return descobertas;
  }

  // ------------------------------------------------------------ Estatísticas

  /** Missões em que o habitante participa ou participou, em qualquer estado. */
  public int getNumeroMissoesRealizadas(Habitante habitante)
  {
    return getMissoesDoHabitante(habitante).size();
  }

  public int getNumeroMissoesConcluidas(Habitante habitante)
  {
    return getMissoesPorEstado(getMissoesDoHabitante(habitante), Missao.EstadoMissao.Concluida).size();
  }

  public int getNumeroDescobertasRegistadas(Habitante habitante)
  {
    return getDescobertasDoHabitante(habitante).size();
  }

  public int getNumeroMissoesConcluidas(Colonia colonia)
  {
    int total = 0;
    for (Missao missao : this.listaMissoes.getMissoes())
    {
      if (missao.getColonia() == colonia && missao.getEstado() == Missao.EstadoMissao.Concluida)
        total++;
    }
    return total;
  }

  public int getNumeroMissoesSupervisionadas(GestorColonia gestor)
  {
    return getMissoesDoGestor(gestor).size();
  }

  // ------------------------------------------------------------ Autenticação

  public Utilizador autenticar(String email, String password)
  {
    return this.listaUtilizadores.autenticar(email, password);
  }

  // ---------------------------------------------------------------- Colónias

  public Colonia criarColonia(String nome, String planeta)
  {
    Colonia colonia = new Colonia("C" + this.contadorColonias, nome, planeta, this.listaColonias);
    this.contadorColonias++;
    return colonia;
  }

  public void renomearColonia(Colonia colonia, String novoNome)
  {
    verificarColoniaRegistada(colonia);
    colonia.setNome(novoNome);
  }

  /**
   * Remove uma colónia sem habitantes. As missões concluídas da colónia ficam no sistema
   * como histórico; as planeadas ou em curso impedem a remoção.
   */
  public void removerColonia(Colonia colonia)
  {
    verificarColoniaRegistada(colonia);

    if (!colonia.getHabitantes().isEmpty())
      throw new OperacaoNaoPermitidaException("Não é possível remover uma colónia com habitantes.");

    verificarSemMissoesAtivas(colonia);
    this.listaColonias.removerColonia(colonia);
  }

  /**
   * Remove a colónia e apaga do sistema todos os seus habitantes.
   * Verifica tudo antes de remover alguém: ou se remove tudo, ou não se remove nada.
   */
  public void removerColoniaComHabitantes(Colonia colonia)
  {
    verificarColoniaRegistada(colonia);
    verificarSemMissoesAtivas(colonia);

    String bloqueados = "";
    for (Habitante habitante : colonia.getHabitantes())
    {
      if (this.listaMissoes.temMissaoPlaneadaOuEmCurso(habitante))
        bloqueados += (bloqueados.isEmpty() ? "" : ", ") + habitante.getNome();
    }

    if (!bloqueados.isEmpty())
      throw new OperacaoNaoPermitidaException(
          "Não é possível remover a colónia: estes habitantes estão numa missão planeada ou em curso: " + bloqueados);

    // Cópia da lista, porque removerHabitante vai tirando habitantes da lista original.
    for (Habitante habitante : new ArrayList<>(colonia.getHabitantes()))
      removerHabitante(habitante);

    this.listaColonias.removerColonia(colonia);
  }

  private void verificarSemMissoesAtivas(Colonia colonia)
  {
    for (Missao missao : this.listaMissoes.getMissoes())
    {
      if (missao.getColonia() == colonia && missao.getEstado() != Missao.EstadoMissao.Concluida)
        throw new OperacaoNaoPermitidaException(
            "Não é possível remover uma colónia com missões planeadas ou em curso (" + missao.getId() + ").");
    }
  }

  private void verificarColoniaRegistada(Colonia colonia)
  {
    if (colonia == null || !this.listaColonias.getColonias().contains(colonia))
      throw new IllegalArgumentException("A colónia não está registada no sistema.");
  }

  // ------------------------------------------------------------------ Pessoas

  public Administrador registarAdministrador(String nome, String email, String password)
  {
    Administrador administrador = new Administrador("A" + this.contadorAdministradores, nome, email, password);
    this.listaUtilizadores.adicionarUtilizador(administrador);
    this.contadorAdministradores++;
    return administrador;
  }

  public GestorColonia registarGestor(String nome, String email, String password)
  {
    GestorColonia gestor = new GestorColonia("G" + this.contadorGestores, nome, email, password);
    this.listaUtilizadores.adicionarUtilizador(gestor);
    this.contadorGestores++;
    return gestor;
  }

  public Cientista registarCientista(String nome, String email, String password, String areaCientifica,
      Colonia colonia)
  {
    Cientista cientista = new Cientista("H" + this.contadorHabitantes, nome, email, password, areaCientifica);
    registarHabitante(cientista, colonia);
    return cientista;
  }

  public Engenheiro registarEngenheiro(String nome, String email, String password, String especialidadeTecnica,
      Colonia colonia)
  {
    Engenheiro engenheiro = new Engenheiro("H" + this.contadorHabitantes, nome, email, password,
        especialidadeTecnica);
    registarHabitante(engenheiro, colonia);
    return engenheiro;
  }

  public Explorador registarExplorador(String nome, String email, String password, Colonia colonia)
  {
    Explorador explorador = new Explorador("H" + this.contadorHabitantes, nome, email, password);
    registarHabitante(explorador, colonia);
    return explorador;
  }

  // Valida tudo antes de alterar alguma coisa, para não deixar o sistema a meio caminho.
  private void registarHabitante(Habitante habitante, Colonia colonia)
  {
    verificarColoniaRegistada(colonia);

    if (this.listaUtilizadores.procurarUtilizadorPorEmail(habitante.getEmail()) != null)
      throw new EmailJaRegistadoException();

    colonia.adicionarHabitante(habitante);
    this.listaUtilizadores.adicionarUtilizador(habitante);
    this.contadorHabitantes++;
  }

  public void alterarEmail(Utilizador utilizador, String novoEmail)
  {
    this.listaUtilizadores.alterarEmail(utilizador, novoEmail);
  }

  public void moverHabitante(Habitante habitante, Colonia novaColonia)
  {
    verificarUtilizadorRegistado(habitante);
    verificarColoniaRegistada(novaColonia);

    Colonia coloniaAtual = habitante.getColonia();
    if (coloniaAtual == null)
      throw new OperacaoNaoPermitidaException("O habitante não pertence a uma colónia.");

    if (coloniaAtual == novaColonia)
      throw new OperacaoNaoPermitidaException("O habitante já pertence a esta colónia.");

    if (this.listaMissoes.temMissaoPlaneadaOuEmCurso(habitante))
      throw new OperacaoNaoPermitidaException(
          "Não é possível mudar a colónia de um habitante numa missão planeada ou em curso.");

    coloniaAtual.removerHabitante(habitante);
    novaColonia.adicionarHabitante(habitante);
  }

  /**
   * Remove o habitante do sistema (deixa de poder iniciar sessão e sai da colónia).
   * As missões concluídas e as descobertas continuam a referi-lo, para manter o histórico.
   */
  public void removerHabitante(Habitante habitante)
  {
    verificarUtilizadorRegistado(habitante);

    if (this.listaMissoes.temMissaoPlaneadaOuEmCurso(habitante))
      throw new OperacaoNaoPermitidaException("Não é possível remover um habitante numa missão planeada ou em curso.");

    if (habitante.getColonia() != null)
      habitante.getColonia().removerHabitante(habitante);

    this.listaUtilizadores.removerUtilizador(habitante);
  }

  /**
   * Remove o gestor do sistema. As missões concluídas que supervisionou continuam a referi-lo,
   * para manter o histórico.
   */
  public void removerGestor(GestorColonia gestor)
  {
    verificarUtilizadorRegistado(gestor);

    if (this.listaMissoes.temMissaoPlaneadaOuEmCurso(gestor))
      throw new OperacaoNaoPermitidaException(
          "Não é possível remover um gestor associado a uma missão planeada ou em curso.");

    this.listaUtilizadores.removerUtilizador(gestor);
  }

  private void verificarUtilizadorRegistado(Utilizador utilizador)
  {
    if (utilizador == null || !this.listaUtilizadores.getUtilizadores().contains(utilizador))
      throw new IllegalArgumentException("O utilizador não está registado no sistema.");
  }

  // ------------------------------------------------------ Missões e descobertas

  public Missao criarMissao(GestorColonia gestor, String designacao, String objetivo, Colonia colonia)
  {
    verificarUtilizadorRegistado(gestor);
    verificarColoniaRegistada(colonia);

    Missao missao = new Missao("M" + this.contadorMissoes, designacao, objetivo, gestor, colonia,
        this.listaMissoes);
    this.contadorMissoes++;
    return missao;
  }

  public Descoberta registarDescoberta(GestorColonia gestor, Missao missao, Habitante responsavel, String tipo,
      String descricao)
  {
    if (gestor == null)
      throw new IllegalArgumentException("Gestor inválido.");

    gestor.verificarPermissao(missao);

    Descoberta descoberta = new Descoberta("D" + this.contadorDescobertas, missao, responsavel, tipo, descricao);
    missao.adicionarDescoberta(descoberta);
    this.contadorDescobertas++;
    return descoberta;
  }
}
