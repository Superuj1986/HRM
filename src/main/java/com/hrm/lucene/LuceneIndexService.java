package com.hrm.lucene;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.*;
import org.apache.lucene.queryparser.classic.MultiFieldQueryParser;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.*;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.*;

@Service
public class LuceneIndexService {
    private final Analyzer analyzer = new StandardAnalyzer();
    private final String basePath;
    private final List<DocumentMapper<?>> mappers;

    private final Map<String, DocumentMapper<?>> mapperRegistry = new HashMap<>();
    private final Map<String, IndexWriter> writers = new HashMap<>();
    private final Map<String, Directory> directories = new HashMap<>();

    public LuceneIndexService(
            @Value("${lucene.index.basepath:./lucene-index}") String basePath,
            List<DocumentMapper<?>> mappers
    ) {
        this.basePath = basePath;
        this.mappers = mappers;
    }

    @PostConstruct
    public void init() throws IOException {
        for (DocumentMapper<?> mapper : mappers) {
            registerMapper(mapper);
        }
    }

    private void registerMapper(DocumentMapper<?> mapper) throws IOException {
        String indexName = mapper.indexName();
        Directory dir = FSDirectory.open(Paths.get(basePath, indexName));
        IndexWriterConfig config = new IndexWriterConfig(analyzer);
        IndexWriter writer = new IndexWriter(dir, config);

        mapperRegistry.put(indexName, mapper);
        writers.put(indexName, writer);
        directories.put(indexName, dir);
    }

    public <T> void index(String indexName, T entity) throws IOException {
        @SuppressWarnings("unchecked")
        DocumentMapper<T> mapper = (DocumentMapper<T>) mapperRegistry.get(indexName);
        if (mapper == null) throw new IllegalArgumentException("No mapper registered for index " + indexName);

        Document doc = mapper.toDocument(entity);

        for (IndexableField field : new ArrayList<>(doc.getFields())) {
            if (field instanceof org.apache.lucene.document.TextField && field.stringValue() != null) {
                String fieldName = field.name();
                String normalized = VietnameseNormalizer.normalize(field.stringValue());

                doc.removeFields(fieldName);

                doc.add(new org.apache.lucene.document.TextField(
                        fieldName + "_normalized",
                        normalized,
                        org.apache.lucene.document.Field.Store.NO
                ));
            }
        }

        IndexWriter writer = writers.get(indexName);
        writer.updateDocument(new Term("id", doc.get("id")), doc);
        writer.commit();
    }

    public <T> void indexBatch(String indexName, List<T> entities) throws IOException {
        @SuppressWarnings("unchecked")
        DocumentMapper<T> mapper = (DocumentMapper<T>) mapperRegistry.get(indexName);
        if (mapper == null) throw new IllegalArgumentException("No mapper registered for index " + indexName);

        IndexWriter writer = writers.get(indexName);

        for (T entity : entities) {
            Document doc = mapper.toDocument(entity);

            for (IndexableField field : new ArrayList<>(doc.getFields())) {
                if (field instanceof org.apache.lucene.document.TextField && field.stringValue() != null) {
                    String fieldName = field.name();
                    String normalized = VietnameseNormalizer.normalize(field.stringValue());

                    doc.removeFields(fieldName);
                    doc.add(new org.apache.lucene.document.TextField(
                            fieldName + "_normalized",
                            normalized,
                            org.apache.lucene.document.Field.Store.NO
                    ));
                }
            }

            writer.updateDocument(new Term("id", doc.get("id")), doc);
        }

        writer.commit();
    }

    public void delete(String indexName, String id) throws IOException {
        IndexWriter writer = writers.get(indexName);
        if (writer != null) {
            writer.deleteDocuments(new Term("id", id));
            writer.commit();
        }
    }

    public void deleteAll(String indexName) throws IOException {
        IndexWriter writer = writers.get(indexName);
        if (writer != null) {
            writer.deleteAll();
            writer.commit();
        }
    }

    public <T> List<T> search(String indexName, String queryText, String[] fields, int limit) throws Exception {
        @SuppressWarnings("unchecked")
        DocumentMapper<T> mapper = (DocumentMapper<T>) mapperRegistry.get(indexName);
        if (mapper == null) throw new IllegalArgumentException("No mapper registered for index " + indexName);

        Directory dir = directories.get(indexName);
        String normalizedQuery = VietnameseNormalizer.normalize(queryText);

        String[] searchFields;
        if (fields != null && fields.length > 0) {
            searchFields = Arrays.stream(fields)
                    .map(f -> f + "_normalized")
                    .toArray(String[]::new);
        } else {
            searchFields = Arrays.stream(mapper.defaultSearchFields())
                    .map(f -> f + "_normalized")
                    .toArray(String[]::new);
        }

        try (DirectoryReader reader = DirectoryReader.open(dir)) {
            IndexSearcher searcher = new IndexSearcher(reader);
            MultiFieldQueryParser parser = new MultiFieldQueryParser(searchFields, analyzer);
            Query query = parser.parse(normalizedQuery);

            TopDocs topDocs = searcher.search(query, limit);
            List<T> results = new ArrayList<>();
            for (ScoreDoc sd : topDocs.scoreDocs) {
                Document doc = searcher.doc(sd.doc);
                results.add(mapper.fromDocument(doc));
            }
            return results;
        }
    }

    @PreDestroy
    public void closeAll() throws IOException {
        for (IndexWriter writer : writers.values()) {
            writer.close();
        }
        for (Directory dir : directories.values()) {
            dir.close();
        }
    }
}