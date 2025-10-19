package io.hhplus.tdd.point;

public record UserPoint(
        long id,
        long point,
        long updateMillis
) {

    public static UserPoint empty(long id) {
        return new UserPoint(id, 0, System.currentTimeMillis());
    }

    public UserPoint pointCharge(long amount) {

        if (amount <= 0L) throw new IllegalArgumentException("충전 금액은 0보다 커야 합니다.");

        return new UserPoint(id, point + amount, System.currentTimeMillis());
    }
}
