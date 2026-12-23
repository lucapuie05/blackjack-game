public class Main {

    public static void main(String[] args) {

        boolean useConsole = args.length > 0 && args[0].equalsIgnoreCase("console");
        GameUI ui = useConsole ? new ConsoleUI() : new SwingUI();

        Game game = new Game(ui);
        game.startGame();

    }
}
