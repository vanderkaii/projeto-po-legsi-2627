package backend;

public class Cientista extends Habitante implements IEspecializado
{
  private static final long serialVersionUID = 1L;

  private String areaCientifica;

  Cientista(String id, String nome, String email, String password, String areaCientifica)
  {
    super(id, nome, email, password);
    setAreaCientifica(areaCientifica);
  }

  @Override
  public String getProfissao()
  {
    return "Cientista";
  }

  public String getAreaCientifica()
  {
    return this.areaCientifica;
  }

  public void setAreaCientifica(String areaCientifica)
  {
    if (areaCientifica == null || areaCientifica.isBlank())
      throw new DadosInvalidosException("A área científica não pode estar vazia.");

    this.areaCientifica = areaCientifica;
  }

  // Métodos da interface IEspecializado: no Cientista, a especialização é a área científica.

  @Override
  public String getNomeEspecializacao()
  {
    return "Área científica";
  }

  @Override
  public String getEspecializacao()
  {
    return getAreaCientifica();
  }

  @Override
  public void setEspecializacao(String especializacao)
  {
    setAreaCientifica(especializacao);
  }
}
