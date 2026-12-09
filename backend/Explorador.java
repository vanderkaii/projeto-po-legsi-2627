package backend;

public class Explorador extends Habitante
{
  public Explorador(String nome, String email, String password)
  {
    super(nome, email, password);
    setProfissao("Explorador");
  }
}
