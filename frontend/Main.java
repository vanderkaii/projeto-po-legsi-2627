package frontend;

import backend.Administrador;
import backend.ListaColonias;
import backend.ListaDescobertas;
import backend.ListaMissoes;
import backend.ListaUtilizadores;
import backend.Login;

public class Main
{
  public static void main(String[] args)
  {
    ListaColonias listaColonias = new ListaColonias();
    ListaMissoes listaMissoes = new ListaMissoes();
    ListaDescobertas listaDescobertas = new ListaDescobertas();
    ListaUtilizadores listaUtilizadores = new ListaUtilizadores();
    Consola consola = new Consola();

    Administrador administrador = new Administrador("Administrador", "admin@exemplo.pt", "senhaAdmin",
        listaColonias, listaMissoes, listaUtilizadores);
    listaUtilizadores.adicionarUtilizador(administrador);

    Login login = new Login(listaUtilizadores);
    MenuTerminal menu = new MenuTerminal(consola, listaColonias, listaMissoes, listaDescobertas,
        listaUtilizadores, login);
    menu.iniciar();
  }
}
