package src.view;

import java.awt.FlowLayout;
import java.awt.Window;
import java.math.BigDecimal;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import src.models.Product;
import src.service.ProductService;

public final class ProductFormDialog {

    private ProductFormDialog() {
    }

 
    public static boolean open(Window owner, Product product) {
        boolean editing = product != null;
        String title = editing ? "Editar producto" : "Nuevo producto";
        JDialog dialog = new JDialog(owner, title, JDialog.ModalityType.APPLICATION_MODAL);

        JTextField nameField = new JTextField(editing ? product.getName() : "", 22);
        JTextField brandField = new JTextField(editing ? product.getBrand() : "", 22);
        JTextField categoryField = new JTextField(editing ? product.getCategory() : "", 22);
        JTextField priceField = new JTextField(editing ? product.getPrice().toPlainString() : "", 22);
        JTextField stockField = new JTextField(editing ? Integer.toString(product.getStock()) : "", 22);

        JPanel form = UiStyle.form();
        UiStyle.addRow(form, 0, "Nombre", nameField);
        UiStyle.addRow(form, 1, "Marca", brandField);
        UiStyle.addRow(form, 2, "Categoría", categoryField);
        UiStyle.addRow(form, 3, "Precio", priceField);
        UiStyle.addRow(form, 4, "Cantidad disponible", stockField);

        ProductService service = ProductService.getInstance();
        boolean[] changed = {false};

        JButton saveButton = new JButton("Guardar");
        UiStyle.stylePrimary(saveButton);
        saveButton.addActionListener(e -> {
            try {
                Product data = new Product(
                        editing ? product.getId() : 0,
                        nameField.getText().strip(),
                        brandField.getText().strip(),
                        categoryField.getText().strip(),
                        readPrice(priceField),
                        readInteger(stockField, "Cantidad disponible")
                );

                if (editing) {
                    service.updateProduct(data);
                } else {
                    service.registerProduct(data);
                }

                changed[0] = true;
                dialog.dispose();
            } catch (IllegalArgumentException | IllegalStateException ex) {
                showError(dialog, ex);
            }
        });

        JButton cancelButton = new JButton("Cancelar");
        cancelButton.addActionListener(e -> dialog.dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(cancelButton);

        if (editing) {
            JButton deleteButton = new JButton("Eliminar");
            deleteButton.addActionListener(e -> {
                if (confirmDeletion(dialog, product)) {
                    changed[0] = true;
                    dialog.dispose();
                }
            });
            buttons.add(deleteButton);
        }

        buttons.add(saveButton);

        dialog.setContentPane(UiStyle.content(UiStyle.header(title, ""), form, buttons));
        dialog.getRootPane().setDefaultButton(saveButton);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.pack();
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
        return changed[0];
    }

    static boolean confirmDeletion(Window owner, Product product) {
        int answer = JOptionPane.showConfirmDialog(
                owner, "¿Eliminar el producto «" + product.getName() + "»?",
                "Eliminar producto", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE
        );
        if (answer != JOptionPane.YES_OPTION) {
            return false;
        }

        try {
            ProductService.getInstance().deleteProduct(product.getId());
            return true;
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showError(owner, ex);
            return false;
        }
    }

    private static BigDecimal readPrice(JTextField field) {
        String text = field.getText().strip();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("El campo Precio es obligatorio.");
        }

        if (!text.matches("[0-9]+([.,][0-9]{1,2})?")) {
            throw new IllegalArgumentException("Escribe un precio con hasta dos decimales, por ejemplo 125.50.");
        }

        return new BigDecimal(text.replace(',', '.'));
    }

    private static int readInteger(JTextField field, String label) {
        String text = field.getText().strip();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("El campo " + label + " es obligatorio.");
        }

        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El campo " + label + " debe ser un número entero.", ex);
        }
    }

    private static void showError(Window owner, RuntimeException error) {
        JOptionPane.showMessageDialog(
                owner, error.getMessage(), "Productos", JOptionPane.ERROR_MESSAGE
        );
    }
}