package backend;

/**
 * Habitantes com uma especialização própria da profissão: a área científica do Cientista
 * ou a especialidade técnica do Engenheiro. O Explorador não tem.
 *
 * Permite aos menus tratar estes campos sem saber qual é a profissão concreta: basta
 * verificar se o habitante é Especializado. Uma profissão nova com especialização só
 * tem de implementar esta interface.
 */
public interface IEspecializado
{
  /** O nome do campo, para mostrar ao utilizador (ex.: "Área científica"). */
  String getNomeEspecializacao();

  String getEspecializacao();

  void setEspecializacao(String especializacao);
}
