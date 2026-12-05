package src.view;

import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import src.models.User;

public final class MenuWindow {

    private MenuWindow() {
    }

    public static void open(User user) {
        JFrame window = new JFrame("Menú principal");

        JButton usersButton = menuButton("Usuarios", true);
        usersButton.addActionListener(e -> {
            window.dispose();
            MainWindow.open(user);
        });

        JButton productsButton = menuButton("Productos", false);
        productsButton.addActionListener(e -> ProductsWindow.open(window));

        JPanel modules = new JPanel(new GridLayout(1, 2, 12, 0));
        modules.add(usersButton);
        modules.add(productsButton);

        JButton logoutButton = new JButton("Cerrar sesión");
        logoutButton.addActionListener(e -> {
            window.dispose();
            LoginWindow.open();
        });

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttons.add(logoutButton);

        window.setContentPane(UiStyle.content(
                UiStyle.header("Menú principal", "Sesión iniciada como " + user.getUserName()),
                modules, buttons));
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        UiStyle.show(window);
    }

    private static JButton menuButton(String text, boolean users) {
        JButton button = new JButton(text, createIcon(users));
        button.setVerticalTextPosition(SwingConstants.BOTTOM);
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setIconTextGap(8);
        button.setPreferredSize(new Dimension(160, 105));
        return button;
    }

    private static ImageIcon createIcon(boolean users) {
        BufferedImage image = new BufferedImage(40, 40, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();

        try {
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(UiStyle.ACCENT);
            graphics.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            if (users) {
                graphics.drawOval(14, 5, 12, 12);
                graphics.drawRoundRect(8, 22, 24, 13, 10, 10);
            } else {
                graphics.drawRoundRect(6, 8, 28, 26, 4, 4);
                graphics.drawLine(6, 16, 34, 16);
                graphics.drawLine(20, 8, 20, 16);
            }
        } finally {
            graphics.dispose();
        }

        return new ImageIcon(image);
    }
}