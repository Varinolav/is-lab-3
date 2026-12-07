package ru.varino.lab1.importing;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class S3XaResourceTest {

    @Test
    void prepareUploadsAndCommitKeepsTheFile() {
        var storage = new MemoryStorage();
        var resource = new S3XaResource(storage, "movies", new byte[]{9});
        resource.prepare(null);
        resource.commit(null, false);
        assertArrayEquals(new byte[]{9}, storage.objects.get("movies"));
    }

    @Test
    void onePhaseCommitUploadsTheFile() {
        var storage = new MemoryStorage();
        new S3XaResource(storage, "movies", new byte[]{9}).commit(null, true);
        assertArrayEquals(new byte[]{9}, storage.objects.get("movies"));
    }

    @Test
    void rollbackDeletesTheFile() {
        var storage = new MemoryStorage();
        var resource = new S3XaResource(storage, "movies", new byte[]{9});
        resource.prepare(null);
        resource.rollback(null);
        assertTrue(storage.objects.isEmpty());
    }

    private static class MemoryStorage extends ImportFileStorage {
        private final Map<String, byte[]> objects = new HashMap<>();

        @Override
        void save(String key, byte[] content) { objects.put(key, content); }

        @Override
        void delete(String key) { objects.remove(key); }
    }
}
