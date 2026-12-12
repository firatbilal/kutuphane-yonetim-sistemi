package com.kutuphane.service.catalog.search;

public final class TitleSearch implements SearchStrategy {

    @Override
    public String getDisplayName() {
        return "Başlık";
    }

    @Override
    public String getWhereClause() {
        return "title LIKE ?";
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
