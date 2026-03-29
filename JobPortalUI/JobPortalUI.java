import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.net.*;
import java.io.*;

public class JobPortalUI {

    public static void main(String[] args) {

        JFrame frame = new JFrame("🔥 Job Portal");
        frame.setSize(500, 400);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));

        JTextField title = new JTextField();
        JTextField company = new JTextField();
        JTextField location = new JTextField();

        JButton addBtn = new JButton("Add Job");
        JButton viewBtn = new JButton("Refresh");

        panel.add(new JLabel("Title"));
        panel.add(title);
        panel.add(new JLabel("Company"));
        panel.add(company);
        panel.add(new JLabel("Location"));
        panel.add(location);
        panel.add(addBtn);
        panel.add(viewBtn);

        // TABLE UI 🔥
        String[] columns = {"Jobs"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);

        frame.add(panel, BorderLayout.NORTH);
        frame.add(new JScrollPane(table), BorderLayout.CENTER);

        // ADD JOB
        addBtn.addActionListener(e -> {
            try {
                String urlStr = "http://localhost:8080/addJob?title=" +
                        URLEncoder.encode(title.getText(), "UTF-8") +
                        "&company=" + URLEncoder.encode(company.getText(), "UTF-8") +
                        "&location=" + URLEncoder.encode(location.getText(), "UTF-8");

                URL url = new URL(urlStr);
                url.openStream().close();

                viewBtn.doClick(); // auto refresh

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            }
        });

        // VIEW JOBS
        viewBtn.addActionListener(e -> {
            try {
                model.setRowCount(0);

                URL url = new URL("http://localhost:8080/jobs");
                BufferedReader br = new BufferedReader(new InputStreamReader(url.openStream()));

                String data = br.readLine();

                if (data != null && data.length() > 2) {
                    data = data.substring(1, data.length() - 1); // remove []
                    String[] jobs = data.split(",");

                    for (String job : jobs) {
                        model.addRow(new Object[]{job});
                    }
                }

                br.close();

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Error: " + ex.getMessage());
            }
        });

        frame.setVisible(true);
    }
}