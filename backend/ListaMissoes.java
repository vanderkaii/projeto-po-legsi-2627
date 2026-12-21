package backend;

import java.io.Serializable;
import java.util.ArrayList;

public class ListaMissoes implements Serializable
{
  private static final long serialVersionUID = 1L;

  private final ArrayList<Missao> missoes;

  public ListaMissoes()
  {
    this.missoes = new ArrayList<>();
  }

  public ArrayList<Missao> getMissoes()
  {
    return this.missoes;
  }

  public void adicionarMissao(Missao missao)
  {
    if (missao == null)
      throw new IllegalArgumentException("Missão inválida.");

    if (this.missoes.contains(missao))
      throw new IllegalArgumentException("Esta missão já está registada na lista.");

    this.missoes.add(missao);
  }

  public void removerMissao(Missao missao)
  {
    if (missao == null || !this.missoes.contains(missao))
      throw new IllegalArgumentException("Esta missão não está registada na lista.");

    this.missoes.remove(missao);
  }

  private static boolean estaAtiva(Missao missao)
  {
    return missao.getEstado() == Missao.EstadoMissao.Planeada
        || missao.getEstado() == Missao.EstadoMissao.EmCurso;
  }

  public boolean temMissaoPlaneadaOuEmCurso(Habitante habitante)
  {
    if (habitante == null)
      throw new IllegalArgumentException("Habitante inválido.");

    for (Missao missao : this.missoes)
    {
      if (missao.getEquipaParticipante().contains(habitante) && estaAtiva(missao))
        return true;
    }

    return false;
  }

  public boolean temMissaoPlaneadaOuEmCurso(GestorColonia gestor)
  {
    if (gestor == null)
      throw new IllegalArgumentException("Gestor inválido.");

    for (Missao missao : this.missoes)
    {
      if (missao.getGestor() == gestor && estaAtiva(missao))
        return true;
    }

    return false;
  }
}
