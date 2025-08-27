package com.example.ollamaexample.Service;

import org.springframework.stereotype.Service;
import org.vosk.Model;
import org.vosk.Recognizer;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.File;
import java.io.IOException;

@Service
public class TranscriberService {

    private final Model model;


    public TranscriberService() throws IOException {
        String modelPath = System.getenv("VOSK_MODEL_PATH");
        if (modelPath == null || modelPath.isEmpty()) {
            throw new IllegalStateException("VOSK_MODEL_PATH environment variable is not set!");
        }
        this.model = new Model(modelPath);
    }

    public String transcribeAudio(File audioFile) throws IOException, UnsupportedAudioFileException {
        Recognizer recognizer = new Recognizer(model, 16000);
        AudioInputStream audioInputStream = AudioSystem.getAudioInputStream(audioFile);
        byte[] buffer = new byte[4096];
        int bytesRead;

        while ((bytesRead = audioInputStream.read(buffer)) >= 0) {
            recognizer.acceptWaveForm(buffer, bytesRead);
        }

        return recognizer.getFinalResult();
    }
}
