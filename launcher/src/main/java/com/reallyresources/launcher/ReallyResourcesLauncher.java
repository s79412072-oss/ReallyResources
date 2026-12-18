package com.reallyresources.launcher;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.*;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public final class ReallyResourcesLauncher {
    private static final String MC_VERSION = "26.1.2";
    private static final String FABRIC_META = "https://meta.fabricmc.net";
    private static final HttpClient HTTP = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();

    private final JFrame frame = new JFrame("Really Resources Launcher");
    private final JTextField directory = new JTextField(defaultGameDir().toString());
    private final JLabel status = new JLabel("Готов к установке");
    private final JProgressBar progress = new JProgressBar();
    private final JButton install = new JButton("УСТАНОВИТЬ FABRIC");
    private final JButton launch = new JButton("ЗАПУСТИТЬ КОПИЮ");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ReallyResourcesLauncher().show());
    }

    private void show() {
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(760, 500));
        frame.setSize(900, 590);
        frame.setLocationRelativeTo(null);
        frame.setContentPane(buildUi());
        install.addActionListener(e -> installFabric());
        launch.addActionListener(e -> launchCopy());
        frame.setVisible(true);
    }

    private JPanel buildUi() {
        JPanel root = new JPanel(new BorderLayout(24, 18));
        root.setBackground(new Color(15, 19, 29));
        root.setBorder(new EmptyBorder(28, 34, 28, 34));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel brand = new JLabel("REALLY RESOURCES");
        brand.setForeground(new Color(255, 211, 110));
        brand.setFont(new Font("Segoe UI", Font.BOLD, 29));
        JLabel subtitle = new JLabel("CLIENT LAUNCHER  •  MINECRAFT 26.1.2  •  FABRIC");
        subtitle.setForeground(new Color(174, 187, 210));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.add(brand);
        titles.add(Box.createVerticalStrut(7));
        titles.add(subtitle);
        header.add(titles, BorderLayout.WEST);
        root.add(header, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(new EmptyBorder(30, 0, 10, 0));
        center.add(section("ИГРОВОЙ ПРОФИЛЬ"));
        center.add(Box.createVerticalStrut(12));

        JPanel pathRow = new JPanel(new BorderLayout(10, 0));
        pathRow.setOpaque(false);
        directory.setBackground(new Color(31, 39, 55));
        directory.setForeground(Color.WHITE);
        directory.setCaretColor(Color.WHITE);
        directory.setBorder(new EmptyBorder(11, 12, 11, 12));
        JButton browse = button("ОБЗОР");
        browse.addActionListener(e -> chooseDirectory());
        pathRow.add(directory, BorderLayout.CENTER);
        pathRow.add(browse, BorderLayout.EAST);
        center.add(pathRow);
        center.add(Box.createVerticalStrut(24));

        JLabel note = new JLabel("<html><div style='width:620px'>Лаунчер создаёт отдельную копию Minecraft в выбранной папке и устанавливает туда Fabric и Really Resources. Для безопасного входа используется официальный Minecraft Launcher; после установки выбери профиль Fabric в этой копии.</div></html>");
        note.setForeground(new Color(174, 187, 210));
        note.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        center.add(note);
        center.add(Box.createVerticalStrut(30));

        JPanel actions = new JPanel(new GridLayout(1, 2, 14, 0));
        actions.setOpaque(false);
        stylePrimary(install);
        styleSecondary(launch);
        actions.add(install);
        actions.add(launch);
        center.add(actions);
        center.add(Box.createVerticalStrut(25));

        progress.setStringPainted(true);
        progress.setString("Ожидание");
        progress.setForeground(new Color(255, 91, 85));
        progress.setBackground(new Color(31, 39, 55));
        progress.setBorderPainted(false);
        center.add(progress);
        center.add(Box.createVerticalStrut(10));
        status.setForeground(new Color(210, 220, 235));
        status.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        center.add(status);

        root.add(center, BorderLayout.CENTER);
        JLabel footer = new JLabel("REALLY RESOURCES  /  INDEPENDENT FABRIC CLIENT");
        footer.setForeground(new Color(102, 117, 143));
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        root.add(footer, BorderLayout.SOUTH);
        return root;
    }

    private JLabel section(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(236, 241, 250));
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return label;
    }

    private JButton button(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setBackground(new Color(43, 53, 73));
        b.setForeground(Color.WHITE);
        return b;
    }

    private void stylePrimary(JButton b) {
        b.setFocusPainted(false);
        b.setBackground(new Color(255, 91, 85));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setPreferredSize(new Dimension(200, 48));
    }

    private void styleSecondary(JButton b) {
        b.setFocusPainted(false);
        b.setBackground(new Color(43, 53, 73));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setPreferredSize(new Dimension(200, 48));
    }

    private void chooseDirectory() {
        JFileChooser chooser = new JFileChooser(directory.getText());
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
            directory.setText(chooser.getSelectedFile().toPath().toString());
        }
    }

    private void installFabric() {
        install.setEnabled(false);
        launch.setEnabled(false);
        progress.setValue(0);
        progress.setString("Подготовка");
        CompletableFuture.runAsync(() -> {
            try {
                Path gameDir = Path.of(directory.getText()).toAbsolutePath().normalize();
                Files.createDirectories(gameDir);
                setStatus("Получаю совместимую версию Fabric Loader…", 10);
                String loader = latestLoader();
                Path installer = Files.createTempFile("rr-fabric-installer-", ".jar");
                try {
                    download("https://maven.fabricmc.net/net/fabricmc/fabric-installer/1.1.2/fabric-installer-1.1.2.jar", installer);
                    setStatus("Устанавливаю Fabric " + loader + " для Minecraft " + MC_VERSION + "…", 55);
                    Process process = new ProcessBuilder(javaExecutable(), "-jar", installer.toString(), "client",
                            "-dir", gameDir.toString(), "-mcversion", MC_VERSION,
                            "-loader", loader)
                            .redirectErrorStream(true).start();
                    String output;
                    try (InputStream in = process.getInputStream()) {
                        output = new String(in.readAllBytes());
                    }
                    int exit = process.waitFor();
                    if (exit != 0) throw new IOException("Fabric installer завершился с кодом " + exit + ": " + output);
                    installClientFiles(gameDir);
                    setStatus("Копия Minecraft установлена. Нажми «ЗАПУСТИТЬ КОПИЮ» и выбери профиль Fabric " + MC_VERSION + " в официальном лаунчере.", 100);
                } finally {
                    Files.deleteIfExists(installer);
                }
            } catch (Exception ex) {
                setStatus("Ошибка установки: " + ex.getMessage(), 0);
            } finally {
                SwingUtilities.invokeLater(() -> {
                    install.setEnabled(true);
                    launch.setEnabled(true);
                });
            }
        });
    }

    private void installClientFiles(Path gameDir) throws Exception {
        Path mods = gameDir.resolve("mods");
        Files.createDirectories(mods);
        try (InputStream mod = ReallyResourcesLauncher.class.getResourceAsStream("/really-resources-client.jar")) {
            if (mod == null) throw new IOException("В сборке лаунчера нет встроенного JAR мода. Пересобери launcher после сборки client-mod.");
            Files.copy(mod, mods.resolve("really-resources-client.jar"), StandardCopyOption.REPLACE_EXISTING);
        }
        String apiVersion = "0.155.5+26.1.2";
        String apiUrl = "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/" + apiVersion
                + "/fabric-api-" + apiVersion + ".jar";
        download(apiUrl, mods.resolve("fabric-api-" + apiVersion + ".jar"));
    }

    private String latestLoader() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(FABRIC_META + "/v2/versions/loader/" + MC_VERSION)).GET().build();
        HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) throw new IOException("Fabric Meta API: HTTP " + response.statusCode());
        JsonArray versions = JsonParser.parseString(response.body()).getAsJsonArray();
        if (versions.isEmpty()) throw new IOException("Для Minecraft " + MC_VERSION + " не найден Fabric Loader");
        return versions.get(0).getAsJsonObject().getAsJsonObject("loader").get("version").getAsString();
    }

    private void download(String url, Path target) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
        HttpResponse<Path> response = HTTP.send(request, HttpResponse.BodyHandlers.ofFile(target));
        if (response.statusCode() != 200) throw new IOException("Не удалось скачать Fabric Installer: HTTP " + response.statusCode());
    }

    private String javaExecutable() {
        String exe = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win") ? "java.exe" : "java";
        Path bundled = Path.of(System.getProperty("java.home"), "bin", exe);
        return Files.exists(bundled) ? bundled.toString() : exe;
    }

    private void launchCopy() {
        try {
            Path gameDir = Path.of(directory.getText()).toAbsolutePath().normalize();
            String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
            if (os.contains("win")) {
                Path[] candidates = {
                        Path.of(System.getenv().getOrDefault("ProgramFiles", "C:/Program Files"), "Minecraft Launcher", "MinecraftLauncher.exe"),
                        Path.of(System.getenv().getOrDefault("ProgramFiles(x86)", "C:/Program Files (x86)"), "Minecraft Launcher", "MinecraftLauncher.exe"),
                        Path.of(System.getenv().getOrDefault("LOCALAPPDATA", ""), "Programs", "Minecraft Launcher", "MinecraftLauncher.exe")
                };
                for (Path candidate : candidates) {
                    if (Files.exists(candidate)) {
                        new ProcessBuilder(candidate.toString(), "--workDir", gameDir.toString()).start();
                        setStatus("Официальный лаунчер открыт для отдельной копии. Выбери профиль Fabric " + MC_VERSION + " и нажми «Играть».", 100);
                        return;
                    }
                }
                new ProcessBuilder("cmd", "/c", "start", "", "minecraft://").start();
                setStatus("Открыл Minecraft Launcher. Укажи отдельную папку копии и выбери профиль Fabric " + MC_VERSION + ".", 100);
            } else if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(gameDir.toFile());
                setStatus("Открыл папку отдельной копии. Запусти официальный Minecraft Launcher и выбери профиль Fabric.", 100);
            }
        } catch (Exception ex) {
            setStatus("Не удалось открыть лаунчер: " + ex.getMessage(), 0);
        }
    }

    private void setStatus(String message, int value) {
        SwingUtilities.invokeLater(() -> {
            status.setText(message);
            progress.setValue(value);
            progress.setString(value == 100 ? "Готово" : value + "%");
        });
    }

    private static Path defaultGameDir() {
        String home = System.getProperty("user.home");
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        if (os.contains("win")) {
            String appData = System.getenv("APPDATA");
            return Path.of(appData == null ? home : appData, ".reallyresources");
        }
        if (os.contains("mac")) return Path.of(home, "Library", "Application Support", "reallyresources");
        return Path.of(home, ".reallyresources");
    }
}
