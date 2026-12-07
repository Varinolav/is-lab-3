package ru.varino.lab1.importing;

import ru.varino.lab1.fault.FaultResource;

import javax.transaction.xa.XAResource;
import javax.transaction.xa.Xid;


public class S3XaResource implements XAResource {
    private final ImportFileStorage storage;
    private final String fileKey;
    private final byte[] content;

    S3XaResource(ImportFileStorage storage, String fileKey, byte[] content) {
        this.storage = storage;
        this.fileKey = fileKey;
        this.content = content;
    }

    @Override
    public int prepare(Xid xid) {
        storage.save(fileKey, content);
        if (FaultResource.runtimeError) throw new RuntimeException("Ошибка через /api/fault/runtime/on: файл уже в S3, БД ещё не закоммичена");
        return XA_OK;
    }

    @Override
    public void commit(Xid xid, boolean onePhase) {
        if (onePhase) {
            storage.save(fileKey, content);
        }
    }

    @Override
    public void rollback(Xid xid) {
        storage.delete(fileKey);
    }

    @Override
    public void start(Xid xid, int flags) {
    }

    @Override
    public void end(Xid xid, int flags) {
    }

    @Override
    public Xid[] recover(int flag) {
        return new Xid[0];
    }

    @Override
    public void forget(Xid xid) {
    }

    @Override
    public boolean isSameRM(XAResource other) {
        return this == other;
    }

    @Override
    public int getTransactionTimeout() {
        return 0;
    }

    @Override
    public boolean setTransactionTimeout(int seconds) {
        return false;
    }
}
