package com.travel.agent.rag;

import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Data
@Component
public class TextSplitter {

    private int chunkSize = 500;
    private int chunkOverlap = 50;

    public List<TextChunk> split(String text) {
        List<TextChunk> chunks = new ArrayList<>();

        if (text == null || text.isBlank()) {
            return chunks;
        }

        String[] paragraphs = text.split("\n\n");
        StringBuilder currentChunk = new StringBuilder();
        int chunkIndex = 0;

        for (String paragraph : paragraphs) {
            if (currentChunk.length() + paragraph.length() > chunkSize && currentChunk.length() > 0) {
                chunks.add(new TextChunk(chunkIndex++, currentChunk.toString().trim()));

                String overlap = getOverlapText(currentChunk.toString());
                currentChunk = new StringBuilder(overlap).append("\n\n").append(paragraph);
            } else {
                if (currentChunk.length() > 0) {
                    currentChunk.append("\n\n");
                }
                currentChunk.append(paragraph);
            }
        }

        if (currentChunk.length() > 0) {
            chunks.add(new TextChunk(chunkIndex, currentChunk.toString().trim()));
        }

        return chunks;
    }

    private String getOverlapText(String text) {
        if (chunkOverlap <= 0 || text.length() <= chunkOverlap) {
            return "";
        }
        return text.substring(text.length() - chunkOverlap);
    }

    @Data
    public static class TextChunk {
        private final int index;
        private final String text;

        public TextChunk(int index, String text) {
            this.index = index;
            this.text = text;
        }
    }
}
