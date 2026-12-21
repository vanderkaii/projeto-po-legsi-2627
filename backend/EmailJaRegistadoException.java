package backend;

/** O email já pertence a outro utilizador. A mensagem fica definida só aqui. */
public class EmailJaRegistadoException extends DadosInvalidosException
{
  private static final long serialVersionUID = 1L;

  public EmailJaRegistadoException()
  {
    super("Esse email já está registado.");
  }
}
