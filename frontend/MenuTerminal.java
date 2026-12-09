package frontend;

import backend.Administrador;
import backend.GestorColonia;
import backend.Habitante;
import backend.ListaColonias;
import backend.ListaDescobertas;
import backend.ListaMissoes;
import backend.ListaUtilizadores;
import backend.Login;
import backend.Utilizador;

public class MenuTerminal extends MenuBase
{
  private final Login login;

  public MenuTerminal(Consola consola, ListaColonias listaColonias, ListaMissoes listaMissoes,
      ListaDescobertas listaDescobertas, ListaUtilizadores listaUtilizadores, Login login)
  {
    super(consola, listaColonias, listaMissoes, listaDescobertas, listaUtilizadores);
    if (login == null)
      throw new IllegalArgumentException("Os serviços da aplicação são inválidos.");
    this.login = login;
  }
  public void iniciar()
  {
    consola.escrever("Sistema de Gestão de Colónias");
    consola.escrever("Conta inicial de administrador: admin@exemplo.pt / senhaAdmin");

    while (true)
    {
      int opcao = consola.lerInteiro(new String[] { "Iniciar sessão", "Sair" });
      if (opcao == 2)
        return;

      String email = consola.lerString("Email institucional:");
      String password = consola.lerString("Palavra-passe:");
      if (email.isBlank() || password.isBlank())
      {
        consola.escreverErro("Preencha o email e a palavra-passe.");
        continue;
      }

      Utilizador utilizador;
      try
      {
        utilizador = login.autenticar(email, password);
      } catch (IllegalArgumentException erro)
      {
        consola.escreverErro(erro.getMessage());
        continue;
      }

      if (utilizador == null)
      {
        consola.escreverErro("Email ou palavra-passe incorretos.");
        continue;
      }

      abrirMenu(utilizador);
    }
  }

  private void abrirMenu(Utilizador utilizador)
  {
    if (utilizador instanceof Administrador)
      new MenuAdministrador(consola, listaColonias, listaMissoes, listaDescobertas, listaUtilizadores)
          .iniciar((Administrador) utilizador);
    else if (utilizador instanceof GestorColonia)
      new MenuGestor(consola, listaColonias, listaMissoes, listaDescobertas, listaUtilizadores)
          .iniciar((GestorColonia) utilizador);
    else if (utilizador instanceof Habitante)
      new MenuHabitante(consola, listaColonias, listaMissoes, listaDescobertas, listaUtilizadores)
          .iniciar((Habitante) utilizador);
    else
      consola.escreverErro("O tipo de conta não tem um menu associado.");
  }
}
