package backend;

/** O utilizador não tem permissão para a operação (ex.: gerir a missão de outro gestor). */
public class SemPermissaoException extends SistemaException
{
  private static final long serialVersionUID = 1L;

  public SemPermissaoException(String mensagem)
  {
    super(mensagem);
  }
}
