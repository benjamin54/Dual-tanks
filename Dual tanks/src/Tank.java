import java.awt.Color;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.List;

class TankConstants {

	//Touches : chaque action peut avoir plusieurs touches (clavier AZERTY pour le joueur 2)
	public static final HashMap<String, int[]> FIRST_PLAYER_CONTROLS = new HashMap<String, int[]>();
	public static final HashMap<String, int[]> SECOND_PLAYER_CONTROLS = new HashMap<String, int[]>();
	public static final List<HashMap<String, int[]>> PLAYERS_CONTROLS = new java.util.ArrayList<HashMap<String, int[]>>();
	static {
		//FIRST PLAYER CONTROLS
		FIRST_PLAYER_CONTROLS.put("right", new int[]{KeyEvent.VK_RIGHT});
		FIRST_PLAYER_CONTROLS.put("left", new int[]{KeyEvent.VK_LEFT});
		FIRST_PLAYER_CONTROLS.put("up", new int[]{KeyEvent.VK_UP});			//relève le canon
		FIRST_PLAYER_CONTROLS.put("down", new int[]{KeyEvent.VK_DOWN});		//abaisse le canon
		FIRST_PLAYER_CONTROLS.put("Obus", new int[]{KeyEvent.VK_SPACE});
		FIRST_PLAYER_CONTROLS.put("barrage", new int[]{KeyEvent.VK_NUMPAD1, KeyEvent.VK_1, KeyEvent.VK_AMPERSAND});
		FIRST_PLAYER_CONTROLS.put("missile", new int[]{KeyEvent.VK_NUMPAD2, KeyEvent.VK_2});
		FIRST_PLAYER_CONTROLS.put("mine", new int[]{KeyEvent.VK_NUMPAD3, KeyEvent.VK_3, KeyEvent.VK_QUOTEDBL});

		//SECOND PLAYER CONTROLS
		SECOND_PLAYER_CONTROLS.put("right", new int[]{KeyEvent.VK_F});
		SECOND_PLAYER_CONTROLS.put("left", new int[]{KeyEvent.VK_S});
		SECOND_PLAYER_CONTROLS.put("up", new int[]{KeyEvent.VK_E});
		SECOND_PLAYER_CONTROLS.put("down", new int[]{KeyEvent.VK_D});
		SECOND_PLAYER_CONTROLS.put("Obus", new int[]{KeyEvent.VK_Q});
		SECOND_PLAYER_CONTROLS.put("barrage", new int[]{KeyEvent.VK_W});
		SECOND_PLAYER_CONTROLS.put("missile", new int[]{KeyEvent.VK_Z});
		SECOND_PLAYER_CONTROLS.put("mine", new int[]{KeyEvent.VK_A});

		PLAYERS_CONTROLS.add(FIRST_PLAYER_CONTROLS);
		PLAYERS_CONTROLS.add(SECOND_PLAYER_CONTROLS);
	}

	//RECT Tank
	public static final double X_Tank = 1400;
	public static final double Y_Tank = 1500;
	public static final double DISTANCE_Tank = 7600;
	public static final double SPEED_Tank = 40;			//déplacement par image
	public static final double SIZE_Tank = 700;			//taille du dessin
	public static final double OFFSET_Tank = 340;		//hauteur du centre du tank au-dessus du sol
	public static final double MAX_STEP = 160;			//marche maximale que le tank peut franchir
	public static final double SPACE_MINE_Obus = 500;
	public static final int AMOUNT_OF_LIFE = 10;
	public static final int STOCK_MINE = 2;
	public static final int STOCK_MISSILES = 1;
	public static final int STOCK_BARRAGE = 2;
	public static final int RELOAD_Obus = 30;			//images entre deux obus
	public static final int RELOAD_Barrage = 60;

	//Tank COLORS
	protected static final Color COLOR_FIRST_Tank = new Color(0,0,255);//bleu
	protected static final Color COLOR_SECOND_Tank = new Color(255,0,0);//rouge
	protected static final Color[] Tank_COLORS = {COLOR_FIRST_Tank,COLOR_SECOND_Tank};

	//HUD
	protected static final double HUD_WIDTH = 3400;
	protected static final double HUD_HEIGHT = 950;
	protected static final double HUD_MARGIN = 200;
}

public class Tank {

