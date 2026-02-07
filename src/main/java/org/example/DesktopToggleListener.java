package org.example;

import com.sun.jna.platform.win32.*;
import com.sun.jna.platform.win32.WinDef.HWND;
import com.sun.jna.platform.win32.WinUser.MSG;
import com.sun.jna.platform.win32.WinUser;

import java.util.concurrent.atomic.AtomicBoolean;

public class DesktopToggleListener {

    private static final int HOTKEY_ID = 1;

    //Declaração das teclas
    private static final int MOD_CTRL = WinUser.MOD_CONTROL; //CTRL
    private static final int MOD_ALT = WinUser.MOD_ALT; //ALT
    private static final int VK_D = 0x44; //D

    public static void main(String[] args) {

        AtomicBoolean running = new AtomicBoolean(false);

        TrayManager.init(() -> {
             running.set(false);
            TrayManager.remove();
            User32.INSTANCE.UnregisterHotKey(null, HOTKEY_ID);
            System.exit(0);
        });

        if (!User32.INSTANCE.RegisterHotKey(null, HOTKEY_ID, MOD_CTRL | MOD_ALT, VK_D)) {
            System.exit(1);
        }

        MSG msg = new MSG();

        while (running.get() && User32.INSTANCE.GetMessage(msg, null, 0, 0) != 0) {
            if (msg.message == WinUser.WM_HOTKEY) {
                toggleDesktopIcons();
            }
        }

        while (User32.INSTANCE.GetMessage(msg, null, 0, 0) != 0) {
            if (msg.message == WinUser.WM_HOTKEY) {
                toggleDesktopIcons();
            }
        }

        User32.INSTANCE.UnregisterHotKey(null, HOTKEY_ID);

        // Registra hotkey global
        if (!User32.INSTANCE.RegisterHotKey(null, HOTKEY_ID, MOD_CTRL | MOD_ALT, VK_D)) {
            System.exit(1);
        }

        while (User32.INSTANCE.GetMessage(msg, null, 0, 0) != 0) {
            if (msg.message == WinUser.WM_HOTKEY) {
                toggleDesktopIcons();
            }
        }

        User32.INSTANCE.UnregisterHotKey(null, HOTKEY_ID);
    }

    private static boolean iconsVisible = true;

    private static void toggleDesktopIcons() {

        HWND progman = User32.INSTANCE.FindWindow("Progman", null);

        HWND shellViewWin = User32.INSTANCE.FindWindowEx(
                progman,
                null,
                "SHELLDLL_DefView",
                null
        );

        if (shellViewWin == null) {
            HWND workerW = User32.INSTANCE.FindWindow("WorkerW", null);
            while (workerW != null && shellViewWin == null) {
                shellViewWin = User32.INSTANCE.FindWindowEx(
                        workerW,
                        null,
                        "SHELLDLL_DefView",
                        null
                );
                workerW = User32.INSTANCE.FindWindowEx(null, workerW, "WorkerW", null);
            }
        }

        if (shellViewWin != null) {
            User32.INSTANCE.SendMessage(
                    shellViewWin,
                    0x0111, // WM_COMMAND
                    new WinDef.WPARAM(0x7402),
                    new WinDef.LPARAM(0)
            );

            iconsVisible = !iconsVisible;

            if (iconsVisible) {
                TrayManager.notify("Área de Trabalho", "Ícones exibidos");
            } else {
                TrayManager.notify("Área de Trabalho", "Ícones ocultados");
            }
        }
    }

}
