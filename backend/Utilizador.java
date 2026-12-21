package backend;

import java.io.Serializable;

public abstract class Utilizador implements Serializable
{
  private static final long serialVersionUID = 1L;

  private final String id;
  private String nome;
  private String email;
  private String password;

  protected Utilizador(String id, String nome, String email, String password)
  {
    if (id == null || id.isBlank())
      throw new IllegalArgumentException("ID inválido.");

    this.id = id;
    setNome(nome);
    setEmail(email);
    setPassword(password);
  }

  public String getId()
  {
    return this.id;
  }

  public abstract String getTipo();

  public String getNome()
  {
    return this.nome;
  }

  public void setNome(String nome)
  {
    if (nome == null || nome.isBlank())
      throw new DadosInvalidosException("O nome não pode estar vazio.");

    this.nome = nome;
  }

  public String getEmail()
  {
    return this.email;
  }

  // Os espaços no início e no fim são ignorados (ex.: " ana@c.pt" fica "ana@c.pt").
  // Espaços no meio não são permitidos.
  void setEmail(String email)
  {
    if (email == null || email.isBlank())
      throw new DadosInvalidosException("Email inválido.");

    email = email.trim();

    if (email.contains(" "))
      throw new DadosInvalidosException("O email não pode ter espaços.");

    if (!email.contains("@") || !email.contains("."))
      throw new DadosInvalidosException("Email inválido.");

    this.email = email;
  }

  public String getPassword()
  {
    return this.password;
  }

  public void setPassword(String password)
  {
    if (password == null || password.isBlank())
      throw new DadosInvalidosException("Password inválida.");

    this.password = password;
  }
}
