package org.example;

import java.awt.*;
import java.awt.image.BufferedImage;

public class TrayManager {

    private static TrayIcon trayIcon;

    public static void init(Runnable onExit) {

        if (!SystemTray.isSupported()) {
            return;
        }

        SystemTray tray = SystemTray.getSystemTray();

        Image image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);

        PopupMenu popupMenu = new PopupMenu();

        MenuItem exitItem = new MenuItem("Sair");
        exitItem.addActionListener(e -> onExit.run());

        popupMenu.add(exitItem);

        trayIcon = new TrayIcon(image, "Desktop Toggle", popupMenu);
        trayIcon.setImageAutoSize(true);

        try {
            tray.add(trayIcon);
        } catch (AWTException e) {
            trayIcon = null;
        }
    }

    public static void notify(String title, String message) {
        if (trayIcon != null) {
            trayIcon.displayMessage(
                    title,
                    message,
                    TrayIcon.MessageType.NONE
            );
        }
    }

    public static void remove() {
        if (trayIcon != null) {
            SystemTray.getSystemTray().remove(trayIcon);
        }
    }
}
