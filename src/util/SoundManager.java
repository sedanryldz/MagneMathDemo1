package util;

import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;
import java.io.File;

public class SoundManager {
    private Clip warningClip;
    private boolean isPlaying = false;

    public SoundManager(String filePath) {
        try {
            File audioFile = new File(filePath);
            if (audioFile.exists()) {
                AudioInputStream rawStream = AudioSystem.getAudioInputStream(audioFile);
                AudioFormat baseFormat = rawStream.getFormat();
                // 24-bit veya farklı PCM formatlarını Java'nın desteklediği 16-bit PCM'e dönüştür
                AudioFormat decodedFormat = new AudioFormat(
                        AudioFormat.Encoding.PCM_SIGNED,
                        baseFormat.getSampleRate(),
                        16,
                        baseFormat.getChannels(),
                        baseFormat.getChannels() * 2,
                        baseFormat.getSampleRate(),
                        false
                );
                AudioInputStream convertedStream = AudioSystem.getAudioInputStream(decodedFormat, rawStream);
                warningClip = AudioSystem.getClip();
                warningClip.open(convertedStream);
            } else {
                warningClip = createSyntheticAlarmClip();
            }
        } catch (Exception e) {
            // Dosya formatı desteklenmiyorsa (örneğin MP3'ten ismi değiştirilmişse) otomatik sentetik alarma geç
            warningClip = createSyntheticAlarmClip();
        }
    }

    private Clip createSyntheticAlarmClip() {
        try {
            float sampleRate = 44100f;
            int totalSamples = (int) (sampleRate * 0.6); // 0.6 saniyelik gerilim döngüsü
            byte[] buf = new byte[totalSamples * 2];

            for (int i = 0; i < totalSamples; i++) {
                double t = i / sampleRate;
                double sample = 0;

                // 0.00 - 0.10 sn arası: Yüksek tonlu uyarı bipi (880 Hz)
                if (t < 0.10) {
                    double env = Math.sin(Math.PI * (t / 0.10));
                    sample = Math.sin(2.0 * Math.PI * 880.0 * t) * env * 0.45;
                }
                // 0.25 - 0.35 sn arası: İkinci kısa nabız sesi (660 Hz)
                else if (t >= 0.25 && t < 0.35) {
                    double env = Math.sin(Math.PI * ((t - 0.25) / 0.10));
                    sample = Math.sin(2.0 * Math.PI * 660.0 * t) * env * 0.35;
                }

                short val = (short) (sample * Short.MAX_VALUE);
                buf[i * 2] = (byte) (val & 0xFF);
                buf[i * 2 + 1] = (byte) ((val >> 8) & 0xFF);
            }

            AudioFormat format = new AudioFormat(sampleRate, 16, 1, true, false);
            ByteArrayInputStream bais = new ByteArrayInputStream(buf);
            AudioInputStream ais = new AudioInputStream(bais, format, totalSamples);
            Clip clip = AudioSystem.getClip();
            clip.open(ais);
            return clip;
        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public void startWarningLoop() {
        if (warningClip != null && !isPlaying) {
            warningClip.setFramePosition(0);
            warningClip.loop(Clip.LOOP_CONTINUOUSLY);
            warningClip.start();
            isPlaying = true;
        }
    }

    public void stopWarningLoop() {
        if (warningClip != null && isPlaying) {
            warningClip.stop();
            isPlaying = false;
        }
    }
}
