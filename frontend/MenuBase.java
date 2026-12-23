package frontend;

import backend.Colonia;
import backend.Descoberta;
import backend.IEspecializado;
import backend.Habitante;
import backend.Missao;
import backend.Persistencia;
import backend.Sistema;
import backend.SistemaException;
import backend.Utilizador;
import java.io.IOException;
import java.util.List;

abstract class MenuBase
{
  protected final Consola consola;
  protected final Sistema sistema;
  protected final Persistencia persistencia;

  protected MenuBase(Consola consola, Sistema sistema, Persistencia persistencia)
  {
    if (consola == null || sistema == null || persistencia == null)
      throw new IllegalArgumentException("Os serviços da aplicação são inválidos.");

    this.consola = consola;
    this.sistema = sistema;
    this.persistencia = persistencia;
  }

  /**
   * Grava o estado atual. Os menus chamam-no depois de cada opção, para que uma
   * interrupção do programa (janela fechada, falha de energia) perca no máximo a última ação.
   */
  protected void gravar()
  {
    try
    {
      persistencia.guardar(sistema);
    } catch (IOException erro)
    {
      consola.escreverErro("Não foi possível gravar os dados em " + persistencia.getCaminho() + ": "
          + erro.getMessage());
    }
  }

  protected void listarMissoes(List<Missao> missoes)
  {
    if (missoes.isEmpty())
    {
      consola.escrever("Ainda não existem missões.");
      return;
    }

    for (Missao missao : missoes)
      consola.escrever(rotuloMissao(missao));
  }

  /** Mostra todos os dados de uma missão, incluindo quem está na equipa e as descobertas. */
  protected void mostrarDetalhesMissao(Missao missao)
  {
    consola.escrever("ID: " + missao.getId());
    consola.escrever("Designação: " + missao.getDesignacao());
    consola.escrever("Objetivo: " + missao.getObjetivo());
    consola.escrever("Colónia: " + missao.getColonia().getNome());
    consola.escrever("Gestor: " + missao.getGestor().getNome());
    consola.escrever("Estado: " + missao.getEstado());

    consola.escrever("");
    consola.escrever("Equipa (" + missao.getEquipaParticipante().size() + "):");
    if (missao.getEquipaParticipante().isEmpty())
      consola.escrever("  Sem participantes.");
    for (Habitante habitante : missao.getEquipaParticipante())
    {
      // Numa missão concluída podem aparecer habitantes que entretanto foram removidos do sistema.
      String removido = sistema.getHabitantes().contains(habitante) ? "" : " (removido do sistema)";
      consola.escrever("  " + rotuloHabitante(habitante) + removido);
    }

    consola.escrever("");
    consola.escrever("Descobertas (" + missao.getDescobertas().size() + "):");
    if (missao.getDescobertas().isEmpty())
      consola.escrever("  Sem descobertas.");
    for (Descoberta descoberta : missao.getDescobertas())
      consola.escrever("  " + rotuloDescoberta(descoberta));
  }

  protected void listarDescobertas(List<Descoberta> descobertas, String mensagemVazia)
  {
    if (descobertas.isEmpty())
    {
      consola.escrever(mensagemVazia);
      return;
    }

    for (Descoberta descoberta : descobertas)
      consola.escrever(rotuloDescoberta(descoberta));
  }

  protected String rotuloUtilizador(Utilizador utilizador)
  {
    return utilizador.getId() + " | " + utilizador.getNome() + " | " + utilizador.getEmail() + " | "
        + utilizador.getTipo();
  }

  protected String rotuloHabitante(Habitante habitante)
  {
    return habitante.getId() + " | " + habitante.getNome() + " | " + habitante.getProfissao();
  }

  protected String rotuloColonia(Colonia colonia)
  {
    return colonia.getId() + " | " + colonia.getNome() + " | " + colonia.getPlaneta();
  }

  protected String rotuloMissao(Missao missao)
  {
    return missao.getId() + " | " + missao.getDesignacao() + " | " + missao.getColonia().getNome() + " | "
        + missao.getEstado() + " | participantes: " + missao.getEquipaParticipante().size();
  }

