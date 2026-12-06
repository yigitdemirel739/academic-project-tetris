package tetris.ui;

import java.awt.BorderLayout;
import javax.swing.JDialog;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import tetris.model.HighScore;
import tetris.model.HighScoreList;

/** The best results. Opening this does not change the game. */
public final class HighScoreDialog extends JDialog {
    public HighScoreDialog(java.awt.Frame owner, HighScoreList list) {
        super(owner, "High Scores", false);
        String[] columns = {"Rank", "Name", "Score", "Level", "Lines"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        int rank = 1;
        for (HighScore score : list.scores()) {
            model.addRow(new Object[] {rank++, score.name(), score.score(), score.level(), score.lines()});
        }
        JTable table = new JTable(model);
        table.setBackground(Retro.WELL);
        table.setForeground(Retro.MINT);
        table.setFont(Retro.font(14));
        table.setRowHeight(24);
        table.setGridColor(Retro.FRAME_DARK);
        table.setSelectionBackground(Retro.FRAME);
        table.setSelectionForeground(Retro.INK);
        JTableHeader header = table.getTableHeader();
        header.setBackground(Retro.FRAME_DARK);
        header.setForeground(Retro.AMBER);
        header.setFont(Retro.font(13));
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new EmptyBorder(8, 8, 8, 8));
        scroll.getViewport().setBackground(Retro.BG);
        getContentPane().setBackground(Retro.BG);
        add(scroll, BorderLayout.CENTER);
        setSize(460, 320);
        setLocationRelativeTo(owner);
    }
}
