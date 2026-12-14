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
        // Kitaplar ISBN'i tiresiz kaydedilir; "978-605-..." ya da boşluklu yazım da bulunabilsin.
        return text.replaceAll("[\\s-]", "");
    }

    @Override
    public String toString() {
        return getDisplayName();
    }
}
