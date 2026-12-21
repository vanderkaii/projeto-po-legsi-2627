package backend;

import java.io.Serializable;
import java.util.ArrayList;

public class Missao implements Serializable
{
  private static final long serialVersionUID = 1L;

  private final String id;
  private String designacao;
  private String objetivo;
  private final ArrayList<Habitante> equipaParticipante;
  private GestorColonia gestor;
  private Colonia colonia;
  private EstadoMissao estado;
  private final ArrayList<Descoberta> descobertas;

  public enum EstadoMissao
  {
    Planeada, EmCurso, Concluida,
  }

  Missao(String id, String designacao, String objetivo, GestorColonia gestor, Colonia colonia,
      ListaMissoes listaMissoes)
  {
    if (id == null || id.isBlank())
      throw new IllegalArgumentException("ID inválido.");

    if (listaMissoes == null)
      throw new IllegalArgumentException("Lista de missões inválida.");

    this.id = id;
    this.equipaParticipante = new ArrayList<>();
    this.descobertas = new ArrayList<>();
    setDesignacao(designacao);
    setObjetivo(objetivo);
    setColonia(colonia);
    setGestor(gestor);
    this.estado = EstadoMissao.Planeada;

    listaMissoes.adicionarMissao(this);
  }

  public String getId()
  {
    return this.id;
  }

  public String getDesignacao()
  {
    return this.designacao;
  }

  private void verificarNaoConcluida()
  {
    if (this.estado == EstadoMissao.Concluida)
      throw new OperacaoNaoPermitidaException("Não é possível editar uma missão concluída.");
  }

  void setDesignacao(String designacao)
  {
    verificarNaoConcluida();

    if (designacao == null || designacao.isBlank())
      throw new DadosInvalidosException("A designação da missão não pode estar vazia.");

    this.designacao = designacao;
  }

  public String getObjetivo()
  {
    return this.objetivo;
  }

  void setObjetivo(String objetivo)
  {
    verificarNaoConcluida();

    if (objetivo == null || objetivo.isBlank())
      throw new DadosInvalidosException("O objetivo da missão não pode estar vazio.");

    this.objetivo = objetivo;
  }

  public EstadoMissao getEstado()
  {
    return this.estado;
  }

  public ArrayList<Habitante> getEquipaParticipante()
  {
    return this.equipaParticipante;
  }

  public ArrayList<Descoberta> getDescobertas()
  {
    return this.descobertas;
  }

  public Colonia getColonia()
  {
    return this.colonia;
  }

  void setColonia(Colonia colonia)
  {
    if (colonia == null)
      throw new IllegalArgumentException("Colónia inválida.");

    // this.colonia só é null durante o construtor; depois disso, mudar de colónia só em missões planeadas.
    if (this.colonia != null)
      verificarPodeMudarColonia();

    if (this.colonia != null && this.colonia != colonia && !this.equipaParticipante.isEmpty())
      throw new OperacaoNaoPermitidaException("Remova os participantes antes de mudar a colónia.");

    this.colonia = colonia;
  }

  public GestorColonia getGestor()
  {
    return this.gestor;
  }

  private void setGestor(GestorColonia gestor)
  {
    if (gestor == null)
      throw new IllegalArgumentException("Gestor inválido.");

    this.gestor = gestor;
  }

  // Também usado pelo GestorColonia, para dar este erro antes de esvaziar a equipa.
  void verificarPodeMudarColonia()
  {
    if (this.estado != EstadoMissao.Planeada)
      throw new OperacaoNaoPermitidaException("Só é possível alterar a colónia de uma missão planeada.");
  }

  private void verificarEquipaEditavel()
  {
    if (this.estado != EstadoMissao.Planeada)
      throw new OperacaoNaoPermitidaException("Não é possível alterar a equipa de uma missão em curso ou concluída.");
  }

  void adicionarParticipante(Habitante habitante)
  {
    if (habitante == null)
      throw new IllegalArgumentException("Habitante inválido.");

    if (!this.colonia.procurarHabitante(habitante))
      throw new OperacaoNaoPermitidaException("O habitante não pertence a esta colónia.");

    verificarEquipaEditavel();

    if (this.equipaParticipante.contains(habitante))
      throw new OperacaoNaoPermitidaException("O habitante já participa nesta missão.");

    this.equipaParticipante.add(habitante);
  }

  void removerParticipante(Habitante habitante)
  {
    verificarEquipaEditavel();

    if (habitante == null || !this.equipaParticipante.contains(habitante))
      throw new OperacaoNaoPermitidaException("O habitante não participa nesta missão.");

    this.equipaParticipante.remove(habitante);
  }

  void removerTodosParticipantes()
  {
    verificarEquipaEditavel();
    this.equipaParticipante.clear();
  }

  void iniciarMissao()
  {
    if (this.estado == EstadoMissao.EmCurso)
      throw new OperacaoNaoPermitidaException("Esta missão já está em curso.");

    if (this.estado == EstadoMissao.Concluida)
      throw new OperacaoNaoPermitidaException("Esta missão já foi concluída.");

    if (this.equipaParticipante.isEmpty())
      throw new OperacaoNaoPermitidaException("A equipa desta missão está vazia.");

    this.estado = EstadoMissao.EmCurso;
  }

  void concluirMissao()
  {
    if (this.estado != EstadoMissao.EmCurso)
      throw new OperacaoNaoPermitidaException("Só é possível concluir uma missão em curso.");

    this.estado = EstadoMissao.Concluida;
  }

  void adicionarDescoberta(Descoberta descoberta)
  {
    if (descoberta == null)
      throw new IllegalArgumentException("Descoberta inválida.");

    if (descoberta.getMissaoAssociada() != this)
      throw new IllegalArgumentException("A descoberta não pertence a esta missão.");

    if (this.estado != EstadoMissao.EmCurso)
      throw new OperacaoNaoPermitidaException("Só é possível registar descobertas de missões em curso.");

    if (!this.equipaParticipante.contains(descoberta.getHabitanteResponsavel()))
      throw new OperacaoNaoPermitidaException("O habitante responsável não participa nesta missão.");

    if (this.descobertas.contains(descoberta))
      throw new OperacaoNaoPermitidaException("Esta descoberta já está registada.");

    this.descobertas.add(descoberta);
  }

  public boolean procurarHabitanteNaMissao(Habitante habitante)
  {
    return habitante != null && this.equipaParticipante.contains(habitante);
  }

  @Override
  public String toString()
  {
    return "Missao{id='" + this.id + "', designacao='" + this.designacao
        + "', objetivo='" + this.objetivo + "', estado=" + this.estado
        + ", participantes=" + this.equipaParticipante.size()
        + ", descobertas=" + this.descobertas.size() + "}";
  }
}
