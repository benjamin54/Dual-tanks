import java.awt.Color;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

class Constants {

	//SIZE VIEW (taille de la fenêtre en pixels)
	protected static final int X_VIEW = 900;
	protected static final int Y_VIEW = 500;

	//SIZE SCALE (repère du jeu)
	public static final double X_MAX = 10000;
	public static final double Y_MAX = 10000;

	//PIXELS PAR UNITÉ DU REPÈRE (le repère est anisotrope : 1 unité en x != 1 unité en y)
	public static final double PX_X = X_VIEW / X_MAX;
	public static final double PX_Y = Y_VIEW / Y_MAX;

	//HEIGHT Obus
	public static final float r = 60;

	//PHYSIQUE (unités du repère par image)
	public static final double GRAVITY = 10;

	//CADENCE : durée d'une image en millisecondes (50 images / seconde)
	public static final int FRAME_MS = 20;

	//COLORS
	public static final Color BLUE_COLOR = new Color(0,0,255);
	public static final Color RED_COLOR = new Color(255,0,0);
	public static final Color[] ACTIONS_COLOR = {BLUE_COLOR,RED_COLOR};
}

public class Main {

	//LOCAL LIST
	public static List<Tank> myTank = new ArrayList<Tank>();
	public static List<Obus> myObus = new ArrayList<Obus>();
	public static List<MissileVertical> myMissiles = new ArrayList<MissileVertical>();
	public static List<Mine> myMines = new ArrayList<Mine>();
	public static List<Cratere> myCraters = new ArrayList<Cratere>();

	//GLOBAL VARIABLES
	public static boolean endOfGame = false;
	protected static int endCountdown = 0;	//images restantes avant l'écran du gagnant
	protected static int flashFrames = 0;	//flash de couleur quand un joueur est touché
	protected static Color flashColor = Color.WHITE;
	//Mort subite : après SUDDEN_START images (60 s), chaque tank perd 1 PV toutes les SUDDEN_EVERY images (4 s)
	//=> plus de partie sans fin ; à égalité de PV, c'est un match nul
	protected static final int SUDDEN_START = 3000;
	protected static final int SUDDEN_EVERY = 200;
	protected static int gameFrames = 0;

	//GETTERS DES LISTES
	public static List<Obus> getListObus() {
		return myObus;
	}

	public static List<Tank> getListTank() {
		return myTank;
	}

	public static List<MissileVertical> getListMissiles() {
		return myMissiles;
	}

	//MAIN FUNCTION
	public static void main(String[] args) throws InterruptedException {

		initGame(); //on initialise la fenêtre du jeu (une seule fois)

		while (true) {
			Menu.navigation(); //on affiche le menu de navigation (bloque jusqu'au choix "Let's Go")
			newGame();         //on crée le terrain et les joueurs
			boolean aborted = playGame(); //boucle de jeu
			if (!aborted) {
				endGame(); //affichage du gagnant
			}
			clearGame(); //effacer toutes les données pour recommencer une partie
		}
	}

	protected static void initGame() {
		StdDraw.setCanvasSize(Constants.X_VIEW, Constants.Y_VIEW);
		StdDraw.setXscale(0, Constants.X_MAX);
		StdDraw.setYscale(0, Constants.Y_MAX);
		StdDraw.setTitle("Dual Tanks");
	}

	//Prépare une nouvelle partie : terrain + joueurs
	protected static void newGame() {
		clearGame();
		Ground.generateTerrain();
		for (int i = 0; i < Menu.numberOfPlayers; i++) { // i sera l'identifiant du tank
			myTank.add(new Tank(TankConstants.X_Tank + i * TankConstants.DISTANCE_Tank, TankConstants.Y_Tank, i));
		}
		endOfGame = false;
	}

	//Boucle de jeu. Retourne true si la partie a été abandonnée (Echap).
	protected static boolean playGame() throws InterruptedException {
		long nextFrame = System.nanoTime();
		while (true) {
			if (StdDraw.isKeyPressed(KeyEvent.VK_ESCAPE)) {
				return true;
			}
			step();
			StdDraw.show(0); //affiche la vue (la cadence est gérée ci-dessous)

			if (!endOfGame && Tank.endGame()) {
				endOfGame = true;
				endCountdown = 75; //on laisse l'explosion finale se jouer (1,5 s)
			}
			if (endOfGame && --endCountdown <= 0) {
				return false;
			}

			nextFrame += Constants.FRAME_MS * 1000000L;
			long pause = (nextFrame - System.nanoTime()) / 1000000L;
			if (pause > 0) {
				Thread.sleep(pause);
			} else {
				nextFrame = System.nanoTime(); //on a pris du retard : on ne cherche pas à le rattraper
			}
		}
	}

	//Une image du jeu : logique puis dessin
	protected static void step() {
		update();
		render();
	}

