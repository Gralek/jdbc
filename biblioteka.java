import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class biblioteka extends JFrame {

    private JTable table;
    private DefaultTableModel model;

    private JTextField tytul;
    private JTextField autor;
    private JTextField rok;

    private Connection conn;

    public biblioteka() {
        setTitle("Księgozbiór");
        setSize(600, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        connectDB();
        GUI();
        wczytaj();
    }

    private void connectDB() {
        try {
            conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/biblioteka",
                    "root",
                    ""
            );
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Błąd połączenia z bazą: " + e.getMessage());
        }
    }

    private void GUI() {
        model = new DefaultTableModel(new String[]{"ID", "Tytuł", "Autor", "Rok"}, 0);
        table = new JTable(model);

        JScrollPane scroll = new JScrollPane(table);


        tytul = new JTextField(10);
        autor = new JTextField(10);
        rok = new JTextField(4);

        JButton dodaj = new JButton("Dodaj");
        JButton usun = new JButton("Usuń");
        JButton update = new JButton("Aktualizuj");

        dodaj.addActionListener(e -> dodajKsiazke());
        usun.addActionListener(e -> usunKsiazke());
        update.addActionListener(e -> update());

        JPanel form = new JPanel();
        form.add(new JLabel("Tytuł:"));
        form.add(tytul);
        form.add(new JLabel("Autor:"));
        form.add(autor);
        form.add(new JLabel("Rok:"));
        form.add(rok);

        JPanel buttons = new JPanel();
        buttons.add(dodaj);
        buttons.add(usun);
        buttons.add(update);

        add(scroll, BorderLayout.CENTER);
        add(form, BorderLayout.NORTH);
        add(buttons, BorderLayout.SOUTH);
    }

    private void wczytaj() {
        try {
            model.setRowCount(0);
            PreparedStatement pst = conn.prepareStatement("SELECT * FROM ksiazki");
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("tytul"),
                        rs.getString("autor"),
                        rs.getInt("rok_wydania")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Błąd ładowania: " + e.getMessage());
        }
    }

    private void dodajKsiazke() {
        try {
            String sql = "INSERT INTO ksiazki (tytul, autor, rok_wydania) VALUES (?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);

            pst.setString(1, tytul.getText());
            pst.setString(2, autor.getText());
            pst.setInt(3, Integer.parseInt(rok.getText()));

            pst.executeUpdate();
            wczytaj();
            clear();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Błąd dodawania: " + e.getMessage());
        }
    }

    private void usunKsiazke() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        int id = (int) model.getValueAt(row, 0);

        try {
            PreparedStatement pst = conn.prepareStatement("DELETE FROM ksiazki WHERE id = ?");
            pst.setInt(1, id);
            pst.executeUpdate();
            wczytaj();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Błąd usuwania: " + e.getMessage());
        }
    }

    private void update() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        int id = (int) model.getValueAt(row, 0);

        try {
            String sql = "UPDATE ksiazki SET tytul=?, autor=?, rok_wydania=? WHERE id=?";
            PreparedStatement pst = conn.prepareStatement(sql);

            pst.setString(1, tytul.getText());
            pst.setString(2, autor.getText());
            pst.setInt(3, Integer.parseInt(rok.getText()));
            pst.setInt(4, id);

            pst.executeUpdate();
            wczytaj();
            clear();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Błąd aktualizacji: " + e.getMessage());
        }
    }

    private void clear() {
        tytul.setText("");
        autor.setText("");
        rok.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new biblioteka().setVisible(true));
    }
}
