package backend;

import java.util.ArrayList;

public class ListaUtilizadores
{
  private final ArrayList<Utilizador> utilizadores = new ArrayList<>();

  public ArrayList<Utilizador> getUtilizadores()
  {
    return this.utilizadores;
  }

  public void verHabitantesSemColonia()
  {
    for (Utilizador utilizador : this.utilizadores)
    {
      if (utilizador instanceof Habitante)
      {
        Habitante habitante = (Habitante) utilizador;
        if (habitante.getColonia() == null)
          System.out.println(habitante);
      }
    }
  }

  public Utilizador procurarUtilizadorPorEmail(String email)
  {
    if (email == null || email.isBlank())
      return null;

    for (Utilizador utilizador : this.utilizadores)
    {
      if (utilizador.getEmail().equals(email))
        return utilizador;
    }

    return null;
  }

  public void adicionarUtilizador(Utilizador utilizador)
  {
    if (utilizador == null)
      throw new IllegalArgumentException("Utilizador inválido.");

    if (this.utilizadores.contains(utilizador))
      throw new IllegalArgumentException("Este utilizador já está registado.");

    if (procurarUtilizadorPorEmail(utilizador.getEmail()) != null)
      throw new IllegalArgumentException("Esse email já está registado.");

    this.utilizadores.add(utilizador);
  }

  public void removerUtilizador(Utilizador utilizador)
  {
    if (utilizador == null || !this.utilizadores.contains(utilizador))
      throw new IllegalArgumentException("Este utilizador não está registado.");

    this.utilizadores.remove(utilizador);
  }

  public void alterarEmail(Utilizador utilizador, String novoEmail)
  {
    if (utilizador == null || !this.utilizadores.contains(utilizador))
      throw new IllegalArgumentException("Este utilizador não está registado.");

    Utilizador utilizadorComEmail = procurarUtilizadorPorEmail(novoEmail);
    if (utilizadorComEmail != null && utilizadorComEmail != utilizador)
      throw new IllegalArgumentException("Esse email já está registado.");

    utilizador.setEmail(novoEmail);
  }

  public Utilizador autenticar(String email, String password)
  {
    if (email == null || email.isBlank() || password == null || password.isBlank())
      throw new IllegalArgumentException("Email ou password invalidos");

    for (Utilizador utilizador : utilizadores)
    {
      if (utilizador.getEmail().equals(email) && utilizador.getPassword().equals(password))
        return utilizador;
    }

    return null;
  }
}
