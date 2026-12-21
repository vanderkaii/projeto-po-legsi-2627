package backend;

import java.io.Serializable;
import java.util.ArrayList;

public class Colonia implements Serializable
{
  private static final long serialVersionUID = 1L;

  private final String id;
  private String nome;
  private String planeta;
  private final ArrayList<Habitante> habitantes;

  Colonia(String id, String nome, String planeta, ListaColonias listaColonias)
  {
    if (id == null || id.isBlank())
      throw new IllegalArgumentException("ID inválido.");

    if (listaColonias == null)
      throw new IllegalArgumentException("Lista de colónias inválida.");

    this.id = id;
    setNome(nome);
    setPlaneta(planeta);
    this.habitantes = new ArrayList<>();
    listaColonias.adicionarColonia(this);
  }

  public String getId()
  {
    return this.id;
  }

  public String getNome()
  {
    return this.nome;
  }

  public void setNome(String nome)
  {
    if (nome == null || nome.isBlank())
      throw new DadosInvalidosException("O nome da colónia não pode estar vazio.");

    this.nome = nome;
  }

  public String getPlaneta()
  {
    return this.planeta;
  }

  public void setPlaneta(String planeta)
  {
    if (planeta == null || planeta.isBlank())
      throw new DadosInvalidosException("O planeta não pode estar vazio.");

    this.planeta = planeta;
  }

  public ArrayList<Habitante> getHabitantes()
  {
    return this.habitantes;
  }

  void adicionarHabitante(Habitante habitante)
  {
    if (habitante == null)
      throw new IllegalArgumentException("Habitante inválido.");

    if (this.habitantes.contains(habitante))
      throw new OperacaoNaoPermitidaException("Este habitante já pertence à colónia.");

    if (habitante.getColonia() != null)
      throw new OperacaoNaoPermitidaException("Este habitante já pertence a uma colónia.");

    this.habitantes.add(habitante);
    habitante.setColonia(this);
  }

  void removerHabitante(Habitante habitante)
  {
    if (habitante == null || !this.habitantes.contains(habitante))
      throw new OperacaoNaoPermitidaException("O habitante não existe nesta colónia.");

    this.habitantes.remove(habitante);
    habitante.setColonia(null);
  }

  public boolean procurarHabitante(Habitante habitante)
  {
    return this.habitantes.contains(habitante);
  }

  @Override
  public String toString()
  {
    return "Colonia{id='" + this.id + "', nome='" + this.nome
        + "', planeta='" + this.planeta + "', habitantes=" + this.habitantes.size() + "}";
  }
}
