package controllers;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

import dao.ChallengeDAO;
import dao.UserProfileDAO;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import models.Challenge;
import models.User;
import models.UserProfile;
import utils.AlertUtils;
import utils.DatabaseConnection;

public class UserProfileController {
    @FXML private Label usernameLabel;
    @FXML private Label totalPointsLabel;
    @FXML private Label joinDateLabel;
    @FXML private TextField nicknameField;
    @FXML private TextField ageField;
    @FXML private TextField emailField;
    @FXML private TextField instagramField;
    @FXML private TextField twitterField;
    @FXML private TextArea bioField;
    @FXML private ComboBox<String> genderComboBox;
    @FXML private VBox completedChallengesContainer;
    @FXML private ImageView profileImageView;
    @FXML private SVGPath defaultAvatarIcon;
    @FXML private Button removePhotoButton;

    private User currentUser;
    private byte[] currentProfileImage;
    private UserProfileDAO profileDAO = new UserProfileDAO();
    private ChallengeDAO challengeDAO = new ChallengeDAO();
    private MainController mainController;

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    public static void applySquareCrop(ImageView imageView, Image image) {
        if (image == null || image.getWidth() <= 0 || image.getHeight() <= 0) {
            imageView.setViewport(null);
            return;
        }
        double side = Math.min(image.getWidth(), image.getHeight());
        double x = (image.getWidth() - side) / 2.0;
        double y = (image.getHeight() - side) / 2.0;
        imageView.setViewport(new Rectangle2D(x, y, side, side));
        imageView.setImage(image);
    }

    private void renderAvatar(byte[] imageBytes) {
        if (profileImageView == null || defaultAvatarIcon == null) return;

        if (imageBytes != null && imageBytes.length > 0) {
            Image img = new Image(new ByteArrayInputStream(imageBytes));
            if (!img.isError()) {
                applySquareCrop(profileImageView, img);
                profileImageView.setVisible(true);
                defaultAvatarIcon.setVisible(false);
                if (removePhotoButton != null) {
                    removePhotoButton.setVisible(true);
                    removePhotoButton.setManaged(true);
                }
                return;
            }
        }
        profileImageView.setImage(null);
        profileImageView.setVisible(false);
        defaultAvatarIcon.setVisible(true);
        if (removePhotoButton != null) {
            removePhotoButton.setVisible(false);
            removePhotoButton.setManaged(false);
        }
    }

    public void setUser(User user) {
        if (user == null) {
            AlertUtils.showError("Error", "Cannot load profile: User is null");
            return;
        }

        genderComboBox.setItems(FXCollections.observableArrayList(
                "Laki-laki",
                "Perempuan"
        ));

        this.currentUser = user;
        usernameLabel.setText("Username: " + user.getName());
        totalPointsLabel.setText("Total Poin: " + user.getTotalPoints());

        LocalDateTime joinDate = user.getJoinDate();
        if (joinDate != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy");
            String formattedDate = joinDate.format(formatter);

            long days = ChronoUnit.DAYS.between(joinDate, LocalDateTime.now());
            String duration;
            if (days == 0) {
                duration = "Hari ini";
            } else if (days < 30) {
                duration = days + " hari";
            } else if (days < 365) {
                long months = days / 30;
                duration = months + " bulan";
            } else {
                long years = days / 365;
                duration = years + " tahun";
            }

            joinDateLabel.setText("Bergabung sejak " + formattedDate + " (" + duration + ")");
        }

        loadUserProfile();
        loadCompletedChallenges();
    }

    private void loadUserProfile() {
        if (currentUser == null) {
            AlertUtils.showError("Error", "Cannot load profile: No user set");
            return;
        }

        try {
            UserProfile profile = profileDAO.getUserProfile(currentUser.getId());
            if (profile != null) {
                currentProfileImage = profile.getProfileImage();
                Platform.runLater(() -> {
                    nicknameField.setText(profile.getNickname());
                    genderComboBox.setValue(profile.getGender() != null ? profile.getGender() : "Laki-laki");
                    ageField.setText(String.valueOf(profile.getAge()));
                    emailField.setText(profile.getEmail());
                    instagramField.setText(profile.getInstagram());
                    twitterField.setText(profile.getTwitter());
                    bioField.setText(profile.getBio());
                    renderAvatar(currentProfileImage);
                });
            } else {
                currentProfileImage = null;
                Platform.runLater(() -> {
                    nicknameField.setText(currentUser.getName());
                    genderComboBox.setValue("Laki-laki");
                    ageField.setText("0");
                    emailField.setText("");
                    instagramField.setText("");
                    twitterField.setText("");
                    bioField.setText("");
                    renderAvatar(null);
                });
            }
        } catch (Exception e) {
            System.err.println("Error loading profile: " + e.getMessage());
            e.printStackTrace();
            AlertUtils.showError("Error", "Failed to load user profile: " + e.getMessage());
        }
    }

