package pms.userinterface;

import javafx.application.Platform;

/** Runs UI code on the JavaFX thread, starting the JavaFX toolkit on first use. */
final class Fx {

    static void run(Runnable action) {
        try {
            Platform.startup(action);
        } catch (IllegalStateException alreadyStarted) {
            if (Platform.isFxApplicationThread()) {
                action.run();
            } else {
                Platform.runLater(action);
            }
        }
    }
}
