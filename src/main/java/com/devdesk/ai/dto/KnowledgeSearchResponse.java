
package com.devdesk.ai.dto;

import java.util.List;

public class KnowledgeSearchResponse {

    private String query;
    private List<KnowledgeResult> results;

    public KnowledgeSearchResponse() {
    }

    public KnowledgeSearchResponse(
            String query,
            List<KnowledgeResult> results) {
        this.query = query;
        this.results = results;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public List<KnowledgeResult> getResults() {
        return results;
    }

    public void setResults(List<KnowledgeResult> results) {
        this.results = results;
    }

    public static class KnowledgeResult {

        private String content;
        private String title;
        private String source;
        private double score;

        public KnowledgeResult() {
        }

        public KnowledgeResult(
                String content,
                String title,
                String source,
                double score) {
            this.content = content;
            this.title = title;
            this.source = source;
            this.score = score;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getSource() {
            return source;
        }

        public void setSource(String source) {
            this.source = source;
        }

        public double getScore() {
            return score;
        }

        public void setScore(double score) {
            this.score = score;
        }
    }
}
