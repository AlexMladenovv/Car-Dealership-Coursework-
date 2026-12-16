import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.KeyEvent;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.Vector;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;

public class SampleCoursework {
    JScrollPane scrollPane;
    JTable table;
    String connectionUrl =
            "jdbc:sqlserver://localhost:1433;"
                    + "DatabaseName=database2;encrypt=true;"
                    + "trustServerCertificate=true;user=sa;password=infdb@dm1n";

    public JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu menu = new JMenu("File");
        menu.setMnemonic(KeyEvent.VK_F);
        // About menu (added to the bar at the end, so it appears last)
        // I added the about menu way after the other things so its drop
        JMenu aboutMenu = new JMenu("About");
        aboutMenu.setMnemonic(KeyEvent.VK_A);
        JMenuItem aboutItem = new JMenuItem("About this program");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(scrollPane,
                "Car Dealership\nCoursework project\nAlexander Mladenov\n"
                        + "Faculty Number: 24180122\n"
                        + "Specialty:\nBusiness Informatics and Communications", "About",
                JOptionPane.INFORMATION_MESSAGE));
        aboutMenu.add(aboutItem);

        JMenuItem menuItem = new JMenuItem("Exit", KeyEvent.VK_X);
        menuItem.addActionListener(e -> System.exit(0));
        menu.add(menuItem);
        menuBar.add(menu);

        menu = new JMenu("Data");
        menu.setMnemonic(KeyEvent.VK_D);
        menuItem = new JMenuItem("Create new", KeyEvent.VK_N);
        menuItem.addActionListener(e -> createNew());
        menu.add(menuItem);
        menuItem = new JMenuItem("Edit row", KeyEvent.VK_E);
        menuItem.addActionListener(e -> editRow());
        menu.add(menuItem);
        menuItem = new JMenuItem("Delete row", KeyEvent.VK_D);
        menuItem.addActionListener(e -> deleteRow());
        menu.add(menuItem);
        menu.addSeparator();
        menuItem = new JMenuItem("Refresh table", KeyEvent.VK_R);
        menuItem.addActionListener(e -> refreshTable());
        menu.add(menuItem);
        menuBar.add(menu);
