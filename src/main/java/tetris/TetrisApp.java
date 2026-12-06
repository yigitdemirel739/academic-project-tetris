package tetris;

import javax.swing.SwingUtilities;

import tetris.ui.TetrisFrame;

public final class TetrisApp {
    private TetrisApp() {
    }

    public static void main(String[] args) {
        System.setProperty("apple.laf.useScreenMenuBar", "false");
        SwingUtilities.invokeLater(() -> new TetrisFrame().setVisible(true));
    }
}

/*Programın giriş noktası, yani main. Sadece Swing penceresini 
(TetrisFrame) açar. Küçük ama olmadan program başlamaz. */

/*cd ~/Desktop/PROGPROJ
mvn exec:java */
