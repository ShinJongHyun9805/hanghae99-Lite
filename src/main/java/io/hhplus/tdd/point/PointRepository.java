package io.hhplus.tdd.point;

public interface PointRepository {

    UserPoint selectById(long userId);

    UserPoint save(long userId, long amount);
}
