import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaLivros extends JFrame {

    private final LivroDAO dao = new LivroDAO();
    private final DefaultTableModel modelo;
    private final JTextField campoBusca = new JTextField(18);
    private final JLabel status = new JLabel("Pronto.");

    public TelaLivros() {
        setTitle("BiblioTech - Livros");
        setSize(820, 420);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        modelo = new DefaultTableModel(new Object[]{"ID", "Título", "Autor", "Ano"}, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        add(new JScrollPane(new JTable(modelo)), BorderLayout.CENTER);

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton botaoBuscar = new JButton("Buscar");
        JButton botaoTodos = new JButton("Mostrar todos");
        JButton botaoNovo = new JButton("Novo livro");

        topo.add(new JLabel("Título:"));
        topo.add(campoBusca);
        topo.add(botaoBuscar);
        topo.add(botaoTodos);
        topo.add(botaoNovo);

        add(topo, BorderLayout.NORTH);
        add(status, BorderLayout.SOUTH);

        botaoBuscar.addActionListener(e -> buscar());
        botaoTodos.addActionListener(e -> carregarTodos());
        botaoNovo.addActionListener(e -> new TelaCadastroLivro(this, dao, this::carregarTodos).setVisible(true));

        carregarTodos();
    }

    private void carregarTodos() {
        try {
            preencherTabela(dao.listarLivros());
        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    private void buscar() {
        try {
            preencherTabela(dao.buscarLivrosPorTitulo(campoBusca.getText().trim()));
        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    private void preencherTabela(List<Livro> livros) {
        modelo.setRowCount(0);
        for (Livro livro : livros) {
            modelo.addRow(new Object[]{livro.getId(), livro.getTitulo(), livro.getAutor(), livro.getAno()});
        }
        status.setText("Livros exibidos: " + livros.size());
    }

    private void avisarBancoFora() {
        status.setText("Erro ao consultar o banco.");
        JOptionPane.showMessageDialog(this, "Não foi possível falar com o banco. Verifique a conexão com o MariaDB.", "Erro de conexão", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaLivros().setVisible(true));
    }
}
