package backend;

public class Explorador extends Habitante
{
  private static final long serialVersionUID = 1L;

  Explorador(String id, String nome, String email, String password)
  {
    super(id, nome, email, password);
  }

  @Override
  public String getProfissao()
  {
    return "Explorador";
  }
}
