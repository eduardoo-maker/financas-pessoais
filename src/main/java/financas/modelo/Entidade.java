package financas.modelo;

/**
 * Interface implementada por todos os objetos que podem ser guardados
 * em um repositório. Garante que todo registro tenha um identificador.
 */
public interface Entidade {

    int getId();

    void setId(int id);
}
