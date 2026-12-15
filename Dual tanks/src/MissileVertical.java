public class MissileVertical extends Obus {

	protected static final double APEX = 8200;			//altitude de croisière
	protected static final double SPEED_UP = 120;		//vitesse de montée
	protected static final double SPEED_CRUISE = 220;	//vitesse de déplacement horizontal
	protected static final double SPEED_DIVE = 150;		//vitesse de plongée

	protected static final int ASCEND = 0;	//monte à la verticale
	protected static final int CRUISE = 1;	//se place au-dessus de l'ennemi
	protected static final int DIVE = 2;	//plonge à la verticale

	protected int phase = ASCEND;

	MissileVertical(double xObus, double yObus, double rObus, double vxObus, double vyObus, int pPlayer, boolean pLife) {
		super(xObus, yObus, rObus, vxObus, vyObus, pPlayer, pLife);
		this.damage = 3;
		this.craterRadius = 450;
		this.hitHalfWidth = 450;
		this.hitHalfHeight = 450;
	}

	//Ennemi vivant le plus proche (null si aucun)
	protected Tank target() {
		Tank best = null;
		for (Tank t : Main.getListTank()) {
			if (t.getId() != player && t.getLife() > 0) {
				if (best == null || Math.abs(t.getX() - xObus) < Math.abs(best.getX() - xObus)) {
					best = t;
				}
			}
		}
		return best;
	}

	public void move() {
		if (phase == ASCEND) {
			yObus += SPEED_UP;
			if (yObus >= APEX) {
				yObus = APEX;
				phase = CRUISE;
			}
		} else if (phase == CRUISE) {
			Tank t = target();
			if (t == null) {
				phase = DIVE;
			} else {
				double dx = t.getX() - xObus;
				if (Math.abs(dx) <= SPEED_CRUISE) {
					xObus = t.getX();	//aligné : on verrouille la cible et on plonge
					phase = DIVE;
				} else {
					xObus += Math.signum(dx) * SPEED_CRUISE;
				}
			}
		} else {
			yObus -= SPEED_DIVE;
		}
	}

	public void draw() {
		StdDraw.setPenColor(Constants.ACTIONS_COLOR[this.player]);
		if (phase == CRUISE) {	//le missile est à l'horizontale
			StdDraw.filledRectangle(xObus, yObus, 220, 60);
		} else {
			StdDraw.filledRectangle(xObus, yObus, 50, 220);
		}
		if (phase == DIVE) {	//avertissement : trait au sol à l'endroit de l'impact
			StdDraw.setPenColor(StdDraw.ORANGE);
			double ground = Ground.heightAt(xObus);
			StdDraw.line(xObus, ground, xObus, Math.max(ground, yObus));
		}
	}
}
