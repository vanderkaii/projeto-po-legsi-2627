package backend;

public abstract class Utilizador
{
  private String nome;
  private String email;
  private String password;
  
  public Utilizador(String nome, String email, String password)
  {
    setNome(nome);
    setEmail(email);
    setPassword(password);
  }

  public String getNome()
  {
    return nome;
  }

  public void setNome(String nome)
  {
    if (nome == null || nome.isEmpty())
    {
      throw new IllegalArgumentException("O nome não pode estar vazio");
    }
    
    this.nome = nome;
  }

  public String getEmail()
  {
    return email;
  }

  public void setEmail(String email)
  {
    if (email == null || email.isEmpty() || !email.contains("@") || !email.contains("."))
    {
      throw new IllegalArgumentException("Email inválido");
    }

    this.email = email;
  }

  public String getPassword()
  {
    return this.password;
  }

  public void setPassword(String password)
  {
    if (password == null || password.isEmpty())
    {
      throw new IllegalArgumentException("Password inválida");
    }
    this.password = password;
  }

}