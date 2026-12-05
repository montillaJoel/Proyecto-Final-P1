package src.view;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import src.models.Product;
import src.service.ProductService;

public final class ProductsWindow {

    private static final String TITLE = "Productos de almacén";
    private static final String[] COLUMNS = {
        "Nombre", "Marca", "Categoría", "Precio", "Cantidad disponible"
    };

    private final JDialog window;
    private final ProductService service = ProductService.getInstance();

    private final DefaultTableModel model = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int column) {
            return switch (column) {
                case 3 -> BigDecimal.class;
                case 4 -> Integer.class;
                default -> String.class;
            };
        }
    };

    private final JTable table = new JTable(model);
    private List<Product> products = List.of();

    private ProductsWindow(Window owner) {
        window = new JDialog(owner, TITLE, JDialog.ModalityType.APPLICATION_MODAL);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UiStyle.setLookAndFeel();
            open(null);
        });
    }

    public static void open(Window owner) {
        new ProductsWindow(owner).show();
    }

    private void show() {
        table.setRowHeight(24);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event) && event.getClickCount() == 2) {
                    openSelectedRow(table.rowAtPoint(event.getPoint()));
                }
            }
        });

        table.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke("ENTER"), "openProduct");
        table.getActionMap().put("openProduct", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                openSelectedRow(table.getSelectedRow());
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(740, 370));

        JButton newButton = new JButton("Nuevo");
        UiStyle.stylePrimary(newButton);
        newButton.addActionListener(e -> showForm(null));

        JButton editButton = new JButton("Actualizar");
        editButton.setEnabled(false);
        editButton.addActionListener(e -> openSelectedRow(table.getSelectedRow()));

        JButton deleteButton = new JButton("Eliminar");
        deleteButton.setEnabled(false);
        deleteButton.addActionListener(e -> {
            Product selected = productAt(table.getSelectedRow());
            if (selected != null && ProductFormDialog.confirmDeletion(window, selected)) {
                reloadProducts();
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = table.getSelectedRow() >= 0;
            editButton.setEnabled(hasSelection);
            deleteButton.setEnabled(hasSelection);
        });

        JButton backButton = new JButton("Volver");
        backButton.addActionListener(e -> window.dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.add(newButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(backButton);

        window.setContentPane(UiStyle.content(
                UiStyle.header(TITLE, "Selecciona una fila para actualizar o eliminar un producto."),
                scroll, buttons));
        window.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        window.pack();
        window.setLocationRelativeTo(window.getOwner());
        reloadProducts();
        window.setVisible(true);
    }

    private void openSelectedRow(int viewRow) {
        Product selected = productAt(viewRow);
        if (selected != null) {
            showForm(selected);
        }
    }

    private Product productAt(int viewRow) {
        return viewRow < 0 ? null : products.get(table.convertRowIndexToModel(viewRow));
    }

    private void showForm(Product product) {
        if (ProductFormDialog.open(window, product)) {
            reloadProducts();
        }
    }

    private void reloadProducts() {
        try {
            products = service.listAllProducts();
            table.clearSelection();
            model.setRowCount(0);
            for (Product product : products) {
                model.addRow(new Object[] {
                    product.getName(), product.getBrand(), product.getCategory(),
                    product.getPrice(), product.getStock()
                });
            }
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(window, ex.getMessage(), TITLE, JOptionPane.ERROR_MESSAGE);
        }
    }
}