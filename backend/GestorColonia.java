package backend;

public class GestorColonia extends Utilizador
{
  private static final long serialVersionUID = 1L;

  GestorColonia(String id, String nome, String email, String password)
  {
    super(id, nome, email, password);
  }

  @Override
  public String getTipo()
  {
    return "Gestor";
  }

  void verificarPermissao(Missao missao)
  {
    if (missao == null)
      throw new IllegalArgumentException("Missão inválida.");

    if (missao.getGestor() != this)
      throw new SemPermissaoException("Não tem permissão para gerir esta missão.");
  }

  public void mudarObjetivo(String novoObjetivo, Missao missao)
  {
    verificarPermissao(missao);
    missao.setObjetivo(novoObjetivo);
  }

  public void mudarDesignacao(String novaDesignacao, Missao missao)
  {
    verificarPermissao(missao);
    missao.setDesignacao(novaDesignacao);
  }

  public void mudarColoniaDaMissao(Colonia novaColonia, Missao missao)
  {
    verificarPermissao(missao);

    if (novaColonia == null)
      throw new IllegalArgumentException("Colónia inválida.");

    // Verificado antes de esvaziar a equipa, para o erro falar da colónia e não da equipa.
    missao.verificarPodeMudarColonia();
    missao.removerTodosParticipantes();
    missao.setColonia(novaColonia);
  }

  public void adicionarParticipante(Habitante habitante, Missao missao)
  {
    verificarPermissao(missao);
    missao.adicionarParticipante(habitante);
  }

  public void removerParticipante(Habitante habitante, Missao missao)
  {
    verificarPermissao(missao);
    missao.removerParticipante(habitante);
  }

  public void iniciarMissao(Missao missao)
  {
    verificarPermissao(missao);
    missao.iniciarMissao();
  }

  public void concluirMissao(Missao missao)
  {
    verificarPermissao(missao);
    missao.concluirMissao();
  }

  @Override
  public String toString()
  {
    return "GestorColonia{id='" + getId() + "', nome='" + getNome() + "', email='" + getEmail() + "'}";
  }
}
