import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LivroDAO {

    public boolean adicionarLivro(String titulo, String autor, int ano) {
        String sql = "INSERT INTO livros (titulo, autor, ano) VALUES (?, ?, ?)";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, titulo);
            comando.setString(2, autor);
            comando.setInt(3, ano);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível cadastrar o livro.", e);
        }
    }

    public List<Livro> listarLivros() {
        List<Livro> livros = new ArrayList<>();
        String sql = "SELECT id, titulo, autor, ano FROM livros ORDER BY titulo";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql);
             ResultSet resultado = comando.executeQuery()) {
            while (resultado.next()) {
                livros.add(montar(resultado));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível listar os livros.", e);
        }
        return livros;
    }

    public Livro buscarLivroPorId(int id) {
        String sql = "SELECT id, titulo, autor, ano FROM livros WHERE id = ?";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            try (ResultSet resultado = comando.executeQuery()) {
                if (resultado.next()) {
                    return montar(resultado);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível buscar o livro por ID.", e);
        }
        return null;
    }

    public List<Livro> buscarLivrosPorTitulo(String termo) {
        List<Livro> livros = new ArrayList<>();
        String sql = "SELECT id, titulo, autor, ano FROM livros WHERE titulo LIKE ? ORDER BY titulo";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, "%" + termo + "%");
            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    livros.add(montar(resultado));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível buscar livros por título.", e);
        }
        return livros;
    }

    public boolean atualizarLivro(int id, String titulo, String autor, int ano) {
        String sql = "UPDATE livros SET titulo = ?, autor = ?, ano = ? WHERE id = ?";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setString(1, titulo);
            comando.setString(2, autor);
            comando.setInt(3, ano);
            comando.setInt(4, id);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível atualizar o livro.", e);
        }
    }

    public boolean excluirLivro(int id) {
        String sql = "DELETE FROM livros WHERE id = ?";
        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, id);
            return comando.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Não foi possível excluir o livro.", e);
        }
    }

    private Livro montar(ResultSet resultado) throws SQLException {
        return new Livro(
            resultado.getInt("id"),
            resultado.getString("titulo"),
            resultado.getString("autor"),
            resultado.getInt("ano")
        );
    }
}
