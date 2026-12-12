package com.kutuphane.service.catalog.search;

import java.util.Objects;

/** Holds the selected search strategy and delegates search preparation to it. */
public final class BookSearchContext {

    private SearchStrategy strategy;

    public BookSearchContext(SearchStrategy strategy) {
        setStrategy(strategy);
    }

    public SearchStrategy getStrategy() {
        return strategy;
    }

    public void setStrategy(SearchStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy, "strategy");
    }

    public String getWhereClause() {
        return strategy.getWhereClause();
    }

    /** Returns the value to bind to the selected strategy's SQL placeholder. */
    public String search(String text) {
        return strategy.prepareParameter(text);
    }
}
