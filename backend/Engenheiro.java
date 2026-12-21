package backend;

public class Engenheiro extends Habitante implements IEspecializado
{
  private static final long serialVersionUID = 1L;

  private String especialidadeTecnica;

  Engenheiro(String id, String nomeCompleto, String emailInstitucional, String password, String especialidadeTecnica)
  {
    super(id, nomeCompleto, emailInstitucional, password);
    setEspecialidadeTecnica(especialidadeTecnica);
  }

  @Override
  public String getProfissao()
  {
    return "Engenheiro";
  }

  public String getEspecialidadeTecnica()
  {
    return this.especialidadeTecnica;
  }

  public void setEspecialidadeTecnica(String especialidadeTecnica)
  {
    if (especialidadeTecnica == null || especialidadeTecnica.isBlank())
      throw new DadosInvalidosException("A especialidade técnica não pode estar vazia.");

    this.especialidadeTecnica = especialidadeTecnica;
  }

  // Métodos da interface IEspecializado: no Engenheiro, a especialização é a especialidade técnica.

  @Override
  public String getNomeEspecializacao()
  {
    return "Especialidade técnica";
  }

  @Override
  public String getEspecializacao()
  {
    return getEspecialidadeTecnica();
  }

  @Override
  public void setEspecializacao(String especializacao)
  {
    setEspecialidadeTecnica(especializacao);
  }
}
