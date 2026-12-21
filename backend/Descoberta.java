package backend;

import java.io.Serializable;
import java.time.LocalDate;

public class Descoberta implements Serializable
{
  private static final long serialVersionUID = 1L;

  private final String id;
  private final Missao missaoAssociada;
  private final Habitante habitanteResponsavel;
  private String tipo;
  private final LocalDate data;
  private String descricao;

  // A data é a do registo: o gestor não a escreve.
  Descoberta(String id, Missao missaoAssociada, Habitante habitanteResponsavel, String tipo, String descricao)
  {
    if (id == null || id.isBlank())
      throw new IllegalArgumentException("ID inválido.");

    if (missaoAssociada == null || habitanteResponsavel == null)
      throw new IllegalArgumentException("Missão ou habitante inválidos.");

    this.id = id;
    this.missaoAssociada = missaoAssociada;
    this.habitanteResponsavel = habitanteResponsavel;
    setTipo(tipo);
    setDescricao(descricao);
    this.data = LocalDate.now();
  }

  public String getId()
  {
    return this.id;
  }

  public Missao getMissaoAssociada()
  {
    return this.missaoAssociada;
  }

  public Habitante getHabitanteResponsavel()
  {
    return this.habitanteResponsavel;
  }

  public String getTipo()
  {
    return this.tipo;
  }

  public void setTipo(String tipo)
  {
    if (tipo == null || tipo.isBlank())
      throw new DadosInvalidosException("O tipo da descoberta não pode estar vazio.");

    this.tipo = tipo;
  }

  public LocalDate getData()
  {
    return this.data;
  }

  public String getDescricao()
  {
    return this.descricao;
  }

  public void setDescricao(String descricao)
  {
    if (descricao == null || descricao.isBlank())
      throw new DadosInvalidosException("A descrição da descoberta não pode estar vazia.");

    this.descricao = descricao;
  }

  @Override
  public String toString()
  {
    return "Descoberta{id='" + this.id + "', missao='" + this.missaoAssociada.getId()
        + "', responsavel='" + this.habitanteResponsavel.getNome() + "', tipo='" + this.tipo
        + "', data=" + this.data + ", descricao='" + this.descricao + "'}";
  }
}
