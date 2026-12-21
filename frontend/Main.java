package frontend;

import backend.Persistencia;
import backend.Sistema;
import java.io.IOException;

public class Main
{
  private static final String FICHEIRO_DADOS = "dados.dat";

  public static void main(String[] args)
  {
    Consola consola = new Consola();
    Persistencia persistencia = new Persistencia(FICHEIRO_DADOS);

    Sistema sistema = carregarOuCriar(consola, persistencia);
    if (sistema == null)
      return;

    MenuTerminal menu = new MenuTerminal(consola, sistema, persistencia);
    try
    {
      menu.iniciar();
    } catch (EntradaTerminadaException erro)
    {
      consola.escrever("");
      consola.escrever("O input terminou. A sair do programa.");
    } finally
    {
      // Grava sempre ao sair, seja pela opção "Sair" ou porque o input terminou.
      menu.gravar();
    }
  }

  /**
   * Carrega os dados do ficheiro, se existir. Se não existir, começa um sistema novo
   * com o administrador inicial. Devolve null se não for seguro continuar.
   */
  private static Sistema carregarOuCriar(Consola consola, Persistencia persistencia)
  {
    if (persistencia.existeFicheiro())
    {
      try
      {
        Sistema sistema = persistencia.carregar();
        consola.escrever("Dados carregados de " + persistencia.getCaminho() + ".");
        return sistema;
      } catch (IOException | ClassNotFoundException erro)
      {
        consola.escreverErro("Não foi possível ler " + persistencia.getCaminho() + " (" + erro.getMessage() + ").");

        // O ficheiro é posto de lado para não ser apagado pela próxima gravação.
        try
        {
          String copia = persistencia.guardarCopiaDoFicheiroInvalido();
          consola.escrever("O ficheiro foi guardado como " + copia + ". O programa começa sem dados.");
          consola.esperarEnter();
        } catch (IOException erroCopia)
        {
          consola.escreverErro("Também não foi possível mudar o nome ao ficheiro. "
              + "O programa vai terminar para não o apagar: verifique " + persistencia.getCaminho() + ".");
          return null;
        }
      }
    }

    // Primeira execução (ou ficheiro inválido): sistema novo com o administrador inicial.
    Sistema sistema = new Sistema();
    sistema.registarAdministrador("Administrador", "admin@colonias.pt", "admin");
    return sistema;
  }
}
