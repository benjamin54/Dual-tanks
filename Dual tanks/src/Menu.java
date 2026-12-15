import java.awt.Color;
import java.awt.Font;
import java.awt.event.KeyEvent;

class MenuConstants {

	//Un bouton est défini par ses pixels dans l'image du menu : {gauche, haut, largeur, hauteur}
	//(les images sont étirées sur toute la fenêtre, on convertit donc en proportion)
	protected static final double[] START_BUTTON = {130, 272, 193, 71};	//image menu_template.png
	protected static final double[] HELP_BUTTON = {563, 272, 192, 71};
	protected static final double[] BACK_BUTTON = {30, 25, 75, 65};		//image menu_instructions1.png
	protected static final double[] TWO_PLAYERS = {384, 159, 216, 78};	//image menu_start.png

	protected static final double[] SIZE_TEMPLATE = {900, 502};
	protected static final double[] SIZE_INSTRUCTIONS = {900, 502};
	protected static final double[] SIZE_START = {1010, 563};

	//Convertit un bouton (pixels de l'image) en rectangle du repère du jeu {x0, y0, x1, y1}
	protected static double[] area(double[] button, double[] image) {
		return new double[] {
			button[0] / image[0] * Constants.X_MAX,
			Constants.Y_MAX * (1 - (button[1] + button[3]) / image[1]),
			(button[0] + button[2]) / image[0] * Constants.X_MAX,
			Constants.Y_MAX * (1 - button[1] / image[1])
		};
	}
}

public class Menu {

	//ÉCRANS
	protected static final int HOME = 0;
	protected static final int INSTRUCTIONS = 1;
	protected static final int PLAYERS = 2;

	//GLOBAL VARIABLES
	public static int numberOfPlayers;

	protected static boolean inside(double[] area) {
		return area[0] < StdDraw.mouseX() && StdDraw.mouseX() < area[2]
			&& area[1] < StdDraw.mouseY() && StdDraw.mouseY() < area[3];
	}

	//Dessine le cadre de survol d'un bouton et indique s'il est cliqué
	protected static boolean button(double[] area, boolean clicked) {
		if (!inside(area)) {
			return false;
		}
		StdDraw.setPenColor(Color.WHITE);
		StdDraw.rectangle((area[0] + area[2]) / 2, (area[1] + area[3]) / 2, (area[2] - area[0]) / 2, (area[3] - area[1]) / 2);
		return clicked;
	}

	//Menu de navigation : retourne quand la partie doit commencer (numberOfPlayers est alors défini)
	public static void navigation() throws InterruptedException {
		int screen = HOME;
		boolean wasPressed = true;	//un clic déjà en cours à l'arrivée sur un écran est ignoré
		boolean wasEscape = true;
		numberOfPlayers = 0;

		while (numberOfPlayers == 0) {
			boolean pressed = StdDraw.mousePressed();
			boolean clicked = pressed && !wasPressed;
			wasPressed = pressed;
			boolean escape = StdDraw.isKeyPressed(KeyEvent.VK_ESCAPE);
			boolean escapePressed = escape && !wasEscape;
			wasEscape = escape;

			if (screen == HOME) { //accueil : Start / Instructions
				StdDraw.picture(Constants.X_MAX/2, Constants.Y_MAX/2, "menu_template.png", Constants.X_MAX, Constants.Y_MAX);
				if (button(MenuConstants.area(MenuConstants.START_BUTTON, MenuConstants.SIZE_TEMPLATE), clicked)) {
					screen = PLAYERS;
					wasPressed = true;
				} else if (button(MenuConstants.area(MenuConstants.HELP_BUTTON, MenuConstants.SIZE_TEMPLATE), clicked)) {
					screen = INSTRUCTIONS;
					wasPressed = true;
				}
			} else if (screen == INSTRUCTIONS) { //vue des instructions
				StdDraw.picture(Constants.X_MAX/2, Constants.Y_MAX/2, "menu_instructions1.png", Constants.X_MAX, Constants.Y_MAX);
				drawPlayer2Controls();
				if (button(MenuConstants.area(MenuConstants.BACK_BUTTON, MenuConstants.SIZE_INSTRUCTIONS), clicked) || escapePressed) {
					screen = HOME;
					wasPressed = true;
				}
			} else { //"Are you ready ?" : lancement de la partie à 2 joueurs
				StdDraw.picture(Constants.X_MAX/2, Constants.Y_MAX/2, "menu_start.png", Constants.X_MAX, Constants.Y_MAX);
				if (button(MenuConstants.area(MenuConstants.TWO_PLAYERS, MenuConstants.SIZE_START), clicked)) {
					numberOfPlayers = 2;
				}
				if (escapePressed) {
					screen = HOME;
				}
			}
			StdDraw.show(15);
		}
	}

	//L'image des instructions ne décrit que le joueur 1 : on ajoute les touches du joueur 2
	protected static void drawPlayer2Controls() {
		String[] lines = {
			"Joueur 2 (clavier AZERTY)",
			"S / F : se déplacer",
			"E / D : relever / abaisser le canon",
			"Q : obus      W : obus barrage",
			"Z : missile vertical      A : mine",
			"Échap : retour au menu / quitter la partie"
		};
		StdDraw.setPenColor(Color.WHITE);
		for (int i = 0; i < lines.length; i++) {
			StdDraw.setFont(new Font("Dialog", i == 0 ? Font.BOLD : Font.PLAIN, 14));
			StdDraw.text(7300, 7500 - i * 520, lines[i]);
		}
	}
}
