package backend;

import java.io.Serializable;
import java.util.ArrayList;

public class ListaUtilizadores implements Serializable
{
  private static final long serialVersionUID = 1L;

  private final ArrayList<Utilizador> utilizadores = new ArrayList<>();

  public ArrayList<Utilizador> getUtilizadores()
  {
    return this.utilizadores;
  }

  // O email não distingue maiúsculas de minúsculas e ignora espaços no início e no fim,
  // tal como Utilizador.setEmail (assim " ana@c.pt" encontra "ana@c.pt", também no login).
  public Utilizador procurarUtilizadorPorEmail(String email)
  {
    if (email == null || email.isBlank())
      return null;

    String emailProcurado = email.trim();
    for (Utilizador utilizador : this.utilizadores)
    {
      if (utilizador.getEmail().equalsIgnoreCase(emailProcurado))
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
      throw new EmailJaRegistadoException();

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
      throw new EmailJaRegistadoException();

    utilizador.setEmail(novoEmail);
  }

  public Utilizador autenticar(String email, String password)
  {
    if (email == null || email.isBlank() || password == null || password.isBlank())
      throw new DadosInvalidosException("Email ou password inválidos.");

    Utilizador utilizador = procurarUtilizadorPorEmail(email);
    if (utilizador != null && utilizador.getPassword().equals(password))
      return utilizador;

    return null;
  }
}
