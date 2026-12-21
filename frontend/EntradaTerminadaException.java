package frontend;

/** Lançada pela Consola quando deixa de haver input para ler. É tratada no Main. */
class EntradaTerminadaException extends RuntimeException
{
  private static final long serialVersionUID = 1L;

  EntradaTerminadaException()
  {
    super("O input terminou.");
  }
}