  protected String rotuloDescoberta(Descoberta descoberta)
  {
    return descoberta.getId() + " | " + descoberta.getTipo() + " | " + descoberta.getData() + " | "
        + descoberta.getHabitanteResponsavel().getNome() + " | " + descoberta.getDescricao();
  }

  protected Colonia escolherColonia(String mensagem, List<Colonia> opcoes)
  {
    String[] descricoes = new String[opcoes.size()];
    for (int i = 0; i < opcoes.size(); i++)
      descricoes[i] = rotuloColonia(opcoes.get(i));

    int indice = escolherIndice(mensagem, descricoes);
    return indice < 0 ? null : opcoes.get(indice);
  }

  protected Utilizador escolherUtilizador(String mensagem, List<Utilizador> opcoes)
  {
    String[] descricoes = new String[opcoes.size()];
    for (int i = 0; i < opcoes.size(); i++)
      descricoes[i] = rotuloUtilizador(opcoes.get(i));

    int indice = escolherIndice(mensagem, descricoes);
    return indice < 0 ? null : opcoes.get(indice);
  }

  protected Habitante escolherHabitante(String mensagem, List<Habitante> opcoes)
  {
    String[] descricoes = new String[opcoes.size()];
    for (int i = 0; i < opcoes.size(); i++)
      descricoes[i] = rotuloHabitante(opcoes.get(i));

    int indice = escolherIndice(mensagem, descricoes);
    return indice < 0 ? null : opcoes.get(indice);
  }

  protected Missao escolherMissao(String mensagem, List<Missao> opcoes)
  {
    String[] descricoes = new String[opcoes.size()];
    for (int i = 0; i < opcoes.size(); i++)
      descricoes[i] = rotuloMissao(opcoes.get(i));

    int indice = escolherIndice(mensagem, descricoes);
    return indice < 0 ? null : opcoes.get(indice);
  }

  protected int escolherIndice(String mensagem, String[] opcoes)
  {
    if (opcoes.length == 0)
    {
      consola.escreverErro("Não existem opções disponíveis.");
      return -1;
    }

    consola.escrever(mensagem);
    return consola.lerInteiro(opcoes) - 1;
  }

  /**
   * Para habitantes com especialização (Cientista, Engenheiro), pede o novo valor do campo.
   * Devolve "" se o utilizador não tiver especialização ou carregar só em Enter.
   */
  protected String lerNovaEspecializacao(Utilizador utilizador)
  {
    if (!(utilizador instanceof IEspecializado))
      return "";

    String campo = ((IEspecializado) utilizador).getNomeEspecializacao().toLowerCase();
    return consola.lerString("Nova " + campo + " (Enter para manter):");
  }

  /**
   * "Os meus dados": o utilizador com sessão iniciada altera o próprio nome, email e palavra-passe
   * (e a especialização, se for Cientista ou Engenheiro). Serve aos três menus.
   */
  protected void editarDadosPessoais(Utilizador utilizador)
  {
    consola.escrever("ID: " + utilizador.getId());
    consola.escrever("Nome: " + utilizador.getNome());
    consola.escrever("Email: " + utilizador.getEmail());
    consola.escrever("Tipo: " + utilizador.getTipo());

    String nome = consola.lerString("Novo nome (Enter para manter):");
    String email = consola.lerString("Novo email (Enter para manter):");
    String password = consola.lerString("Nova palavra-passe (Enter para manter):");
    String campoEspecifico = lerNovaEspecializacao(utilizador);

    try
    {
      if (!email.isBlank())
        sistema.alterarEmail(utilizador, email);
      if (!nome.isBlank())
        utilizador.setNome(nome);
      if (!password.isBlank())
        utilizador.setPassword(password);
      if (utilizador instanceof IEspecializado && !campoEspecifico.isBlank())
        ((IEspecializado) utilizador).setEspecializacao(campoEspecifico);

      boolean alterou = !email.isBlank() || !nome.isBlank() || !password.isBlank() || !campoEspecifico.isBlank();
      consola.escrever(alterou ? "Dados atualizados." : "Nenhuma alteração feita.");
    } catch (SistemaException erro)
    {
      consola.escreverErro(erro.getMessage());
    }
  }

  protected boolean confirmar(String mensagem)
  {
    consola.escrever(mensagem);
    return consola.lerInteiro(new String[] { "Sim", "Não" }) == 1;
  }
}
