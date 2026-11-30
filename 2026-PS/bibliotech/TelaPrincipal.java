import javax.swing.*;
import java.awt.*;

public class TelaPrincipal extends JFrame {

    public TelaPrincipal() {
        setTitle("BiblioTech - Sistema de Biblioteca");
        setSize(420, 260);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new GridLayout(4, 1, 10, 10));

        JButton botaoLivros = new JButton("Livros");
        JButton botaoLeitores = new JButton("Leitores");
        JButton botaoEmprestimos = new JButton("Empréstimos");
        JButton botaoRelatorios = new JButton("Relatórios");

        add(botaoLivros);
        add(botaoLeitores);
        add(botaoEmprestimos);
        add(botaoRelatorios);

        botaoLivros.addActionListener(e -> new TelaLivros().setVisible(true));
        botaoLeitores.addActionListener(e -> new TelaLeitores().setVisible(true));
        botaoEmprestimos.addActionListener(e -> new TelaEmprestimos().setVisible(true));
        botaoRelatorios.addActionListener(e -> new TelaRelatorios().setVisible(true));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }
}
