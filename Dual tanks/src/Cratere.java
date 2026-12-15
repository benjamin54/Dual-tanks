//Une explosion : creuse un cratère dans le terrain et affiche l'explosion quelques images
public class Cratere {
	protected double xCratere;
	protected double yCratere;
	protected double rayon;
	protected int ttl;	//durée de l'animation (en images)

	Cratere(double xCratere, double yCratere, double rayon){
		this(xCratere, yCratere, rayon, 18);
	}

	Cratere(double xCratere, double yCratere, double rayon, int duree){
		this.ttl=duree;
		this.xCratere=xCratere;
		this.yCratere=yCratere;
		this.rayon=rayon;
		Ground.dig(xCratere, yCratere, rayon);	//le terrain est modifié définitivement
	}

	public void show(){ // afficher l'explosion
		StdDraw.picture(xCratere, yCratere + rayon * 0.4, "boom.png", rayon * 3, rayon * 3.6);
	}

	//retourne false quand l'animation est terminée
	public boolean update(){
		ttl--;
		return ttl > 0;
	}
}
