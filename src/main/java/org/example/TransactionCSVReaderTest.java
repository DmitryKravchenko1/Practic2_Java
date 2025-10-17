package org.example;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class TransactionCSVReaderTest {
    @Test
    public void testReadTransactions() throws IOException {
        Path tempFile = Files.createTempFile("testTransactions", ".csv");
        String csvContent = "20-03-2025,200,Shop";
        Files.write(tempFile, csvContent.getBytes("UTF-8"));

        Transaction t = TransactionCSVReader.readTransactions(tempFile.toUri().toString()).getFirst();

        Assertions.assertEquals("20-03-2025", t.getDate());
        Assertions.assertEquals(200.0, t.getAmount());
        Assertions.assertEquals("Shop", t.getDescription());
    }
}
