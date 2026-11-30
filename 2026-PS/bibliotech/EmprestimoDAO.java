import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmprestimoDAO {

    private final LivroDAO livroDAO = new LivroDAO();
    private final LeitorDAO leitorDAO = new LeitorDAO();

    public boolean livroDisponivel(int livroId) {
        String sql = "SELECT COUNT(*) FROM emprestimos WHERE livro_id = ? AND data_devolucao IS NULL";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, livroId);
            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt(1) == 0;
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível verificar a disponibilidade do livro.", e);
        }
        return false;
    }

    public int contarEmAbertoPorLeitor(int leitorId) {
        String sql = "SELECT COUNT(*) FROM emprestimos WHERE leitor_id = ? AND data_devolucao IS NULL";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, leitorId);
            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível contar os empréstimos do leitor.", e);
        }
        return 0;
    }

    public String registrarEmprestimo(int livroId, String matricula) {
        Livro livro = livroDAO.buscarLivroPorId(livroId);
        if (livro == null) {
            return "Livro não encontrado.";
        }

        Leitor leitor = leitorDAO.buscarLeitorPorMatricula(matricula);
        if (leitor == null) {
            return "Leitor não encontrado.";
        }

        if (!livroDisponivel(livroId)) {
            return "Este livro já está emprestado.";
        }

        int emAberto = contarEmAbertoPorLeitor(leitor.getId());
        if (emAberto >= leitor.getLimiteEmprestimos()) {
            return "O leitor atingiu o limite de " + leitor.getLimiteEmprestimos() + " livro(s).";
        }

        String sql = "INSERT INTO emprestimos (livro_id, leitor_id, data_retirada, data_prevista) " +
                     "VALUES (?, ?, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 7 DAY))";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, livroId);
            comando.setInt(2, leitor.getId());
            comando.executeUpdate();
            return "OK";
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível registrar o empréstimo.", e);
        }
    }

    public boolean registrarDevolucao(int livroId) {
        String sql = "UPDATE emprestimos SET data_devolucao = CURDATE() " +
                     "WHERE livro_id = ? AND data_devolucao IS NULL";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, livroId);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível registrar a devolução.", e);
        }
    }

    public List<Object[]> listarEmAberto() {
        List<Object[]> linhas = new ArrayList<>();
        String sql = "SELECT e.id, l.id AS livro_id, l.titulo, r.nome, r.matricula, e.data_retirada, e.data_prevista " +
                     "FROM emprestimos e " +
                     "JOIN livros l ON l.id = e.livro_id " +
                     "JOIN leitores r ON r.id = e.leitor_id " +
                     "WHERE e.data_devolucao IS NULL " +
                     "ORDER BY e.data_prevista, l.titulo";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                linhas.add(new Object[]{
                    resultado.getInt("id"),
                    resultado.getInt("livro_id"),
                    resultado.getString("titulo"),
                    resultado.getString("nome"),
                    resultado.getString("matricula"),
                    resultado.getDate("data_retirada"),
                    resultado.getDate("data_prevista")
                });
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível listar os empréstimos em aberto.", e);
        }
        return linhas;
    }
}
