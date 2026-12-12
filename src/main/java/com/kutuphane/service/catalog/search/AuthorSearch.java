package com.kutuphane.service.catalog.search;

public final class AuthorSearch implements SearchStrategy {

    @Override
    public String getDisplayName() {
        return "Yazar";
    }

    @Override
    public String getWhereClause() {
        return "author LIKE ?";
    }

    @Override
    public String prepareParameter(String text) {
        return "%" + text + "%";
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
