package com.kutuphane.service.catalog.search;

public final class IsbnSearch implements SearchStrategy {

    @Override
    public String getDisplayName() {
        return "ISBN";
    }

    @Override
    public String getWhereClause() {
        return "isbn = ?";
    }

    @Override
    public String prepareParameter(String text) {
        return text;
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
