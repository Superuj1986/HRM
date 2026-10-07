package com.hrm.lucene;

import org.apache.lucene.document.Document;

public interface DocumentMapper<T> {
    String indexName();
    Document toDocument(T entity);
    T fromDocument(Document doc);
    String[] defaultSearchFields();
}
