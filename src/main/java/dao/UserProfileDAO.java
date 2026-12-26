package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import models.UserProfile;

public class UserProfileDAO extends BaseDAO {

    public UserProfile getUserProfile(int userId) throws SQLException {
        String query = "SELECT p.*, u.name as username FROM user_profiles p " +
                "JOIN users u ON p.user_id = u.id " +
                "WHERE p.user_id = ?";
        try (Connection con = getConnection();
             PreparedStatement stmt = con.prepareStatement(query)) {

            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new UserProfile(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("nickname"),
                            rs.getString("gender"),
                            rs.getInt("age"),
                            rs.getString("email"),
                            rs.getString("instagram"),
                            rs.getString("twitter"),
                            rs.getString("bio"),
                            rs.getBytes("profile_image")
                    );
                }
            }
        }
        return null;
    }

    public byte[] getProfileImage(int userId) {
        String query = "SELECT profile_image FROM user_profiles WHERE user_id = ?";
        try (Connection con = getConnection();
             PreparedStatement stmt = con.prepareStatement(query)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBytes("profile_image");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading profile image: " + e.getMessage());
        }
        return null;
    }

    public void updateProfileImage(int userId, byte[] imageData) throws SQLException {
        String upsertQuery = "INSERT INTO user_profiles (user_id, profile_image) VALUES (?, ?) " +
                "ON DUPLICATE KEY UPDATE profile_image = VALUES(profile_image)";
        try (Connection con = getConnection();
             PreparedStatement stmt = con.prepareStatement(upsertQuery)) {
            stmt.setInt(1, userId);
            if (imageData != null && imageData.length > 0) {
                stmt.setBytes(2, imageData);
            } else {
                stmt.setNull(2, Types.LONGVARBINARY);
            }
            stmt.executeUpdate();
        }
    }

    public void saveUserProfile(UserProfile profile) throws SQLException {
        String upsertQuery = "INSERT INTO user_profiles (user_id, nickname, gender, age, email, instagram, twitter, bio, profile_image) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "nickname = VALUES(nickname), " +
                "gender = VALUES(gender), " +
                "age = VALUES(age), " +
                "email = VALUES(email), " +
                "instagram = VALUES(instagram), " +
                "twitter = VALUES(twitter), " +
                "bio = VALUES(bio), " +
                "profile_image = VALUES(profile_image)";

        try (Connection con = getConnection();
             PreparedStatement stmt = con.prepareStatement(upsertQuery)) {

            stmt.setInt(1, profile.getUserId());
            stmt.setString(2, profile.getNickname());
            stmt.setString(3, profile.getGender());
            stmt.setInt(4, profile.getAge());
            stmt.setString(5, profile.getEmail());
            stmt.setString(6, profile.getInstagram());
            stmt.setString(7, profile.getTwitter());
            stmt.setString(8, profile.getBio());
            if (profile.getProfileImage() != null && profile.getProfileImage().length > 0) {
                stmt.setBytes(9, profile.getProfileImage());
            } else {
                stmt.setNull(9, Types.LONGVARBINARY);
            }

            stmt.executeUpdate();
        }
    }
}
