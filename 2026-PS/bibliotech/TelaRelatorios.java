import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class TelaRelatorios extends JFrame {

    private final RelatorioDAO dao = new RelatorioDAO();

    private final DefaultTableModel modelo = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };

    private final JLabel status = new JLabel("Escolha um relatório.");
    private String tituloAtual = "";
    private String[] colunasAtuais = new String[0];
    private List<Object[]> linhasAtuais = List.of();

    public TelaRelatorios() {
        setTitle("BiblioTech - Relatórios");
        setSize(900, 440);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        add(new JScrollPane(new JTable(modelo)), BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton botaoAcervo = new JButton("Acervo e situação");
        JButton botaoEmAberto = new JButton("Emprestados agora");
        JButton botaoAtrasados = new JButton("Atrasados");
        JButton botaoPorLeitor = new JButton("Por leitor");
        JButton botaoExportar = new JButton("Exportar CSV");

        botoes.add(botaoAcervo);
        botoes.add(botaoEmAberto);
        botoes.add(botaoAtrasados);
        botoes.add(botaoPorLeitor);
        botoes.add(botaoExportar);

        add(botoes, BorderLayout.NORTH);
        add(status, BorderLayout.SOUTH);

        botaoAcervo.addActionListener(e -> acervo());
        botaoEmAberto.addActionListener(e -> emAberto());
        botaoAtrasados.addActionListener(e -> atrasados());
        botaoPorLeitor.addActionListener(e -> porLeitor());
        botaoExportar.addActionListener(e -> exportarCsv());
    }

    private void acervo() {
        try {
            mostrar("Acervo e situação", RelatorioDAO.COLUNAS_ACERVO, dao.acervoComSituacao());
        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    private void emAberto() {
        try {
            mostrar("Emprestados agora", RelatorioDAO.COLUNAS_EM_ABERTO, dao.emprestimosEmAberto());
        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    private void atrasados() {
        try {
            mostrar("Atrasados", RelatorioDAO.COLUNAS_ATRASADOS, dao.emprestimosAtrasados());
        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    private void porLeitor() {
        try {
            mostrar("Por leitor", RelatorioDAO.COLUNAS_POR_LEITOR, dao.emprestimosPorLeitor());
        } catch (PersistenciaException e) {
            avisarBancoFora();
        }
    }

    private void mostrar(String titulo, String[] colunas, List<Object[]> linhas) {
        this.tituloAtual = titulo;
        this.colunasAtuais = colunas;
        this.linhasAtuais = linhas;

        modelo.setColumnIdentifiers(colunas);
        modelo.setRowCount(0);

        for (Object[] linha : linhas) {
            modelo.addRow(linha);
        }

        status.setText(titulo + ": " + linhas.size() + " linha(s).");
    }

    private void exportarCsv() {
        if (colunasAtuais.length == 0) {
            JOptionPane.showMessageDialog(this, "Gere um relatório antes de exportar.");
            return;
        }
        String nomeArquivo = "relatorio_" + tituloAtual.toLowerCase()
            .replaceAll("[^a-z0-9]+", "_") + ".csv";

        try (PrintWriter out = new PrintWriter(new FileWriter(nomeArquivo, StandardCharsets.UTF_8))) {
            out.println(String.join(";", colunasAtuais));
            for (Object[] linha : linhasAtuais) {
                String[] textos = new String[linha.length];
                for (int i = 0; i < linha.length; i++) {
                    textos[i] = linha[i] == null ? "" : String.valueOf(linha[i]);
                }
                out.println(String.join(";", textos));
            }
            status.setText("Exportado para " + nomeArquivo);
            JOptionPane.showMessageDialog(this, "Relatório salvo em: " + nomeArquivo);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar o arquivo CSV.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void avisarBancoFora() {
        status.setText("Erro ao consultar o banco.");
        JOptionPane.showMessageDialog(this, "Não foi possível falar com o banco. Verifique a conexão com o MariaDB.", "Erro de conexão", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaRelatorios().setVisible(true));
    }
}