	//CLASS PROPERTIES
	protected double x;
	protected double y;
	protected double fallSpeed;
	protected int id;
	protected int stockMine;
	protected int stockMissile;
	protected int stockBarrage;
	protected int life;
	protected int reload;
	protected boolean isMined;
	protected boolean isObusd;
	protected boolean isMissiled;
	protected boolean isBarraged;
	protected Cannon cannon;

	//CLASS INITIALIZER
	Tank(double px, double py,int pId) {
		this.x = px;
		this.id = pId;
		this.life = TankConstants.AMOUNT_OF_LIFE;
		this.stockMine = TankConstants.STOCK_MINE;
		this.stockMissile=TankConstants.STOCK_MISSILES;
		this.stockBarrage=TankConstants.STOCK_BARRAGE;
		this.isMined = false;
		this.isObusd = false;
		this.isMissiled = false;
		this.isBarraged = false;
		this.cannon = new Cannon(this);
		this.y = groundLevel(); //posé sur le terrain dès le départ
	}

	//GETTERS
	public double getX() {// retourne la position en x du tank
		return x;
	}

	public double getY() { // retourne la position en y du tank
		return y;
	}

	public int getLife() { // retourne le nombre de vie
		return life;
	}

	public int getId() { // retourne l'ID
		return id;
	}

	public Cannon getCannon() {
		return cannon;
	}

	public boolean getIsMined() { // retourne vrai si le tank lâche une mine, faux sinon
		return isMined;
	}

	public boolean getIsObusd() { // retourne vrai si le tank tire un Obus, faux sinon
		return isObusd;
	}
	public boolean getIsMissiled() { // retourne vrai si le tank tire un missile vertical, faux sinon
		return isMissiled;
	}

	//SETTERS
	public void setIsMined(boolean mined) {
		isMined = mined;
	}

	public void setIsObusd(boolean Obusd) {
		isObusd = Obusd;
	}
	public void setIsMissiled(boolean Missiled) {
		isMissiled = Missiled;
	}

	//Le tank encaisse des dégâts (la vie ne descend jamais sous 0)
	public void hit(int damage) {
		life = Math.max(0, life - damage);
		Main.flashFrames = 5;
		Main.flashColor = TankConstants.Tank_COLORS[id];
		if (life == 0) { // destruction du tank : grosse explosion
			Main.myCraters.add(new Cratere(x, y, 450, 60));
		}
	}

	//La touche d'une action est-elle enfoncée ?
	protected boolean pressed(String action) {
		for (int key : TankConstants.PLAYERS_CONTROLS.get(id).get(action)) {
			if (StdDraw.isKeyPressed(key)) {
				return true;
			}
		}
		return false;
	}

	//Actions du joueur : déplacement, inclinaison du canon, tirs
	public void control() {
		if (life <= 0) {
			return;
		}
		if (pressed("left"))  left();
		if (pressed("right")) right();
		if (pressed("up"))    cannon.raise();
		if (pressed("down"))  cannon.lower();
		if (reload > 0) reload--;

		//obus de base : maintenir la touche tire à la cadence de rechargement
		isObusd = pressed("Obus");
		if (isObusd && reload == 0) {
			Main.myObus.add(newShell(0));
			reload = TankConstants.RELOAD_Obus;
		}

		//obus barrage : une salve de plusieurs obus
		boolean barrage = pressed("barrage");
		if (barrage && !isBarraged && reload == 0 && stockBarrage > 0) {
			for (int k = 0; k < ObusConstants.BARRAGE_COUNT; k++) {
				Obus o = newShell((k - (ObusConstants.BARRAGE_COUNT - 1) / 2.0) * ObusConstants.BARRAGE_SPREAD);
				o.damage = ObusConstants.DAMAGE_Barrage;
				o.craterRadius = ObusConstants.CRATER_Barrage;
				Main.myObus.add(o);
			}
			stockBarrage--;
			reload = TankConstants.RELOAD_Barrage;
		}
		isBarraged = barrage;

		//missile vertical (une pression = un missile)
		boolean missile = pressed("missile");
		if (missile && !isMissiled && stockMissile > 0) {
			Main.myMissiles.add(new MissileVertical(x, y + 350, Constants.r, 0, 0, id, true));
			stockMissile--;
		}
		isMissiled = missile;

		//mine (une pression = une mine)
		boolean mine = pressed("mine");
		if (mine && !isMined && stockMine > 0) {
			Main.myMines.add(new Mine(x, Ground.heightAt(x) + 60, 0, 0, 0, id, true));
			stockMine--;
		}
		isMined = mine;
	}

