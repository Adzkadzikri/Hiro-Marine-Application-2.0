package utils;

import java.io.IOException;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public class SceneUtils {
    public static void changeScene(Node node, String fxmlPath) {
        try {
            Parent root = FXMLLoader.load(SceneUtils.class.getResource(fxmlPath));
            Stage stage = (Stage) node.getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.show();
        } catch (IOException e) {
            AlertUtils.showError("Error", "Gagal memuat halaman: " + e.getMessage());
        }
    }

    public static void switchWithAnimation(Node node, String fxmlPath, boolean slideFromRight) {
        try {
            Scene scene = node.getScene();
            if (scene == null) {
                changeScene(node, fxmlPath);
                return;
            }

            Parent oldRoot = scene.getRoot();
            Parent newRoot = FXMLLoader.load(SceneUtils.class.getResource(fxmlPath));

            double width = scene.getWidth() > 0 ? scene.getWidth() : 1000.0;
            double inStartOffset = slideFromRight ? width * 0.14 : -width * 0.14;
            double outEndOffset = slideFromRight ? -width * 0.08 : width * 0.08;

            newRoot.setOpacity(0.0);
            newRoot.setTranslateX(inStartOffset);

            StackPane transitionContainer = new StackPane();
            transitionContainer.setMouseTransparent(true);
            transitionContainer.setStyle("-fx-background-color: #FFFFFF;");

            scene.setRoot(transitionContainer);
            transitionContainer.getChildren().addAll(oldRoot, newRoot);

            Duration duration = Duration.millis(320);

            FadeTransition fadeOut = new FadeTransition(duration, oldRoot);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setInterpolator(Interpolator.EASE_BOTH);

            TranslateTransition slideOut = new TranslateTransition(duration, oldRoot);
            slideOut.setFromX(0.0);
            slideOut.setToX(outEndOffset);
            slideOut.setInterpolator(Interpolator.EASE_BOTH);

            FadeTransition fadeIn = new FadeTransition(duration, newRoot);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.setInterpolator(Interpolator.EASE_OUT);

            TranslateTransition slideIn = new TranslateTransition(duration, newRoot);
            slideIn.setFromX(inStartOffset);
            slideIn.setToX(0.0);
            slideIn.setInterpolator(Interpolator.EASE_OUT);

            ParallelTransition transition = new ParallelTransition(fadeOut, slideOut, fadeIn, slideIn);
            transition.setOnFinished(event -> {
                transitionContainer.getChildren().clear();
                newRoot.setTranslateX(0.0);
                newRoot.setOpacity(1.0);
                scene.setRoot(newRoot);
            });
            transition.play();
        } catch (IOException e) {
            AlertUtils.showError("Error", "Gagal memuat halaman: " + e.getMessage());
        }
    }
}
