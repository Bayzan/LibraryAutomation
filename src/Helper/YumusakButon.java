package Helper;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JButton;

public class YumusakButon extends JButton {
	private int kavisYaricapi = 35;

	public YumusakButon(String metin) {
		super(metin);
		setContentAreaFilled(false);
		setBorderPainted(false);
		setFocusPainted(false);
	}

	@Override
	public void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		if (getModel().isPressed()) {
			g2.setColor(getBackground().darker());
		} else if (getModel().isRollover()) {
			g2.setColor(getBackground().brighter());
		} else {
			g2.setColor(getBackground());
		}
		g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, kavisYaricapi, kavisYaricapi));
		g2.dispose();

		super.paintComponent(g);
	}

	@Override
	public void paintBorder(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(getBackground().darker());
		g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, kavisYaricapi, kavisYaricapi));
		g2.dispose();
	}

}
