package backend;

/** Dados mal preenchidos: campos vazios, email com formato inválido, etc. */
public class DadosInvalidosException extends SistemaException
{
  private static final long serialVersionUID = 1L;

  public DadosInvalidosException(String mensagem)
  {
    super(mensagem);
  }
}
