class ObusConstants {
	public static final double SPEED_Obus = 290;		//vitesse initiale (unités / image)
	public static final int DAMAGE_Obus = 2;			//vies retirées par un obus
	public static final double CRATER_Obus = 300;		//rayon du cratère
	public static final int BARRAGE_COUNT = 3;			//nombre d'obus d'un barrage
	public static final double BARRAGE_SPREAD = 8;		//écart entre deux obus du barrage (degrés)
	public static final int DAMAGE_Barrage = 1;
	public static final double CRATER_Barrage = 200;
}

public class Obus {

	//CLASS PROPERTIES
	protected double xObus;
	protected double yObus;
	protected double vxObus;	//vitesse en x (unités / image)
	protected double vyObus;	//vitesse en y (unités / image)
	protected double rObus;
	protected int player;		//identifiant du joueur qui a tiré
	protected boolean life;
	protected int damage = ObusConstants.DAMAGE_Obus;
	protected double craterRadius = ObusConstants.CRATER_Obus;
	protected double hitHalfWidth = 450;	//zone de contact avec un tank
	protected double hitHalfHeight = 400;

	//CLASS INITIALIZER
	Obus(double xObus, double yObus, double rObus, double vxObus, double vyObus,int pPlayer,boolean pLife) {
		this.xObus = xObus;
		this.yObus = yObus;
		this.rObus=rObus;
		this.vxObus = vxObus;
		this.vyObus = vyObus;
		this.player=pPlayer;
		this.life=pLife;
	}

	//GETTERS
	public double getYObus(){ // retourne la position en y du Obus
		return yObus;
	}

	public double getXObus(){ // retourne la position en x du Obus
		return xObus;
	}
	public double getVYObus(){ // retourne la vitesse en y du Obus
		return vyObus;
	}

	public double getVXObus(){ // retourne la vitesse en x du Obus
		return vxObus;
	}

	public int getPlayerObus(){ // retourne l'ID du joueur qui tire un Obus
		return player;
	}

	//SETTERS
	public void setXObus(double setXObus){ // positionne l'obus en x
		xObus=setXObus;
	}
	public void setYObus(double setYObus){ // positionne l'obus en y
		yObus=setYObus;
	}

	//Trajectoire balistique : vitesse constante en x, la gravité agit sur y
	public void move() {
		xObus += vxObus;
		yObus += vyObus;
		vyObus -= Constants.GRAVITY;
	}

	//Dessin : l'obus est orienté selon sa trajectoire
	public void draw() {
		double vxPx = vxObus * Constants.PX_X;
		double vyPx = vyObus * Constants.PX_Y;
		double angle = Math.toDegrees(Math.atan2(vyPx, vxPx));
		String image = "obus_shr.png";
		if (vxObus < 0) {	//l'image du joueur 2 regarde vers la gauche
			image = "obus_shr2.png";
			angle -= 180;
		}
		StdDraw.picture(xObus, yObus, image, 300, 180, angle);
	}
}
