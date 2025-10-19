package io.hhplus.tdd.point;

import io.hhplus.tdd.database.UserPointTable;
import org.springframework.stereotype.Repository;

@Repository
public class PointRepositoryImpl implements PointRepository {

    private final UserPointTable tb;

    public PointRepositoryImpl(UserPointTable tb) {
        this.tb = tb;
    }

    @Override
    public UserPoint selectById(long userId) {
        return tb.selectById(userId);
    }

    @Override
    public UserPoint save(long userId, long amount) {
       return tb.insertOrUpdate(userId, amount);
    }
}
