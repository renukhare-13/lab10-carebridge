package com.carebridge.ui.common;

/** A page that can reload its data from the database. */
public interface Refreshable {
    void refresh() throws Exception;
}
