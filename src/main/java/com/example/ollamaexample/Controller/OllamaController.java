package com.example.ollamaexample.Controller;

import com.example.ollamaexample.Service.TranscriberService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.File;
import java.io.IOException;

@RestController
@CrossOrigin(origins = "http://localhost:5500")
public class OllamaController {

    private final ChatClient chatClient;

    public OllamaController(OllamaChatModel chatModel) {
        this.chatClient = ChatClient.create(chatModel);
    }

    @Autowired
    TranscriberService transcriber;

    @GetMapping("/ask")
    public ResponseEntity<String> getAnswer(@RequestBody String question) {
        try {
            String response = chatClient.prompt()
                    .user(question)
                    .call()
                    .content();


            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @PostMapping("/transcribe")
    public ResponseEntity<String> transcribe(@RequestParam("file") MultipartFile file) {
        System.out.println("Server is responding");
        try {
            if (file.isEmpty()) return ResponseEntity.badRequest().body("File is empty");
            String originalFilename = file.getOriginalFilename();
            String inputExtension = getExtension(originalFilename);
            File inputFile = File.createTempFile("audio_input_", "." + inputExtension);
            file.transferTo(inputFile);
            File convertedFile = File.createTempFile("audio_converted_", ".wav");
            boolean converted = convertToWavWithFfmpeg(inputFile, convertedFile);
            if (!converted) return ResponseEntity.status(500).body("Failed to convert using ffmpeg");
            String result = transcriber.transcribeAudio(convertedFile);
            inputFile.delete();
            convertedFile.delete();
            System.out.println(result);
            return ResponseEntity.ok(result);
        } catch (UnsupportedAudioFileException e) {
            return ResponseEntity.status(400).body("Unsupported file: " + e.getMessage());
        } catch (IOException e) {
            return ResponseEntity.status(500).body("IO Error: " + e.getMessage());
        }
    }
    private boolean convertToWavWithFfmpeg(File input, File output) {
        try {
            ProcessBuilder builder = new ProcessBuilder(
                    "ffmpeg", "-y",
                    "-i", input.getAbsolutePath(),
                    "-ac", "1", "-ar", "16000",
                    output.getAbsolutePath()
            );
            builder.redirectErrorStream(true);
            return builder.start().waitFor() == 0;
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return false;
        }
    }

    private String getExtension(String filename) {
        if (filename != null && filename.contains(".")) {
            return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
        }
        return "webm";
    }
}

