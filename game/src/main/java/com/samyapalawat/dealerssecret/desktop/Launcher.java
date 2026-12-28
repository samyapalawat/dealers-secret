package com.samyapalawat.dealerssecret.desktop;

import com.samyapalawat.dealerssecret.domain.Session;
import javax.swing.SwingUtilities;

public final class Launcher {

    private Launcher() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Session session = new Session();
            session.startRound();

            new UI(session);
        });
    }
}