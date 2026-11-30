import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RelatorioDAO {

    public static final String[] COLUNAS_ACERVO =
        {"ID", "Título", "Autor", "Ano", "Situação"};

    public static final String[] COLUNAS_EM_ABERTO =
        {"Livro", "Leitor", "Matrícula", "Retirada", "Devolver até"};

    public static final String[] COLUNAS_ATRASADOS =
        {"Livro", "Leitor", "Matrícula", "Devolver até", "Dias de atraso"};

    public static final String[] COLUNAS_POR_LEITOR =
        {"Leitor", "Matrícula", "Empréstimos", "Em mãos agora"};

    public List<Object[]> acervoComSituacao() {
        String sql =
            "SELECT l.id, l.titulo, l.autor, l.ano, " +
            "IF(e.id IS NULL, 'disponível', 'emprestado') AS situacao " +
            "FROM livros l " +
            "LEFT JOIN emprestimos e ON e.livro_id = l.id AND e.data_devolucao IS NULL " +
            "ORDER BY l.titulo";
        return consultar(sql, 5);
    }

    public List<Object[]> emprestimosEmAberto() {
        String sql =
            "SELECT l.titulo, r.nome, r.matricula, e.data_retirada, e.data_prevista " +
            "FROM emprestimos e " +
            "JOIN livros l ON l.id = e.livro_id " +
            "JOIN leitores r ON r.id = e.leitor_id " +
            "WHERE e.data_devolucao IS NULL " +
            "ORDER BY l.titulo";
        return consultar(sql, 5);
    }

    public List<Object[]> emprestimosAtrasados() {
        String sql =
            "SELECT l.titulo, r.nome, r.matricula, e.data_prevista, " +
            "DATEDIFF(CURDATE(), e.data_prevista) AS dias_de_atraso " +
            "FROM emprestimos e " +
            "JOIN livros l ON l.id = e.livro_id " +
            "JOIN leitores r ON r.id = e.leitor_id " +
            "WHERE e.data_devolucao IS NULL AND e.data_prevista < CURDATE() " +
            "ORDER BY dias_de_atraso DESC, l.titulo";
        return consultar(sql, 5);
    }

    public List<Object[]> emprestimosPorLeitor() {
        String sql =
            "SELECT r.nome, r.matricula, COUNT(e.id) AS emprestimos, " +
            "COUNT(e.id) - COUNT(e.data_devolucao) AS em_maos " +
            "FROM leitores r " +
            "LEFT JOIN emprestimos e ON e.leitor_id = r.id " +
            "GROUP BY r.id, r.nome, r.matricula " +
            "ORDER BY r.nome";
        return consultar(sql, 4);
    }

    private List<Object[]> consultar(String sql, int colunas) {
        List<Object[]> linhas = new ArrayList<>();

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {

            while (resultado.next()) {
                Object[] linha = new Object[colunas];
                for (int i = 0; i < colunas; i++) {
                    linha[i] = resultado.getObject(i + 1);
                }
                linhas.add(linha);
            }

        } catch (SQLException e) {
            throw new PersistenciaException(
                "Não foi possível gerar o relatório.", e
            );
        }

        return linhas;
    }
}
