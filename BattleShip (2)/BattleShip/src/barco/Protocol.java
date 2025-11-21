package barco;

public class Protocol {
    public static String entrar(){ return "ENTRAR"; }
    public static String nueva(){ return "NUEVA"; }
    public static String attack(int x, int y){ return "ATTACK " + x + " " + y; }
    public static String ready(){ return "READY"; }
    public static String result(String type, int x, int y){ return "RESULT " + type + " " + x + " " + y; }
    public static String gameoverWin(){ return "GAMEOVER WIN"; }
    public static String gameoverLose(){ return "GAMEOVER LOSE"; }
}
