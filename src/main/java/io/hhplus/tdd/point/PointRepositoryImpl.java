package io.hhplus.tdd.point;

import io.hhplus.tdd.database.PointHistoryTable;
import io.hhplus.tdd.database.UserPointTable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PointRepositoryImpl implements PointRepository {

    private final UserPointTable tb;

    private final PointHistoryTable htb;
    
    public PointRepositoryImpl(UserPointTable tb, PointHistoryTable htb) {
        this.tb = tb;
        this.htb = htb;
    }

    @Override
    public UserPoint selectById(long userId) {
        return tb.selectById(userId);
    }

    @Override
    public UserPoint save(long userId, long amount) {
       return tb.insertOrUpdate(userId, amount);
    }

    @Override
    public void insertHistory(long userId, long amount, TransactionType type) {
        htb.insert(userId, amount, type, System.currentTimeMillis());
    }

    @Override
    public List<PointHistory> selectHistory(long userId) {
        return htb.selectAllByUserId(userId);
    }
}
