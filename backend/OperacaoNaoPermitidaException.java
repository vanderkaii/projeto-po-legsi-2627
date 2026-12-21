package backend;

/**
 * Uma regra do sistema impede a operação no estado atual: por exemplo, alterar a equipa
 * de uma missão em curso ou remover um habitante que está numa missão planeada.
 */
public class OperacaoNaoPermitidaException extends SistemaException
{
  private static final long serialVersionUID = 1L;

  public OperacaoNaoPermitidaException(String mensagem)
  {
    super(mensagem);
  }
}
