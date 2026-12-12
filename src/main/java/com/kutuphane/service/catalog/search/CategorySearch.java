package com.kutuphane.service.catalog.search;

public final class CategorySearch implements SearchStrategy {

    @Override
    public String getDisplayName() {
        return "Kategori";
    }

    @Override
    public String getWhereClause() {
        return "category = ?";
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