	protected static void update() {
		for (Tank t : myTank) {
			if (!endOfGame) {
				t.control(); //actions du joueur (déplacement, visée, tirs)
			}
			t.update();	//le tank suit le terrain
		}
		controlObus();     //obus : déplacement, collisions
		controlMissiles(); //missiles : déplacement, collisions
		controlMines();    //mines : collisions
		controlCraters();  //explosions en cours
		if (!endOfGame) {
			gameFrames++;
			if (gameFrames >= SUDDEN_START && (gameFrames - SUDDEN_START) % SUDDEN_EVERY == 0) {
				for (Tank t : myTank) {
					if (t.life > 0) t.life--;
				}
				flashFrames = 12;
				flashColor = Color.ORANGE;
			}
		}
	}

	protected static void render() {
		StdDraw.picture(Constants.X_MAX / 2, Constants.Y_MAX / 2, "ciel.png", Constants.X_MAX, Constants.Y_MAX);
		Ground.show();
		for (Mine m : myMines) {
			m.draw();
		}
		for (Tank t : myTank) {
			t.draw();
		}
		for (Obus o : myObus) {
			o.draw();
		}
		for (MissileVertical m : myMissiles) {
			m.draw();
		}
		for (Cratere c : myCraters) {
			c.show();
		}
		for (Tank t : myTank) {
			t.barre();
			t.controlLife();
		}
		if (!endOfGame && gameFrames >= SUDDEN_START - 500) {
			StdDraw.setPenColor(gameFrames >= SUDDEN_START ? Color.RED : Color.WHITE);
			StdDraw.text(Constants.X_MAX / 2, 9300, gameFrames >= SUDDEN_START ? "MORT SUBITE"
					: "Mort subite dans " + (int) Math.ceil((SUDDEN_START - gameFrames) / 50.0) + " s");
		}
		if (flashFrames > 0) { // flash de la couleur du joueur touché
			StdDraw.setPenColor(new Color(flashColor.getRed(), flashColor.getGreen(), flashColor.getBlue(), 70));
			StdDraw.filledRectangle(Constants.X_MAX / 2, Constants.Y_MAX / 2, Constants.X_MAX / 2, Constants.Y_MAX / 2);
			flashFrames--;
		}
	}

	//OBUS
	protected static void controlObus() {
		for (Iterator<Obus> it = myObus.iterator(); it.hasNext();) {
			Obus o = it.next();
			o.move();
			if (resolve(o, true)) {
				it.remove();
			}
		}
	}

	//MISSILES
	protected static void controlMissiles() {
		for (Iterator<MissileVertical> it = myMissiles.iterator(); it.hasNext();) {
			MissileVertical m = it.next();
			m.move();
			if (resolve(m, true)) {
				it.remove();
			}
		}
	}

	//MINES
	protected static void controlMines() {
		for (Iterator<Mine> it = myMines.iterator(); it.hasNext();) {
			Mine m = it.next();
			m.move();
			if (resolve(m, false)) {
				it.remove();
			}
		}
	}

	//EXPLOSIONS
	protected static void controlCraters() {
		for (Iterator<Cratere> it = myCraters.iterator(); it.hasNext();) {
			if (!it.next().update()) {
				it.remove();
			}
		}
	}

	//Gère les collisions d'un projectile. Retourne true s'il doit disparaître.
	protected static boolean resolve(Obus o, boolean collideWithGround) {
		for (Tank t : myTank) {
			if (t.getId() != o.getPlayerObus() && t.getLife() > 0 && t.isTouchedBy(o)) {
				explode(o, o.getYObus());
				t.hit(o.damage);
				return true;
			}
		}
		if (collideWithGround && o.getYObus() <= Ground.heightAt(o.getXObus())) {
			explode(o, Ground.heightAt(o.getXObus())); //explosion + cratère dans le sol
			return true;
		}
		//sorti du jeu
		return o.getXObus() < -500 || o.getXObus() > Constants.X_MAX + 500 || o.getYObus() < -500;
	}

	protected static void explode(Obus o, double y) {
		myCraters.add(new Cratere(o.getXObus(), y, o.craterRadius));
	}

	//Annonce le gagnant
	protected static void endGame() throws InterruptedException {
		String message = "Égalité !";
		for (Tank t : myTank) {
			if (t.getLife() > 0) {
				message = "Le joueur " + (t.getId() + 1) + " est vainqueur !";
			}
		}
		StdDraw.clear(Color.WHITE);
		StdDraw.setPenColor(Color.BLACK);
		StdDraw.setFont(new Font("Dialog", Font.BOLD, 28));
		StdDraw.text(Constants.X_MAX / 2, Constants.Y_MAX / 2 + 300, message);
		StdDraw.setFont(new Font("Dialog", Font.PLAIN, 14));
		StdDraw.text(Constants.X_MAX / 2, Constants.Y_MAX / 2 - 500, "Retour au menu...");
		StdDraw.rectangle(Constants.X_MAX / 2, Constants.Y_MAX / 2, 3600, 1300);
		StdDraw.show(4000);
	}

	//Remet tout à zéro (retour au menu d'accueil)
	protected static void clearGame() {
		myObus.clear();
		myTank.clear();
		myMines.clear();
		myMissiles.clear();
		myCraters.clear();
		flashFrames = 0;
		endOfGame = false;
		endCountdown = 0;
		gameFrames = 0;
	}

}