	//Un obus tiré par la bouche du canon, avec un écart d'angle en degrés
	protected Obus newShell(double angleOffset) {
		return new Obus(cannon.tipX(), cannon.tipY(), Constants.r,
				cannon.vx(ObusConstants.SPEED_Obus, angleOffset),
				cannon.vy(ObusConstants.SPEED_Obus, angleOffset), id, true);
	}

	//Hauteur du centre du tank quand il est posé sur le sol
	protected double groundLevel() {
		double half = TankConstants.SIZE_Tank / 2 - 100;
		return Ground.maxHeight(x - half, x + half) + TankConstants.OFFSET_Tank;
	}

	//Le tank suit le terrain : il monte les pentes et tombe dans les cratères
	public void update() {
		border();
		double target = groundLevel();
		if (y > target) {
			fallSpeed = Math.min(fallSpeed + 4, 120);
			y = Math.max(target, y - fallSpeed);
		} else {
			fallSpeed = 0;
			y = Math.min(target, y + 80);
		}
	}

	//bordures
	public void border() { // empêche le tank de sortir de la fenêtre
		x = Math.max(350, Math.min(Constants.X_MAX - 350, x));
	}

	//Déplace le tank de dx sauf si la marche à franchir est trop haute (bord de cratère)
	protected void move(double dx) {
		double nx = x + dx;
		double half = TankConstants.SIZE_Tank / 2 - 100;
		double next = Ground.maxHeight(nx - half, nx + half) + TankConstants.OFFSET_Tank;
		if (next - y <= TankConstants.MAX_STEP) {
			x = nx;
		}
	}

	public void left() { // déplacement vers la gauche
		move(-TankConstants.SPEED_Tank);
	}
	public void right() { // déplacement vers la droite
		move(TankConstants.SPEED_Tank);
	}

	//Un projectile touche-t-il ce tank ?
	public boolean isTouchedBy(Obus o) {
		return Math.abs(o.getXObus() - x) < o.hitHalfWidth && Math.abs(o.getYObus() - y) < o.hitHalfHeight;
	}

	//fin du jeu : dès qu'un joueur n'a plus de vie
	public static boolean endGame(){
		List<Tank> tanks = Main.getListTank();
		for (Tank t : tanks) {
			if (t.life < 1) {
				return true;
			}
		}
		return false;
	}

	//DESSIN DU TANK
	public void draw() {
		if (life <= 0) {
			return;	//tank détruit
		}
		StdDraw.picture(x, y, id == 0 ? "tank11.png" : "tank22.png", TankConstants.SIZE_Tank, TankConstants.SIZE_Tank);
		cannon.draw();
		StdDraw.setPenColor(Constants.ACTIONS_COLOR[id]);
		StdDraw.setFont(new Font("Dialog", Font.BOLD, 12));
		StdDraw.text(x, y + 650, "J" + (id + 1));
	}

	//barre de vie : cadre de couleur du joueur, en haut de l'écran
	protected double hudLeft() {
		return id == 0 ? TankConstants.HUD_MARGIN : Constants.X_MAX - TankConstants.HUD_MARGIN - TankConstants.HUD_WIDTH;
	}

	public void barre() {
		StdDraw.setPenColor(TankConstants.Tank_COLORS[id]);
		StdDraw.filledRectangle(hudLeft() + TankConstants.HUD_WIDTH / 2, Constants.Y_MAX,
				TankConstants.HUD_WIDTH / 2, TankConstants.HUD_HEIGHT);
	}

	//affiche les vies, le stock et l'angle du canon (ou une tête de mort si le joueur est mort)
	public void controlLife() {
		double left = hudLeft();
		if (life > 0) {
			StdDraw.setPenColor(new Color(94,218,146));
			for (int g = 0; g < life; g++) {
				StdDraw.filledSquare(left + 250 + g * 260, Constants.Y_MAX - 330, 100);
			}
			StdDraw.setPenColor(Color.WHITE);
			StdDraw.setFont(new Font("Dialog", Font.BOLD, 11));
			StdDraw.text(left + TankConstants.HUD_WIDTH / 2, Constants.Y_MAX - 760,
					"Mines " + stockMine + "  Missile " + stockMissile + "  Barrage " + stockBarrage
					+ "  Angle " + Math.round(cannon.getAngle()) + "°");
		} else {
			StdDraw.picture(left + TankConstants.HUD_WIDTH / 2, Constants.Y_MAX - 450, "tete-de-mort_design.png", 300, 500);
		}
	}

}
