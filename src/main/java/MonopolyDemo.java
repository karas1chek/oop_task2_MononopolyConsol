

import config.GameConfig;
import config.GameConfigLoader;
import config.XmlGameConfigLoader;
import engine.GameEngine;
import strategy.ConsoleStrategyFactory;
import strategy.PlayerStrategy;
import strategy.RandomStrategyFactory;
import strategy.StrategyFactory;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class MonopolyDemo {
    public static void main(String[] args) throws Exception {
        Charset cs = System.console() != null ? System.console().charset() : StandardCharsets.UTF_8;
        System.setOut(new PrintStream(System.out, true, cs));
        System.setErr(new PrintStream(System.err, true, cs));

        String configPath = args.length > 0 ? args[0] : "src/main/resources/game-config.xml";
        GameConfigLoader loader = new XmlGameConfigLoader();
        GameConfig config;
        try (InputStream in = openConfig(configPath)) {
            config = loader.load(in);
        }

        Scanner scanner = new Scanner(System.in, cs);

        StrategyFactory[] factories = new StrategyFactory[] {
                new ConsoleStrategyFactory(scanner),
                new RandomStrategyFactory()
        };

        System.out.println("=== Демонстрация Монополии ===");
        System.out.print("Количество игроков (2-4): ");
        int count = readInt(scanner, 2, 4);

        GameEngine engine = new GameEngine(config);
        for (int i = 1; i <= count; i++) {
            System.out.print("Имя игрока " + i + ": ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) name = "Игрок " + i;

            System.out.println("Выберите стратегию для " + name + ":");
            for (int j = 0; j < factories.length; j++) {
                System.out.println("  " + (j + 1) + ") " + factories[j].getName());
            }
            System.out.print("> ");
            int choice = readInt(scanner, 1, factories.length);

            PlayerStrategy strategy = factories[choice - 1].create();
            engine.addPlayer(name, strategy);
        }

        engine.start();
    }

    private static InputStream openConfig(String path) throws Exception {
        Path p = Path.of(path);
        if (Files.exists(p)) return Files.newInputStream(p);
        InputStream fromResource = MonopolyDemo.class.getClassLoader().getResourceAsStream("game-config.xml");
        if (fromResource != null) return fromResource;
        throw new IllegalArgumentException("Не найден файл конфигурации: " + path);
    }

    private static int readInt(Scanner scanner, int min, int max) {
        while (true) {
            String line = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
            try {
                int v = Integer.parseInt(line);
                if (v >= min && v <= max) return v;
            } catch (NumberFormatException ignored) {
            }
            System.out.print("Введите число от " + min + " до " + max + ": ");
        }
    }
}

