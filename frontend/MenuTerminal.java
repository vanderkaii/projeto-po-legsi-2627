package frontend;

import backend.Administrador;
import backend.GestorColonia;
import backend.Habitante;
import backend.Persistencia;
import backend.Sistema;
import backend.SistemaException;
import backend.Utilizador;

public class MenuTerminal extends MenuBase
{
  public MenuTerminal(Consola consola, Sistema sistema, Persistencia persistencia)
  {
    super(consola, sistema, persistencia);
  }

  public void iniciar()
  {
    while (true)
    {
      consola.limparEcra();
      consola.escreverTitulo("Sistema de Gestão de Colónias");
      consola.escrever("Conta inicial de administrador: admin@colonias.pt / admin");
      consola.escrever("");

      int opcao = consola.lerInteiro(new String[] { "Iniciar sessão", "Sair" });
      if (opcao == 2)
        return;

      String email = consola.lerString("Email institucional:");
      String password = consola.lerString("Palavra-passe:");
      if (email.isBlank() || password.isBlank())
      {
        consola.escreverErro("Preencha o email e a palavra-passe.");
        consola.esperarEnter();
        continue;
      }

      Utilizador utilizador;
      try
      {
        utilizador = sistema.autenticar(email, password);
      } catch (SistemaException erro)
      {
        consola.escreverErro(erro.getMessage());
        consola.esperarEnter();
        continue;
      }

      if (utilizador == null)
      {
        consola.escreverErro("Email ou palavra-passe incorretos.");
        consola.esperarEnter();
        continue;
      }

      try
      {
        abrirMenu(utilizador);
      } catch (SistemaException erro)
      {
        // Último recurso: se um erro escapar a todos os menus, volta ao ecrã de entrada.
        consola.escreverErro(erro.getMessage());
        consola.esperarEnter();
      }
      gravar();
    }
  }

  private void abrirMenu(Utilizador utilizador)
  {
    if (utilizador instanceof Administrador)
      new MenuAdministrador(consola, sistema, persistencia).iniciar((Administrador) utilizador);
    else if (utilizador instanceof GestorColonia)
      new MenuGestor(consola, sistema, persistencia).iniciar((GestorColonia) utilizador);
    else if (utilizador instanceof Habitante)
      new MenuHabitante(consola, sistema, persistencia).iniciar((Habitante) utilizador);
    else
      consola.escreverErro("O tipo de conta não tem um menu associado.");
  }
}
