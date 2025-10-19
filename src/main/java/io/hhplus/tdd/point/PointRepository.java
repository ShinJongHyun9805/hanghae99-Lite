package io.hhplus.tdd.point;

import java.util.List;

public interface PointRepository {

    UserPoint selectById(long userId);

    UserPoint save(long userId, long amount);

    void insertHistory(long userId, long amount, TransactionType type);

    List<PointHistory> selectHistory(long userId);
}
