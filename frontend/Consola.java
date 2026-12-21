package frontend;

import java.io.Console;
import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Consola
{
  private final Scanner scanner = new Scanner(System.in);

  public void escrever(String mensagem)
  {
    System.out.println(mensagem);
  }

  public void escreverErro(String mensagem)
  {
    // System.out e não System.err: os dois fluxos não são sincronizados e as mensagens
    // de erro podiam aparecer fora de ordem no terminal.
    System.out.println("Erro: " + mensagem);
  }

  public void escreverTitulo(String titulo)
  {
    escrever("=== " + titulo + " ===");
    escrever("");
  }

  /**
   * Só limpa e pausa quando o programa corre num terminal a sério. Se o input ou o output
   * estiverem redirecionados (por exemplo, ao testar com um ficheiro de input), não há ecrã
   * para limpar nem ninguém para carregar em Enter.
   */
  private boolean emTerminal()
  {
    Console console = System.console();
    return console != null && console.isTerminal();
  }

  public void limparEcra()
  {
    if (!emTerminal())
      return;

    try
    {
      if (System.getProperty("os.name").toLowerCase().contains("windows"))
        new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
      else
      {
        // Códigos ANSI: põe o cursor no início e apaga o ecrã (Linux e macOS).
        System.out.print("\033[H\033[2J");
        System.out.flush();
      }
    } catch (IOException erro)
    {
      // Se não for possível limpar, o programa continua normalmente.
    } catch (InterruptedException erro)
    {
      Thread.currentThread().interrupt();
    }
  }

  /** Dá tempo para ler o resultado de uma ação antes de o ecrã ser limpo. */
  public void esperarEnter()
  {
    if (!emTerminal())
      return;

    escrever("");
    escrever("Prima Enter para continuar...");
    lerLinha();
  }

  // Todas as leituras passam por aqui. Se o input acabar (Ctrl+Z / Ctrl+D ou fim de ficheiro),
  // o programa termina de forma controlada em vez de rebentar.
  private String lerLinha()
  {
    try
    {
      return scanner.nextLine();
    } catch (NoSuchElementException erro)
    {
      throw new EntradaTerminadaException();
    }
  }

  public String lerString(String mensagem)
  {
    escrever(mensagem);
    return lerLinha();
  }

  public int lerInteiro(String[] opcoes)
  {
    escrever("Selecione uma das seguintes opções:");
    for (int i = 0; i < opcoes.length; i++)
      escrever((i + 1) + " - " + opcoes[i]);

    // Em caso de erro, pede outra vez sem voltar a imprimir a lista inteira.
    while (true)
    {
      String texto = lerLinha();
      try
      {
        int numero = Integer.parseInt(texto.trim());
        if (numero >= 1 && numero <= opcoes.length)
          return numero;
      } catch (NumberFormatException erro)
      {
        // Tratado em baixo, com a mesma mensagem dos números fora do intervalo.
      }

      escreverErro("\"" + texto + "\" não é uma opção válida. Escreva um número de 1 a " + opcoes.length + ":");
    }
  }
}
