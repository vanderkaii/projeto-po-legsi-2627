package backend;

import java.io.Serializable;
import java.util.ArrayList;

public class ListaColonias implements Serializable
{
  private static final long serialVersionUID = 1L;

  private final ArrayList<Colonia> colonias;

  public ListaColonias()
  {
    this.colonias = new ArrayList<>();
  }

  public ArrayList<Colonia> getColonias()
  {
    return this.colonias;
  }

  public void adicionarColonia(Colonia colonia)
  {
    if (colonia == null)
      throw new IllegalArgumentException("Colónia inválida.");

    if (this.colonias.contains(colonia))
      throw new IllegalArgumentException("Esta colónia já está registada na lista.");

    this.colonias.add(colonia);
  }

  public void removerColonia(Colonia colonia)
  {
    if (colonia == null || !this.colonias.contains(colonia))
      throw new IllegalArgumentException("Esta colónia não está registada na lista.");

    this.colonias.remove(colonia);
  }
}
