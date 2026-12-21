package backend;

/**
 * Base de todos os erros que o utilizador pode provocar: dados mal preenchidos, regras
 * do sistema que impedem uma operação ou falta de permissão.
 *
 * Os menus apanham só este tipo (e as subclasses). Os erros de programação (por exemplo,
 * passar null a um método) continuam a ser IllegalArgumentException / IllegalStateException
 * e não são apanhados, para que um bug apareça logo em vez de ficar escondido.
 *
 * É abstrata porque se lança sempre uma das subclasses, que dizem o tipo de erro.
 */
public abstract class SistemaException extends RuntimeException
{
  private static final long serialVersionUID = 1L;

  protected SistemaException(String mensagem)
  {
    super(mensagem);
  }
}
