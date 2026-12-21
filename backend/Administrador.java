package backend;

public class Administrador extends Utilizador
{
  private static final long serialVersionUID = 1L;

  Administrador(String id, String nomeCompleto, String emailInstitucional, String password)
  {
    super(id, nomeCompleto, emailInstitucional, password);
  }

  @Override
  public String getTipo()
  {
    return "Administrador";
  }

  @Override
  public String toString()
  {
    return "Administrador{id='" + getId() + "', nome='" + getNome() + "', email='" + getEmail() + "'}";
  }
}
