/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.transfer;

import java.util.function.Supplier;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * A resource handler that will apply additional per-insert and per-extract limits to another handler.
 */
public class LimitingResourceHandler<T extends Resource> extends DelegatingResourceHandler<T> {
    protected int maxInsert;
    protected int maxExtract;

    /**
     * Creates a new limiting resource handler.
     *
     * @see LimitingResourceHandler(Supplier, int, int)
     */
    public LimitingResourceHandler(ResourceHandler<T> delegate, int maxInsert, int maxExtract) {
        this(() -> delegate, maxInsert, maxExtract);
    }

    /**
     * Creates a limiting resource handler.
     *
     * @param delegate   The underlying handler to delegate to.
     * @param maxInsert  The maximum amount that can be inserted in one operation. Can be 0 to disallow insertion entirely.
     * @param maxExtract The maximum amount that can be extracted in one operation. Can be 0 to disallow extraction entirely.
     */
    public LimitingResourceHandler(Supplier<ResourceHandler<T>> delegate, int maxInsert, int maxExtract) {
        super(delegate);
        TransferPreconditions.checkNonNegative(maxInsert);
        TransferPreconditions.checkNonNegative(maxExtract);

        this.maxInsert = Math.max(0, maxInsert);
        this.maxExtract = Math.max(0, maxExtract);
    }

    @Override
    public int insert(int slot, T resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        int toInsert = Math.min(amount, maxInsert);
        return super.insert(slot, resource, toInsert, transaction);
    }

    @Override
    public int extract(int slot, T resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        int toExtract = Math.min(amount, maxExtract);
        return super.extract(slot, resource, toExtract, transaction);
    }

    @Override
    public int insert(T resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        int toInsert = Math.min(amount, maxInsert);
        return super.insert(resource, toInsert, transaction);
    }

    @Override
    public int extract(T resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        int toExtract = Math.min(amount, maxExtract);
        return super.extract(resource, toExtract, transaction);
    }
}
