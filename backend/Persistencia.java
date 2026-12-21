package backend;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Grava e carrega o Sistema num ficheiro, usando a serialização do Java.
 */
public class Persistencia
{
  private final Path ficheiro;
  private final Path ficheiroTemporario;

  public Persistencia(String caminho)
  {
    if (caminho == null || caminho.isBlank())
      throw new IllegalArgumentException("Caminho do ficheiro inválido.");

    this.ficheiro = Paths.get(caminho);
    this.ficheiroTemporario = Paths.get(caminho + ".tmp");
  }

  public String getCaminho()
  {
    return this.ficheiro.toString();
  }

  public boolean existeFicheiro()
  {
    return Files.exists(this.ficheiro);
  }

  /**
   * Escreve primeiro num ficheiro temporário e só depois o põe no lugar do verdadeiro.
   * Assim, se o programa for interrompido a meio da escrita, o ficheiro antigo continua intacto.
   */
  public void guardar(Sistema sistema) throws IOException
  {
    if (sistema == null)
      throw new IllegalArgumentException("Sistema inválido.");

    try (ObjectOutputStream saida = new ObjectOutputStream(Files.newOutputStream(this.ficheiroTemporario)))
    {
      saida.writeObject(sistema);
    }

    Files.move(this.ficheiroTemporario, this.ficheiro, StandardCopyOption.REPLACE_EXISTING);
  }

  public Sistema carregar() throws IOException, ClassNotFoundException
  {
    try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(this.ficheiro)))
    {
      Object lido = entrada.readObject();
      if (!(lido instanceof Sistema))
        throw new IOException("O ficheiro não contém dados do sistema.");

      return (Sistema) lido;
    }
  }

  /**
   * Muda o nome a um ficheiro que não se conseguiu ler, para não ser substituído
   * pela próxima gravação. Devolve o novo caminho.
   */
  public String guardarCopiaDoFicheiroInvalido() throws IOException
  {
    Path copia = Paths.get(this.ficheiro + ".invalido-" + System.currentTimeMillis());
    Files.move(this.ficheiro, copia);
    return copia.toString();
  }
}
