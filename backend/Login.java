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

  public boolean autenticar(String email, String password)
  {
    if (email == null || password == null)
      return false;

    Utilizador utilizador = this.listaUtilizadores.procurarUtilizadorPorEmail(email);
    return utilizador != null && utilizador.getPassword().equals(password);
  }
}
