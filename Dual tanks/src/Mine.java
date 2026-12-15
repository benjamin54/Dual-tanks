public class Mine extends Obus {

	Mine(double xObus, double yObus, double rObus, double vxObus, double vyObus, int pPlayer, boolean pLife) {
		super(xObus, yObus, rObus, vxObus, vyObus, pPlayer, pLife);
		this.hitHalfWidth = 300;	//se déclenche quand l'ennemi passe dessus
		this.hitHalfHeight = 450;
		this.craterRadius = 250;
	}

	//La mine reste posée sur le sol (elle suit le terrain s'il est creusé)
	public void move() {
		yObus = Ground.heightAt(xObus) + 60;
	}

	public void draw() { // afficher les mines
		StdDraw.setPenColor(Constants.ACTIONS_COLOR[this.player]);
		StdDraw.filledSquare(xObus, yObus, 80);
	}

}
