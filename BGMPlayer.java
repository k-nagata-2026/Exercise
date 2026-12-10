import java.io.File;
import javax.sound.sampled.*;

public class BGMPlayer {
    private static Clip clip;
    private static boolean isPlaying = false;

    // लबी म्युजिक सुरु गर्ने (पहिले नै बजिरहेको छ भने दोहोर्‍याएर सुरु गर्दैन)
    public static void playLobbyMusic(String filePath) {
        if (isPlaying && clip != null && clip.isRunning()) {
            return;
        }
        try {
            stopMusic();
            File audioFile = new File(filePath);
            if (!audioFile.exists()) {
                System.out.println("Music file not found: " + filePath);
                return;
            }
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(audioFile);
            clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.loop(Clip.LOOP_CONTINUOUSLY); // निरन्तर बजिरहने (Loop)
            clip.start();
            isPlaying = true;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // लडाइँ (BattleGame) मा पस्दा म्युजिक रोक्ने
    public static void stopMusic() {
        if (clip != null) {
            clip.stop();
            clip.close();
            clip = null;
        }
        isPlaying = false;
    }
}