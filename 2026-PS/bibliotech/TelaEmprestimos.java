import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaEmprestimos extends JFrame {

    private final EmprestimoDAO dao = new EmprestimoDAO();
    private final DefaultTableModel modelo;
    private final JTable tabela;

    private final JTextField campoLivroId = new JTextField(6);
    private final JTextField campoMatricula = new JTextField(12);
    private final JLabel status = new JLabel("Pronto.");

    public TelaEmprestimos() {
        setTitle("BiblioTech - Empréstimos");
        setSize(880, 440);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        modelo = new DefaultTableModel(new Object[]{"Empréstimo", "ID Livro", "Livro", "Leitor", "Matrícula", "Retirada", "Devolver até"}, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };

        tabela = new JTable(modelo);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton botaoEmprestar = new JButton("Registrar empréstimo");
        JButton botaoDevolver = new JButton("Devolver selecionado");

        topo.add(new JLabel("ID do livro:"));
        topo.add(campoLivroId);
        topo.add(new JLabel("Matrícula do leitor:"));
        topo.add(campoMatricula);
        topo.add(botaoEmprestar);
        topo.add(botaoDevolver);

        add(topo, BorderLayout.NORTH);
        add(status, BorderLayout.SOUTH);

        botaoEmprestar.addActionListener(e -> emprestar());
        botaoDevolver.addActionListener(e -> devolver());

        carregarEmAberto();
    }

    private void carregarEmAberto() {
        try {
            List<Object[]> linhas = dao.listarEmAberto();
            modelo.setRowCount(0);
            for (Object[] linha : linhas) {
                modelo.addRow(linha);
            }
            status.setText("Empréstimos em aberto: " + linhas.size());
        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    private void emprestar() {
        try {
            int livroId = Integer.parseInt(campoLivroId.getText().trim());
            String matricula = campoMatricula.getText().trim();

            String resultado = dao.registrarEmprestimo(livroId, matricula);
            if ("OK".equals(resultado)) {
                campoLivroId.setText("");
                campoMatricula.setText("");
                carregarEmAberto();
                status.setText("Empréstimo registrado com sucesso.");
            } else {
                JOptionPane.showMessageDialog(this, resultado);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "O ID do livro deve ser um número inteiro.");
        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    private void devolver() {
        int linha = tabela.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um empréstimo na tabela para devolver.");
            return;
        }
        int livroId = (int) modelo.getValueAt(linha, 1);
        String titulo = (String) modelo.getValueAt(linha, 2);

        try {
            if (dao.registrarDevolucao(livroId)) {
                carregarEmAberto();
                status.setText("Livro devolvido: " + titulo);
            }
        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    private void avisarBancoFora() {
        status.setText("Erro ao consultar o banco.");
        JOptionPane.showMessageDialog(this, "Não foi possível falar com o banco. Verifique a conexão com o MariaDB.", "Erro de conexão", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaEmprestimos().setVisible(true));
    }
}