// Here i added the ability to see and select the about menu
        // since the first time i added the about as a seperate thing i
        //forgot to add it so the about option didnt show anywhere

        menuBar.add(aboutMenu);
        menu.add(menuItem);
        menuBar.add(menu);

        menuBar.add(aboutMenu);

        return menuBar;
    }



    public Container createContentPane() {
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setOpaque(true);

        table = new JTable(selectData());
        table.setPreferredScrollableViewportSize(new Dimension(900, 200));
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        scrollPane = new JScrollPane(table);

        contentPane.add(scrollPane, BorderLayout.CENTER);
        return contentPane;
    }

    //All the cars for the preview/demo were added directly through sql
    //i had an idea to put in shortcuts but i scrapped it, couldn't figure it out
    //

    private TableModel selectData() {
        String[] names = {"ID", "Model", "Producer", "Engine (L)", "Car type",
                "Use", "Fuel", "Price", "Qty"};
        Vector<String> columnNames = new Vector<>();
        for (String name : names) {
            columnNames.add(name);
        }
        Vector<Vector<Object>> data = new Vector<>();

        try (Connection conn = DriverManager.getConnection(connectionUrl);
             Statement stmt = conn.createStatement()) {

            ResultSet rset = stmt.executeQuery("select * from cars order by id");
            while (rset.next()) {
                Vector<Object> row = new Vector<>();
                row.add(rset.getInt("id"));
                row.add(rset.getString("model"));
                row.add(rset.getString("producer"));
                row.add(rset.getBigDecimal("engine_liters")); // empty for electric cars
                row.add(rset.getString("car_type"));
                row.add(rset.getString("usage_type"));
                row.add(rset.getString("fuel_type"));
                row.add(rset.getBigDecimal("price"));
                row.add(rset.getInt("qty"));
                data.add(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }

        return new DefaultTableModel(data, columnNames) {
            // Makes numbers sort as numbers (2 before 10)
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 0 || column == 8) return Integer.class;
                if (column == 3 || column == 7) return BigDecimal.class;
                return String.class;
            }

            // Cells are read-only, so the table always matches the database
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void refreshTable() {
        table.setModel(selectData());
    }

    private void createNew() {
        showCarForm(-1);
    }

    private void editRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(scrollPane, "Select a row first.");
            return;
        }
        showCarForm(table.convertRowIndexToModel(viewRow));
    }

    //this here is the edit row window thing and a pop-up message if the user
    //hasn't selected a row it will tell them to select a row then they can edit
    //also available through sql obviously
    private void showCarForm(int editRow) {
        boolean editing = editRow >= 0;
        JFrame frame = new JFrame(editing ? "Edit car" : "Add car");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JTextField tfId = new JTextField(10);
        JTextField tfModel = new JTextField(20);
        JTextField tfProducer = new JTextField(20);
        JTextField tfLiters = new JTextField(10);
        JComboBox<String> cbType = new JComboBox<>(new String[]{
                "Sedan", "Hatchback", "Offroad", "Sport", "Wagon", "Coupe", "Van", "Pickup"});
        cbType.setEditable(true); // you can also type your own
        JComboBox<String> cbUse = new JComboBox<>(new String[]{
                "Personal", "Family", "Work", "Taxi", "Delivery"});
        cbUse.setEditable(true);
        JComboBox<String> cbFuel = new JComboBox<>(new String[]{
                "Petrol", "Diesel", "Hybrid", "LPG", "Electric"});
        JTextField tfPrice = new JTextField(10);
        JTextField tfQty = new JTextField(10);
        JButton bSave = new JButton(editing ? "Save" : "Insert");

        if (editing) {
            TableModel model = table.getModel();
            tfId.setText(String.valueOf(model.getValueAt(editRow, 0)));
            tfId.setEditable(false); // the ID identifies the car, so it stays the same
            tfModel.setText((String) model.getValueAt(editRow, 1));
            tfProducer.setText((String) model.getValueAt(editRow, 2));
            Object oldLiters = model.getValueAt(editRow, 3);
            tfLiters.setText(oldLiters == null ? "" : oldLiters.toString());
            cbType.setSelectedItem(model.getValueAt(editRow, 4));
            cbUse.setSelectedItem(model.getValueAt(editRow, 5));
            cbFuel.setSelectedItem(model.getValueAt(editRow, 6));
            tfPrice.setText(String.valueOf(model.getValueAt(editRow, 7)));
            tfQty.setText(String.valueOf(model.getValueAt(editRow, 8)));
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 5));
        form.add(new JLabel("ID"));
        form.add(tfId);
        form.add(new JLabel("Model"));
        form.add(tfModel);
        form.add(new JLabel("Producer"));
        form.add(tfProducer);
        form.add(new JLabel("Engine (liters)"));
        form.add(tfLiters);
        form.add(new JLabel("Car type"));
        form.add(cbType);
        form.add(new JLabel("Use"));
        form.add(cbUse);
        form.add(new JLabel("Fuel"));
        form.add(cbFuel);
        form.add(new JLabel("Price"));
        form.add(tfPrice);
        form.add(new JLabel("Quantity"));
        form.add(tfQty);
        form.add(new JLabel());
        form.add(bSave);

        bSave.addActionListener(e -> {
            try {
                int id = Integer.parseInt(tfId.getText().trim());
                String model = tfModel.getText().trim();
                String producer = tfProducer.getText().trim();
                String type = String.valueOf(cbType.getSelectedItem()).trim();
                String use = String.valueOf(cbUse.getSelectedItem()).trim();
                String fuel = (String) cbFuel.getSelectedItem();
                BigDecimal price = new BigDecimal(tfPrice.getText().trim().replace(',', '.'));
                int qty = Integer.parseInt(tfQty.getText().trim());

                String litersText = tfLiters.getText().trim().replace(',', '.');
                BigDecimal liters = litersText.isEmpty() ? null : new BigDecimal(litersText);

                if (model.isEmpty() || producer.isEmpty() || type.isEmpty() || use.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Fill in model, producer, car type and use.");
                    return;
                }
                if (fuel.equals("Electric") && liters != null) {
                    JOptionPane.showMessageDialog(frame, "Leave engine liters empty for electric cars.");
                    return;
                }
                if (!fuel.equals("Electric") && (liters == null || liters.signum() <= 0)) {
                    JOptionPane.showMessageDialog(frame, "Enter the engine size in liters.");
                    return;
                }
                if (price.signum() < 0 || qty < 0) {
                    JOptionPane.showMessageDialog(frame, "Price and quantity can't be negative.");
                    return;
                }

                if (saveData(editing, id, model, producer, liters, type, use, fuel, price, qty)) {
                    frame.dispose();
                    refreshTable();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame,
                        "ID, engine liters, price and quantity must be numbers.");
            }
        });

        frame.add(form);
        frame.pack();
        frame.setLocationRelativeTo(scrollPane);
        frame.setVisible(true);
    }

    //this here deletes a row
    //also now that i think about it i could've added colour, although
    //i would have struggled to implement it
    //delete row also has a pop-up that comes if the user has NOT selected a row
    //as a side note maybe i should've implemented an "UNDO" or some
    //kind of a button to reverse things like this, maybe if a user deletes by mistake

    private void deleteRow() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(scrollPane, "Select a row first.");
            return;

        }

        int row = table.convertRowIndexToModel(viewRow); // correct even after sorting
        int id = (Integer) table.getModel().getValueAt(row, 0);

        int answer = JOptionPane.showConfirmDialog(scrollPane,
                "Delete the car with ID " + id + "?", "Confirm delete",
                JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try (Connection conn = DriverManager.getConnection(connectionUrl);
             PreparedStatement pstmt = conn.prepareStatement("delete from cars where id=?")) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            refreshTable();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
    }

    //here the user can insert a new car or they can edit it (update)
    private boolean saveData(boolean editing, int id, String model, String producer,
                             BigDecimal liters, String type, String use, String fuel,
                             BigDecimal price, int qty) {
        String sql = editing
                ? "update cars set model=?, producer=?, engine_liters=?, car_type=?, "
                + "usage_type=?, fuel_type=?, price=?, qty=? where id=?"
                : "insert into cars (model, producer, engine_liters, car_type, "
                + "usage_type, fuel_type, price, qty, id) values (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(connectionUrl);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, model);
            pstmt.setString(2, producer);
            if (liters == null) {
                pstmt.setNull(3, Types.DECIMAL);
            } else {
                pstmt.setBigDecimal(3, liters);
            }
            pstmt.setString(4, type);
            pstmt.setString(5, use);
            pstmt.setString(6, fuel);
            pstmt.setBigDecimal(7, price);
            pstmt.setInt(8, qty);
            pstmt.setInt(9, id);

            pstmt.executeUpdate();
            return true;

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(scrollPane, ex.toString());
        }
        return false;
    }

    private static void createAndShowGUI() {
        JFrame frame = new JFrame("Car Dealership");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        SampleCoursework demo = new SampleCoursework();
        frame.setJMenuBar(demo.createMenuBar());
        frame.setContentPane(demo.createContentPane());

        frame.pack();
        frame.setVisible(true);
    }

    //just now i found out that i can add '-1' for id which i would fix, but probably later on

    public static void main(String[] args) {
        javax.swing.SwingUtilities.invokeLater(SampleCoursework::createAndShowGUI);
    }
}