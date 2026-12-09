package backend;

public class Login
{
  private final ListaUtilizadores listaUtilizadores;

  public Login(ListaUtilizadores listaUtilizadores)
  {
    if (listaUtilizadores == null)
      throw new IllegalArgumentException("Lista de utilizadores inválida.");

    this.listaUtilizadores = listaUtilizadores;
  }

  public Utilizador autenticar(String email, String password)
  {
    return this.listaUtilizadores.autenticar(email, password);
  }
}
