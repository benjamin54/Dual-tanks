//Le canon d'un tank : angle de tir, position de la bouche, dessin et point de visée
public class Cannon {

	public static final double MIN_ANGLE = 5;		//degrés
	public static final double MAX_ANGLE = 85;
	public static final double START_ANGLE = 45;
	public static final double SPEED_ANGLE = 0.5;	//degrés par image
	protected static final double BARREL_PX = 27;	//longueur du canon à l'écran (pixels)
	protected static final double AIM_DISTANCE = 1800;

	protected Tank owner;
	protected double theta = START_ANGLE;	//angle de tir dans le repère du jeu (degrés)

	public Cannon(Tank owner) {
		this.owner = owner;
	}

	public double getAngle() {
		return theta;
	}

	public void raise() {
		theta = Math.min(MAX_ANGLE, theta + SPEED_ANGLE);
	}

	public void lower() {
		theta = Math.max(MIN_ANGLE, theta - SPEED_ANGLE);
	}

	//+1 : le canon vise vers la droite (joueur 1), -1 : vers la gauche (joueur 2)
	protected double dir() {
		return owner.getId() == 0 ? 1 : -1;
	}

	protected double pivotX() {
		return owner.getX() + dir() * 50;
	}

	protected double pivotY() {
		return owner.getY() + 120;
	}

	//Angle du canon tel qu'on le voit à l'écran (le repère n'a pas la même échelle en x et en y)
	protected double screenAngle() {
		double t = Math.toRadians(theta);
		return Math.atan2(Math.sin(t) * Constants.PX_Y, Math.cos(t) * Constants.PX_X);
	}

	public double tipX() {
		return pivotX() + dir() * BARREL_PX * Math.cos(screenAngle()) / Constants.PX_X;
	}

	public double tipY() {
		return pivotY() + BARREL_PX * Math.sin(screenAngle()) / Constants.PX_Y;
	}

	//Vitesse initiale d'un obus tiré avec un écart d'angle (en degrés) par rapport à la visée
	public double vx(double speed, double offset) {
		return dir() * speed * Math.cos(Math.toRadians(theta + offset));
	}

	public double vy(double speed, double offset) {
		return speed * Math.sin(Math.toRadians(theta + offset));
	}

	//Dessin du canon et du point de visée
	public void draw() {
		double phi = screenAngle();
		double cx = pivotX() + dir() * 0.5 * BARREL_PX * Math.cos(phi) / Constants.PX_X;
		double cy = pivotY() + 0.5 * BARREL_PX * Math.sin(phi) / Constants.PX_Y;
		String image = owner.getId() == 0 ? "cannon.png" : "cannon2.png";
		StdDraw.picture(cx, cy, image, 300, 100, dir() * Math.toDegrees(phi));

		double t = Math.toRadians(theta);
		StdDraw.picture(pivotX() + dir() * AIM_DISTANCE * Math.cos(t), pivotY() + AIM_DISTANCE * Math.sin(t),
				"target_point.png", 150, 270);
	}
}
