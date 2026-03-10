package in.codefarm.product.service.service;

import in.codefarm.product.service.entity.Product;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductEmbeddingService {

//    private final EmbeddingModel embeddingModel;
//    private final VectorStore vectorStore;
//
//    public ProductEmbeddingService(EmbeddingModel embeddingModel,
//                                   VectorStore vectorStore) {
//        this.embeddingModel = embeddingModel;
//        this.vectorStore = vectorStore;
//    }
//
//    public void indexProduct(Product product) {
//
//        // 1️⃣ Build embedding text
//        String content = product.getTitle() + " " +
//                         product.getDescription();
//
//        // 2️⃣ Generate embedding (mxbai-embed-large → 1024 dims)
//        List<Double> embedding = embeddingModel.embed(content);
//
//        // 3️⃣ Create Spring AI Document
//        Document document = new Document(
//                product.getId().toString(),
//                content,
//                Map.of(
//                        "title", product.getTitle(),
//                        "description", product.getDescription()
//                )
//        );
//
//        // 4️⃣ Store into Elasticsearch vector store
//        vectorStore.add(List.of(document));
//    }
}