    @FXML
    private void changeProfilePicture() {
        if (currentUser == null) return;

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Pilih Foto Profil");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Gambar (PNG, JPG, JPEG)", "*.png", "*.jpg", "*.jpeg")
        );

        Stage stage = (Stage) usernameLabel.getScene().getWindow();
        File selected = chooser.showOpenDialog(stage);
        if (selected == null) return;

        try {
            if (selected.length() > 5L * 1024L * 1024L) {
                AlertUtils.showError("Ukuran Terlalu Besar", "Ukuran foto maksimal 5 MB.");
                return;
            }
            byte[] imageBytes = Files.readAllBytes(selected.toPath());
            Image testImg = new Image(new ByteArrayInputStream(imageBytes));
            if (testImg.isError()) {
                AlertUtils.showError("File Tidak Valid", "Gambar tidak dapat dibaca.");
                return;
            }

            profileDAO.updateProfileImage(currentUser.getId(), imageBytes);
            currentProfileImage = imageBytes;
            renderAvatar(currentProfileImage);

            if (mainController != null) {
                mainController.refreshProfileAvatar();
            }
            AlertUtils.showInfo("Berhasil", "Foto profil berhasil diperbarui!");
        } catch (Exception e) {
            AlertUtils.showError("Error", "Gagal mengganti foto profil: " + e.getMessage());
        }
    }

    @FXML
    private void removeProfilePicture() {
        if (currentUser == null) return;
        try {
            profileDAO.updateProfileImage(currentUser.getId(), null);
            currentProfileImage = null;
            renderAvatar(null);

            if (mainController != null) {
                mainController.refreshProfileAvatar();
            }
            AlertUtils.showInfo("Berhasil", "Foto profil dihapus dan kembali ke avatar default.");
        } catch (Exception e) {
            AlertUtils.showError("Error", "Gagal menghapus foto profil: " + e.getMessage());
        }
    }

    private void loadCompletedChallenges() {
        try {
            List<Challenge> completedChallenges = challengeDAO.getCompletedChallenges(currentUser.getId());
            completedChallengesContainer.getChildren().clear();

            if (completedChallenges.isEmpty()) {
                Label emptyLabel = new Label("Belum ada challenge yang diselesaikan");
                emptyLabel.setStyle("-fx-text-fill: #94A3B8; -fx-font-style: italic;");
                completedChallengesContainer.getChildren().add(emptyLabel);
                return;
            }

            for (Challenge challenge : completedChallenges) {
                VBox card = new VBox(10);
                card.setStyle(
                        "-fx-background-color: #081826; -fx-border-color: #1E3A52; -fx-border-radius: 12;" +
                                "-fx-padding: 15;" +
                                "-fx-background-radius: 12;"
                );

                Label titleLabel = new Label(challenge.getTitle());
                titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #F8FAFC;");

                Label pointsLabel = new Label("+" + challenge.getPoints() + " poin diperoleh");
                pointsLabel.setStyle("-fx-text-fill: #6EE7B7; -fx-font-weight: bold;");

                Label dateLabel = new Label("Selesai pada: " + challenge.getStartDate());
                dateLabel.setStyle("-fx-text-fill: #94A3B8;");

                Label descLabel = new Label(challenge.getDescription());
                descLabel.setStyle("-fx-text-fill: #CBD5E1;");
                descLabel.setWrapText(true);

                card.getChildren().addAll(titleLabel, pointsLabel, dateLabel, descLabel);
                completedChallengesContainer.getChildren().add(card);
            }
        } catch (Exception e) {
            AlertUtils.showError("Error", "Gagal memuat completed challenges: " + e.getMessage());
        }
    }

    @FXML
    private void saveChanges() {
        try {
            String updateNameQuery = "UPDATE users SET name = ? WHERE id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(updateNameQuery)) {
                stmt.setString(1, nicknameField.getText());
                stmt.setInt(2, currentUser.getId());
                stmt.executeUpdate();
            }

            UserProfile profile = new UserProfile(
                    currentUser.getId(),
                    currentUser.getUsername(),
                    nicknameField.getText(),
                    genderComboBox.getValue(),
                    Integer.parseInt(ageField.getText()),
                    emailField.getText(),
                    instagramField.getText(),
                    twitterField.getText(),
                    bioField.getText(),
                    currentProfileImage
            );

            profileDAO.saveUserProfile(profile);

            if (mainController != null) {
                mainController.updateUsername(nicknameField.getText());
                mainController.refreshProfileAvatar();
            }

            currentUser.setName(nicknameField.getText());

            AlertUtils.showInfo("Success", "Profil berhasil diupdate!");
        } catch (NumberFormatException e) {
            AlertUtils.showError("Error", "Usia harus berupa angka!");
        } catch (Exception e) {
            AlertUtils.showError("Error", "Gagal menyimpan profil: " + e.getMessage());
        }
    }

    @FXML
    private void logout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Scene loginScene = new Scene(loader.load());

            Stage currentStage = (Stage) nicknameField.getScene().getWindow();
            Stage mainStage = (Stage) mainController.getContentPane().getScene().getWindow();

            mainStage.setScene(loginScene);
            currentStage.close();
        } catch (IOException e) {
            AlertUtils.showError("Error", "Failed to logout: " + e.getMessage());
        }
    }
}
