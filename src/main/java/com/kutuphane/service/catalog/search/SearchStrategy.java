package com.kutuphane.service.catalog.search;

/** Defines a book search field and how its bound SQL parameter is prepared. */
public interface SearchStrategy {

    String getDisplayName();

    String getWhereClause();

    String prepareParameter(String text);
}
