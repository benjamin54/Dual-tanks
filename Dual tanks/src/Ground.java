import java.awt.Color;

class GroundConstants {
	//SIZE RECT : le terrain est découpé en colonnes
	protected static final double X_RECT = 60;			//écart entre deux colonnes

	//HAUTEURS
	protected static final double MIN_HEIGHT = 500;
	protected static final double MAX_HEIGHT = 2800;
	protected static final double MIN_FLOOR = 150;		//le sol ne peut pas être creusé plus bas
	protected static final double PAD_HEIGHT = 1300;	//hauteur des plateformes de départ des tanks
	//Éboulement : écart max. de hauteur entre deux colonnes voisines (doit rester < MAX_STEP * X_RECT / SPEED = 240
	//pour qu'un tank puisse toujours remonter d'un cratère profond)
	protected static final double REPOSE = 180;

	//COLORS
	protected static final Color DARK_GREEN_COLOR = new Color(0,100,0);
	protected static final Color EARTH_COLOR = new Color(110,75,40);
}

public class Ground {
	//GROUND PROPERTIES
	public static int numberOfRect;		//nombre de colonnes
	protected static double[] heights;	//hauteur du sol de chaque colonne (colonne i en x = i * X_RECT)

	public static void setNumberOfRect(int number) {
		numberOfRect = number;
	}

	//Génère un terrain aléatoire (collines) avec une plateforme plane sous chaque tank au départ
	public static void generateTerrain(){
		setNumberOfRect((int) (Constants.X_MAX / GroundConstants.X_RECT) + 2);
		heights = new double[numberOfRect];

		double p1 = Math.random() * 2 * Math.PI;
		double p2 = Math.random() * 2 * Math.PI;
		double p3 = Math.random() * 2 * Math.PI;
		double a1 = 520 + Math.random() * 200;
		double a2 = 250 + Math.random() * 150;
		double a3 = 60 + Math.random() * 50;

		for (int i = 0; i < numberOfRect; i++) {
			double x = i * GroundConstants.X_RECT;
			double h = 1450 + a1 * Math.sin(x / 1900 + p1) + a2 * Math.sin(x / 900 + p2) + a3 * Math.sin(x / 430 + p3);
			h = Math.max(GroundConstants.MIN_HEIGHT, Math.min(GroundConstants.MAX_HEIGHT, h));

			//plateformes de départ : même hauteur pour les deux joueurs (équité)
			for (int k = 0; k < 2; k++) {
				double spawn = TankConstants.X_Tank + k * TankConstants.DISTANCE_Tank;
				double t = (Math.abs(x - spawn) - 600) / 1000;	//0 sous le tank, 1 à 1600 de distance
				t = Math.max(0, Math.min(1, t));
				t = t * t * (3 - 2 * t);						//lissage
				h = GroundConstants.PAD_HEIGHT * (1 - t) + h * t;
			}
			heights[i] = h;
		}
	}

	//Hauteur du sol en x (interpolation entre deux colonnes)
	public static double heightAt(double x) {
		double f = x / GroundConstants.X_RECT;
		int i = (int) Math.floor(f);
		if (i < 0) return heights[0];
		if (i >= numberOfRect - 1) return heights[numberOfRect - 1];
		double t = f - i;
		return heights[i] * (1 - t) + heights[i + 1] * t;
	}

	//Hauteur maximale du sol entre x0 et x1
	public static double maxHeight(double x0, double x1) {
		double max = Math.max(heightAt(x0), heightAt(x1));
		int from = Math.max(0, (int) Math.ceil(x0 / GroundConstants.X_RECT));
		int to = Math.min(numberOfRect - 1, (int) Math.floor(x1 / GroundConstants.X_RECT));
		for (int i = from; i <= to; i++) {
			max = Math.max(max, heights[i]);
		}
		return max;
	}

	//Creuse un cratère circulaire centré en (cx, cy)
	public static void dig(double cx, double cy, double r) {
		for (int i = 0; i < numberOfRect; i++) {
			double dx = i * GroundConstants.X_RECT - cx;
			if (Math.abs(dx) <= r) {
				double lowest = cy - Math.sqrt(r * r - dx * dx);
				if (heights[i] > lowest) {
					heights[i] = Math.max(lowest, GroundConstants.MIN_FLOOR);
				}
			}
		}
		relax();
	}

	//Éboulement : les parois trop raides glissent vers le fond (matière conservée), un tank ne reste jamais piégé
	protected static void relax() {
		for (int pass = 0; pass < 1000; pass++) {
			boolean moved = false;
			for (int i = 0; i < numberOfRect - 1; i++) {
				double d = heights[i] - heights[i + 1];
				if (Math.abs(d) > GroundConstants.REPOSE) {
					double t = (Math.abs(d) - GroundConstants.REPOSE) / 2;
					heights[i] -= Math.signum(d) * t;
					heights[i + 1] += Math.signum(d) * t;
					moved = true;
				}
			}
			if (!moved) break;
		}
	}

	//Dessin du terrain : terre + bande d'herbe
	public static void show(){
		int n = numberOfRect;
		double[] xs = new double[n + 2];
		double[] ys = new double[n + 2];
		xs[0] = 0;
		ys[0] = 0;
		for (int i = 0; i < n; i++) {
			xs[i + 1] = i * GroundConstants.X_RECT;
			ys[i + 1] = heights[i];
		}
		xs[n + 1] = xs[n];
		ys[n + 1] = 0;
		StdDraw.setPenColor(GroundConstants.EARTH_COLOR);
		StdDraw.filledPolygon(xs, ys);

		//bande d'herbe le long de la surface
		double[] gx = new double[2 * n];
		double[] gy = new double[2 * n];
		for (int i = 0; i < n; i++) {
			gx[i] = i * GroundConstants.X_RECT;
			gy[i] = heights[i];
			gx[2 * n - 1 - i] = gx[i];
			gy[2 * n - 1 - i] = heights[i] - 110;
		}
		StdDraw.setPenColor(GroundConstants.DARK_GREEN_COLOR);
		StdDraw.filledPolygon(gx, gy);
	}
}
