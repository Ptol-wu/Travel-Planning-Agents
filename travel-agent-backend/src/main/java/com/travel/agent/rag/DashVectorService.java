package com.travel.agent.rag;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;
import dev.langchain4j.store.embedding.EmbeddingStore;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class DashVectorService {

    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;
    private final DocumentLoader documentLoader;
    private final TextSplitter textSplitter;

    @Value("${rag.max-results:5}")
    private int maxResults;

    @Value("${rag.min-score:0.7}")
    private double minScore;

    public DashVectorService(EmbeddingModel embeddingModel,
                             EmbeddingStore<TextSegment> embeddingStore,
                             DocumentLoader documentLoader,
                             TextSplitter textSplitter) {
        this.embeddingModel = embeddingModel;
        this.embeddingStore = embeddingStore;
        this.documentLoader = documentLoader;
        this.textSplitter = textSplitter;
    }

    @PostConstruct
    public void initializeKnowledgeBase() {
        log.info("开始初始化知识库...");
        List<String> documents = documentLoader.loadKnowledgeBase();

        int totalChunks = 0;
        for (String document : documents) {
            List<TextSplitter.TextChunk> chunks = textSplitter.split(document);
            for (TextSplitter.TextChunk chunk : chunks) {
                TextSegment segment = TextSegment.from(chunk.getText());
                embeddingStore.add(embeddingModel.embed(segment.text()).content(), segment);
                totalChunks++;
            }
        }

        log.info("知识库初始化完成，共加载 {} 个文本块", totalChunks);
    }

    public String search(String query) {
        log.info("执行RAG检索: {}", query);

        EmbeddingSearchResult<TextSegment> result = embeddingStore.search(
                EmbeddingSearchRequest.builder()
                        .queryEmbedding(embeddingModel.embed(query).content())
                        .maxResults(maxResults)
                        .minScore(minScore)
                        .build()
        );

        if (result.matches().isEmpty()) {
            log.warn("未找到相关内容");
            return "暂无该目的地的详细信息。";
        }

        StringBuilder context = new StringBuilder();
        context.append("【以下是关于'").append(query).append("'的参考资料】\n\n");

        for (EmbeddingMatch<TextSegment> match : result.matches()) {
            context.append(match.embedded().text()).append("\n\n");
        }

        String resultStr = context.toString();
        log.info("RAG检索完成，返回 {} 个结果", result.matches().size());
        return resultStr;
    }
}
