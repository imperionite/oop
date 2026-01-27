package com.motorph.oop.service;

import java.io.*;

/**
 * Abstract base class for CSV-backed services.
 * Centralizes CSV file access and enforces a record-handling template.
 */
public abstract class BaseCsvService {

    /**
     * Loads a CSV file from the application resources.
     */
    protected BufferedReader getReader(String fileName) throws Exception {
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream(fileName);

        if (is == null) {
            throw new FileNotFoundException("CSV file not found: " + fileName);
        }

        return new BufferedReader(new InputStreamReader(is));
    }

    /**
     * Default CSV parsing strategy.
     */
    protected String[] parseLine(String line) {
        return line.split(",");
    }

    /**
     * Hook method for processing a single CSV record.
     */
    protected abstract void handleRecord(String[] data);
}
