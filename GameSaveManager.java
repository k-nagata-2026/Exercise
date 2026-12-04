import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;

public class GameSaveManager {

    private static final String DB_URL =
        "jdbc:oracle:thin:@//3.115.96.237:1521/fds1";

    private static final String DB_USER = "Sandip_db";
    private static final String DB_PASSWORD = "badshah_db";

    public static void saveGameData(
        int playerId,
        int playerLevel,
        String slotName,
        int usedPotion,
        int usedSkill,
        int enemyDefeated,
        int usedsafeZone,
        int Gold) {

        DriverManager.setLoginTimeout(5);

        String sql =
            "INSERT INTO SAVESLOT " +
            "(SAVEID, PLAYERID, PLAYERLEVEL, SLOTNAME, " +
            "SAVED_AT, USEDPOTION, USEDSKILL, ENEMYDEFEATED) " +
            "SELECT NVL(MAX(SAVEID), 0) + 1, ?, ?, ?, " +
            "SYSDATE, ?, ?, ? FROM SAVESLOT";

        try (
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, playerId);
            pstmt.setInt(2, playerLevel);
            pstmt.setString(3, slotName);
            pstmt.setInt(4, usedPotion);
            pstmt.setInt(5, usedSkill);
            pstmt.setInt(6, enemyDefeated);

            int result = pstmt.executeUpdate();

            if (result > 0) {
                JOptionPane.showMessageDialog(null, "Game Saved Successfully!");
            } else {
                JOptionPane.showMessageDialog(null, "Game Save Failed!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "DATABASE ERROR:\n" + e.getMessage());
        }
    }

    public static List<Integer> getSaveIdList() {
        List<Integer> idList = new ArrayList<>();
        String sql = "SELECT SAVEID FROM SAVESLOT ORDER BY SAVEID ASC";

        try (
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()
        ) {
            while (rs.next()) {
                idList.add(rs.getInt("SAVEID"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return idList;
    }

    // LOAD GAME ड्रपडाउनमा सुरुदेखिको पूरा विवरण देखाउने मेथड
    public static List<String> getSaveSummaryList() {
        List<String> summaryList = new ArrayList<>();

        String sql = "SELECT SAVEID, PLAYERNAME, PLAYERLEVEL, CURRENTSTAGE, Gold, " +
                     "ENEMYDEFEATED, USEDPOTION, USEDSKILL, USEDSAFEZONE, SLOTNAME " +
                     "FROM SAVESLOT ORDER BY SAVEID ASC";

        try (
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery()
        ) {
            while (rs.next()) {
                int id = rs.getInt("SAVEID");
                String pName = rs.getString("PLAYERNAME");
                if (pName == null || pName.trim().isEmpty()) pName = "Hero";
                int lv = rs.getInt("PLAYERLEVEL");
                int gold = rs.getInt("Gold");
                int kills = rs.getInt("ENEMYDEFEATED");
                int potions = rs.getInt("USEDPOTION");
                int skills = rs.getInt("USEDSKILL");
                int shields = rs.getInt("USEDSAFEZONE");
                String sName = rs.getString("SLOTNAME");

               String starMark = sName.contains("★") || sName.toUpperCase().contains("INFINITY") ? "★ " : "   ";

              String line = String.format(
            "%sID:%d | %s (Lv.%d | %dG) | Kills:%d | Potion:%d | Skill:%d | Shield:%d - [%s]",
           starMark, id, pName, lv, gold, kills, potions, skills, shields, sName
                          );
                summaryList.add(line);  if (sName == null) sName = "";

              
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return summaryList;
    }

    public static class SaveData {
        public int playerId;
        public int playerLevel;
        public String slotName;
        public int usedPotion;
        public int usedSkill;
        public int enemyDefeated;
        public int usedsafeZone;
        public int Gold;

        public String playerName;
        public int playerHp;
        public int playerMaxHp;
        public int playerAtk;
        public int playerDef;
        public int playerSpeed;

        public int currentStage;

        public String enemyName;
        public int enemyHp;
        public int enemyMaxHp;
    }

    public static SaveData loadGameDataById(int targetId) {
        String sql =
            "SELECT SAVEID, PLAYERID, PLAYERLEVEL, SLOTNAME, " +
            "USEDPOTION, USEDSKILL, ENEMYDEFEATED, USEDSAFEZONE, Gold, " +
            "PLAYERNAME, PLAYERHP, PLAYERMAXHP, PLAYERATK, " +
            "PLAYERDEF, PLAYERSPEED, CURRENTSTAGE, " +
            "ENEMYNAME, ENEMYHP, ENEMYMAXHP " +
            "FROM SAVESLOT WHERE SAVEID = ?";

        try (
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, targetId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    SaveData data = new SaveData();

                    data.playerId = rs.getInt("PLAYERID");
                    data.playerLevel = rs.getInt("PLAYERLEVEL");
                    data.slotName = rs.getString("SLOTNAME");

                    data.usedPotion = rs.getInt("USEDPOTION");
                    data.usedSkill = rs.getInt("USEDSKILL");
                    data.usedsafeZone = rs.getInt("USEDSAFEZONE");
                    data.Gold = rs.getInt("Gold");
                    data.enemyDefeated = rs.getInt("ENEMYDEFEATED");

                    data.playerName = rs.getString("PLAYERNAME");
                    data.playerHp = rs.getInt("PLAYERHP");
                    data.playerMaxHp = rs.getInt("PLAYERMAXHP");
                    data.playerAtk = rs.getInt("PLAYERATK");
                    data.playerDef = rs.getInt("PLAYERDEF");
                    data.playerSpeed = rs.getInt("PLAYERSPEED");

                    data.currentStage = rs.getInt("CURRENTSTAGE");

                    data.enemyName = rs.getString("ENEMYNAME");
                    data.enemyHp = rs.getInt("ENEMYHP");
                    data.enemyMaxHp = rs.getInt("ENEMYMAXHP");

                    return data;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public static void saveFullGameData(
        int playerId,
        String slotName,
        Player player,
        Enemy enemy,
        int currentStage,
        int usedPotion,
        int usedSkill,
        int enemyDefeated,
        int usedsafeZone,
        int Gold) {

        String sql =
            "INSERT INTO SAVESLOT (" +
            "SAVEID, PLAYERID, PLAYERLEVEL, SLOTNAME, SAVED_AT, " +
            "USEDPOTION, USEDSKILL, ENEMYDEFEATED, " +
            "PLAYERNAME, PLAYERHP, PLAYERMAXHP, PLAYERATK, " +
            "PLAYERDEF, PLAYERSPEED, CURRENTSTAGE, " +
            "ENEMYNAME, ENEMYHP, ENEMYMAXHP, USEDSAFEZONE, Gold) " +
            "SELECT NVL(MAX(SAVEID), 0) + 1, ?, ?, ?, SYSDATE, " +
            "?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ? FROM SAVESLOT";

        try (
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, playerId);
            pstmt.setInt(2, player.getLevel());
            pstmt.setString(3, slotName);
            pstmt.setInt(4, usedPotion);
            pstmt.setInt(5, usedSkill);
            pstmt.setInt(6, enemyDefeated);

            pstmt.setString(7, player.getName());
            pstmt.setInt(8, player.getHp());
            pstmt.setInt(9, player.getMaxHp());
            pstmt.setInt(10, player.getAtk());
            pstmt.setInt(11, player.getDeff());
            pstmt.setInt(12, player.getSpeed());

            pstmt.setInt(13, currentStage);

            pstmt.setString(14, enemy.getName());
            pstmt.setInt(15, enemy.getHp());
            pstmt.setInt(16, enemy.getMaxHp());
            pstmt.setInt(17, usedsafeZone);
            pstmt.setInt(18, Gold);

            int result = pstmt.executeUpdate();

            if (result > 0) {
                JOptionPane.showMessageDialog(null, "Game Saved Successfully!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Save Failed: " + e.getMessage());
        }
    }

    public static boolean deleteSaveById(int id) {
        String sql = "DELETE FROM SAVESLOT WHERE SAVEID = ?";

        try (
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            PreparedStatement pstmt = conn.prepareStatement(sql)
        ) {
            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Delete Failed: " + e.getMessage());
            return false;
        }
    }
}