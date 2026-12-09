package frontend;

import backend.Cientista;
import backend.Descoberta;
import backend.Engenheiro;
import backend.Habitante;
import backend.ListaColonias;
import backend.ListaDescobertas;
import backend.ListaMissoes;
import backend.ListaUtilizadores;
import backend.Missao;
import java.util.ArrayList;
import java.util.List;

public class MenuHabitante extends MenuBase
{
  MenuHabitante(Consola consola, ListaColonias listaColonias, ListaMissoes listaMissoes,
      ListaDescobertas listaDescobertas, ListaUtilizadores listaUtilizadores)
  {
    super(consola, listaColonias, listaMissoes, listaDescobertas, listaUtilizadores);
  }

  public void iniciar(Habitante habitante)
  {
    consola.escrever("Sessão iniciada como habitante: " + habitante.getNome());

    while (true)
    {
      int opcao = consola.lerInteiro(new String[] {
          "Visão geral", "Missões", "Descobertas", "Os meus dados", "Terminar sessão"
      });
      switch (opcao)
      {
        case 1:
          mostrarAreaPessoal(habitante);
          break;
        case 2:
          menuMissoesHabitante(habitante);
          break;
        case 3:
          listarDescobertasHabitante(habitante);
          break;
        case 4:
          editarDadosPessoais(habitante);
          break;
        case 5:
          return;
        default:
          throw new IllegalStateException("Opção de habitante inesperada.");
      }
    }
  }

  private void mostrarAreaPessoal(Habitante habitante)
  {
    int missoesParticipadas = 0;
    int missoesConcluidas = 0;
    int descobertas = 0;
    for (Missao missao : listaMissoes.getMissoes())
    {
      if (missao.getEquipaParticipante().contains(habitante))
      {
        missoesParticipadas++;
        if (missao.getEstado() == Missao.EstadoMissao.Concluida)
          missoesConcluidas++;
      }
    }
    for (Descoberta descoberta : listaDescobertas.getDescobertas())
    {
      if (descoberta.getHabitanteResponsavel() == habitante)
        descobertas++;
    }

    consola.escrever("ID: " + habitante.getId());
    consola.escrever("Nome: " + habitante.getNome());
    consola.escrever("Email: " + habitante.getEmail());
    consola.escrever("Profissão: " + habitante.getProfissao());
    if (habitante instanceof Cientista)
      consola.escrever("Área científica: " + ((Cientista) habitante).getAreaCientifica());
    else if (habitante instanceof Engenheiro)
      consola.escrever("Especialidade técnica: " + ((Engenheiro) habitante).getEspecialidadeTecnica());
    consola.escrever("Colónia: "
        + (habitante.getColonia() == null ? "sem colónia" : habitante.getColonia().getNome()));
    consola.escrever("Missões realizadas: " + missoesParticipadas);
    consola.escrever("Missões concluídas: " + missoesConcluidas);
    consola.escrever("Descobertas registadas: " + descobertas);
  }

  private void menuMissoesHabitante(Habitante habitante)
  {
    int opcao = consola.lerInteiro(
        new String[] { "Todas", "Planeadas", "Em curso", "Concluídas", "Voltar" });
    if (opcao == 5)
      return;

    List<Missao> missoes = new ArrayList<>();
    for (Missao missao : listaMissoes.getMissoes())
    {
      if (!missao.getEquipaParticipante().contains(habitante))
        continue;

      if (opcao == 1
          || (opcao == 2 && missao.getEstado() == Missao.EstadoMissao.Planeada)
          || (opcao == 3 && missao.getEstado() == Missao.EstadoMissao.EmCurso)
          || (opcao == 4 && missao.getEstado() == Missao.EstadoMissao.Concluida))
        missoes.add(missao);
    }

    listarMissoes(missoes);
  }

  private void listarDescobertasHabitante(Habitante habitante)
  {
    boolean encontrou = false;
    for (Descoberta descoberta : listaDescobertas.getDescobertas())
    {
      if (descoberta.getHabitanteResponsavel() == habitante)
      {
        consola.escrever(descoberta.getId() + " | " + descoberta.getTipo() + " | "
            + descoberta.getData() + " | " + descoberta.getDescricao());
        encontrou = true;
      }
    }

    if (!encontrou)
      consola.escrever("Ainda não tens descobertas registadas.");
  }

  private void editarDadosPessoais(Habitante habitante)
  {
    consola.escrever("ID: " + habitante.getId());
    consola.escrever("Nome: " + habitante.getNome());
    consola.escrever("Email: " + habitante.getEmail());
    consola.escrever("Tipo: " + habitante.getProfissao());

    String nome = consola.lerString("Novo nome (Enter para manter):");
    String email = consola.lerString("Novo email (Enter para manter):");
    String password = consola.lerString("Nova palavra-passe (Enter para manter):");
    String campoEspecifico = "";
    if (habitante instanceof Cientista)
      campoEspecifico = consola.lerString("Nova área científica (Enter para manter):");
    else if (habitante instanceof Engenheiro)
      campoEspecifico = consola.lerString("Nova especialidade técnica (Enter para manter):");

    String valorEspecifico = campoEspecifico;
    try
    {
      if (!email.isBlank())
        listaUtilizadores.alterarEmail(habitante, email);
      if (!nome.isBlank())
        habitante.setNome(nome);
      if (!password.isBlank())
        habitante.setPassword(password);
      if (habitante instanceof Cientista && !valorEspecifico.isBlank())
        ((Cientista) habitante).setAreaCientifica(valorEspecifico);
      else if (habitante instanceof Engenheiro && !valorEspecifico.isBlank())
        ((Engenheiro) habitante).setEspecialidadeTecnica(valorEspecifico);
    } catch (IllegalArgumentException | IllegalStateException erro)
    {
      consola.escreverErro(erro.getMessage());
    }
  }
}
