import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class StartBannerOverlay extends JPanel {
    private float alpha = 1.0f;
    private final String titleText;
    private final Timer fadeTimer;
    private final Runnable onStartComplete;

    public StartBannerOverlay(String titleText, Runnable onStartComplete) {
        this.titleText = titleText;
        this.onStartComplete = onStartComplete;

        setOpaque(false);

        // くりっく したら すぐ けす
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                finishOverlay();
            }
        });

        // 800みりびょう まった あと ゆっくり きえる たいまー
        fadeTimer = new Timer(40, new ActionListener() {
            private int tick = 0;

            @Override
            public void actionPerformed(ActionEvent e) {
                tick++;
                if (tick > 20) {
                    alpha -= 0.06f;
                    if (alpha <= 0.0f) {
                        alpha = 0.0f;
                        finishOverlay();
                    } else {
                        repaint();
                    }
                }
            }
        });
    }

    public void startBanner() {
        alpha = 1.0f;
        setVisible(true);
        repaint();
        fadeTimer.restart();
    }

    private void finishOverlay() {
        fadeTimer.stop();
        setVisible(false);
        Container parent = getParent();
        if (parent != null) {
            parent.remove(this);
            parent.revalidate();
            parent.repaint();
        }
        if (onStartComplete != null) {
            onStartComplete.run();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        float safeAlpha = Math.max(0.0f, Math.min(1.0f, alpha));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, safeAlpha));

        // うすい くろい はいけい
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(0, 0, getWidth(), getHeight());

        // 「すたーと」 もじ の ふぉんと
        Font font = new Font("SansSerif", Font.BOLD, 64);
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();

        int x = (getWidth() - fm.stringWidth(titleText)) / 2;
        int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();

        // もじ の かげ
        g2.setColor(new Color(0, 0, 0, 200));
        g2.drawString(titleText, x + 4, y + 4);

        // もじ の いろ
        g2.setColor(new Color(255, 215, 0));
        g2.drawString(titleText, x, y);

        // した の せつめい もじ
        Font subFont = new Font("SansSerif", Font.PLAIN, 16);
        g2.setFont(subFont);
        String hint = "Click to skip";
        FontMetrics subFm = g2.getFontMetrics();
        int hintX = (getWidth() - subFm.stringWidth(hint)) / 2;
        int hintY = y + 40;
        g2.setColor(Color.WHITE);
        g2.drawString(hint, hintX, hintY);

        g2.dispose();
    }
}