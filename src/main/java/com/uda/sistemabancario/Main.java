package com.uda.sistemabancario;

import com.uda.sistemabancario.gui.BancoGUI;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new BancoGUI().setVisible(true));
    }
}
