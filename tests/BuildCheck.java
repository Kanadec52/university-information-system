import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;

// Запускается командой java tests/BuildCheck.java из корня проекта.
public class BuildCheck {
    private static final JTextArea output = new JTextArea();

    private static void run(List<String> command, String display) throws Exception {
        output.append("$ " + display + "\n");
        Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
        try (BufferedReader reader = process.inputReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line + "\n");
                System.out.println(line);
            }
        }
        int exit = process.waitFor();
        output.append("Exit code: " + exit + "\n\n");
        if (exit != 0) throw new IllegalStateException(display);
    }

    private static void capture() throws IOException {
        output.setBackground(new Color(19, 38, 58));
        output.setForeground(new Color(222, 243, 244));
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
        output.setMargin(new Insets(20, 26, 4, 26));
        output.setSize(output.getPreferredSize());
        BufferedImage image = new BufferedImage(output.getWidth(), output.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        output.printAll(g);
        g.dispose();
        ImageIO.write(image, "png", new File("images/build.png"));
    }

    public static void main(String[] args) throws Exception {
        Files.createDirectories(Path.of("images"));
        Files.createDirectories(Path.of("build"));
        run(List.of("javac", "-version"), "javac -version");
        List<String> compile = new ArrayList<>(List.of("javac", "--release", "17", "-encoding", "UTF-8", "-d", "build"));
        for (String folder : List.of("src", "tests")) {
            try (var files = Files.list(Path.of(folder))) {
                files.filter(p -> p.toString().endsWith(".java")).map(Path::toString).sorted().forEach(compile::add);
            }
        }
        run(compile, "javac --release 17 -encoding UTF-8 -d build src/*.java tests/*.java");
        run(List.of("java", "-cp", "build", "UniversityTest", "--screenshot"),
                "java -cp build UniversityTest --screenshot");
        capture();
    }
}
