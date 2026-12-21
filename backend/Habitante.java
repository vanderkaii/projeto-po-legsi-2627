package backend;

public abstract class Habitante extends Utilizador
{
  private static final long serialVersionUID = 1L;

  private Colonia colonia;

  protected Habitante(String id, String nomeCompleto, String emailInstitucional, String password)
  {
    super(id, nomeCompleto, emailInstitucional, password);
  }

  public abstract String getProfissao();

  @Override
  public String getTipo()
  {
    return getProfissao();
  }

  public Colonia getColonia()
  {
    return this.colonia;
  }

  // Só a Colonia altera esta associação, para os dois lados ficarem sempre coerentes.
  void setColonia(Colonia colonia)
  {
    this.colonia = colonia;
  }

  @Override
  public String toString()
  {
    String nomeColonia = this.colonia == null ? "nenhuma" : this.colonia.getNome();

    return "Habitante{id='" + getId() + "', nome='" + getNome() + "', email='" + getEmail() + "', profissao='"
        + getProfissao() + "', colonia='" + nomeColonia + "'}";
  }
}
