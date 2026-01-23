package org.example;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class App extends JFrame {
    private MazePanel panel;

    public App() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        panel = new MazePanel(16, 10);
        JButton button = new JButton("Generuj labirynt");
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                panel.generateMaze();
            }
        });
        setLayout(new BorderLayout());
        JPanel menuPanel = new JPanel(new GridLayout(1, 1));
        menuPanel.add(button);
        add(menuPanel, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
        setTitle("Labirynt");
    }

    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                new App().setVisible(true);
            }
        });
    }
}
