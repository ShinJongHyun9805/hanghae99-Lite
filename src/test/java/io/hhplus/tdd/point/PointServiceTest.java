package io.hhplus.tdd.point;

import io.hhplus.tdd.database.PointHistoryTable;
import io.hhplus.tdd.database.UserPointTable;
import io.hhplus.tdd.point.dto.PointRequestDto;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.*;

class PointServiceTest {

    @Test
    void 포인트_충전_UNIT() {

        long userId = 1L;
        long amount = 5000L;
        PointRequestDto requestDto = new PointRequestDto(amount);

        // 유저 생성
        UserPoint existingUser = UserPoint.empty(userId);

        // PointRepository 라는 가짜 객체 생성
        PointRepository mockRepo = mock(PointRepository.class);
        when(mockRepo.selectById(userId)).thenReturn(existingUser);
        when(mockRepo.save(anyLong(), anyLong())).thenReturn(new UserPoint(userId, existingUser.point() + amount, System.currentTimeMillis()));

        PointService service = new PointService(mockRepo);

        // when
        UserPoint result = service.pointCharge(userId, requestDto);

        // then
        Assertions.assertEquals(amount, result.point());
        verify(mockRepo, times(1)).selectById(userId);
        verify(mockRepo, times(1)).save(userId, amount);
    }

    @Test
    void 포인트_충전() {

        long userId = 1L;
        long amount = 5000L;
        PointRequestDto requestDto = new PointRequestDto(amount);

        UserPointTable tb = new UserPointTable();
        PointHistoryTable htb = new PointHistoryTable();
        PointRepositoryImpl pointRepository = new PointRepositoryImpl(tb, htb);
        PointService service = new PointService(pointRepository);

        // WHEN
        UserPoint result = service.pointCharge(userId, requestDto);

        // THEN
        Assertions.assertEquals(result.point(), amount);
    }

    @Test
    void 포인트_사용_UNIT() {

        // --------------------------------------------------
        // 포인트 충전
        long userId = 1L;
        long amount = 3000L;

        // 유저 생성 + 포인트 충전
        UserPoint user = new UserPoint(userId, amount, System.currentTimeMillis());

        //---------------------------------------------------
        // 포인트 사용
        long spend = 1000L;
        PointRequestDto requestDto = new PointRequestDto(spend);

        PointRepository repository = mock(PointRepository.class);
        when(repository.selectById(userId)).thenReturn(user);
        when(repository.save(userId, spend)).thenReturn(new UserPoint(userId, amount - spend, System.currentTimeMillis()));

        PointService service = new PointService(repository);
        UserPoint result = service.pointSpend(userId, requestDto);

        Assertions.assertEquals(result.point(), amount - spend);
        verify(repository, times(1)).selectById(userId);
        verify(repository, times(1)).save(userId, amount - spend);
    }

    @Test
    void 포인트_사용_잔고부족() {

        // ------------------------------------
        // 포인트 충전
        long userId = 1L;
        long amount = 1000L;
        PointRequestDto requestDto = new PointRequestDto(amount);

        UserPointTable tb = new UserPointTable();
        PointHistoryTable htb = new PointHistoryTable();
        PointRepositoryImpl pointRepository = new PointRepositoryImpl(tb, htb);
        PointService service = new PointService(pointRepository);

        // 충전
        UserPoint result = service.pointCharge(userId, requestDto);

        // -------------------------------------
        // 포인트 사용
        long spend = 10000L;
        PointRequestDto spendRequestDto = new PointRequestDto(spend);

        IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            service.pointSpend(result.id(), spendRequestDto);
        });

        Assertions.assertEquals(exception.getMessage(), "잔고가 부족합니다.");
    }

    @Test
    void 포인트_사용() {
        // ------------------------------------
        // 포인트 충전
        long userId = 1L;
        long point = 10000L;
        PointRequestDto requestDto = new PointRequestDto(point);

        UserPointTable tb = new UserPointTable();
        PointHistoryTable htb = new PointHistoryTable();
        PointRepositoryImpl pointRepository = new PointRepositoryImpl(tb, htb);
        PointService service = new PointService(pointRepository);

        // 충전
        UserPoint result = service.pointCharge(userId, requestDto);

        // -------------------------------------
        // 포인트 사용
        long spend = 1000L;
        PointRequestDto spendRequestDto = new PointRequestDto(spend);

        UserPoint spendResult = service.pointSpend(result.id(), spendRequestDto);

        Assertions.assertEquals(spendResult.point(), point - spend);
        Assertions.assertEquals(spendResult.id(), userId);

    }

    @Test
    void 포인트_조회_Unit() {

        // --------------------------------------------------
        // 포인트 충전
        long userId = 1L;
        long amount = 3000L;

        // 유저 생성 + 포인트 충전
        UserPoint user = new UserPoint(userId, amount, System.currentTimeMillis());

        PointRepository repository = mock(PointRepository.class);
        when(repository.selectById(userId)).thenReturn(user);

        PointService service = new PointService(repository);

        // 조회
        UserPoint result = service.getPoint(userId);

        Assertions.assertEquals(result.point(), amount);
        verify(repository, times(1)).selectById(userId);
    }

    @Test
    void 포인트_조회() {

        // --------------------------------------------------
        // 포인트 충전
        long userId = 1L;
        long amount = 3000L;

        PointRequestDto requestDto = new PointRequestDto(amount);

        UserPointTable tb = new UserPointTable();
        PointHistoryTable htb = new PointHistoryTable();
        PointRepositoryImpl pointRepository = new PointRepositoryImpl(tb, htb);
        PointService service = new PointService(pointRepository);

        // 충전
        UserPoint result = service.pointCharge(userId, requestDto);

        // ----------------------------
        // 포인트조회
        UserPoint getPoint = service.getPoint(userId);

        Assertions.assertEquals(result.point(), getPoint.point());
    }

    @Test
    void 포인트_내역_적재_Unit() {

        long userId = 1L;
        long amount = 3000L;
        PointRequestDto requestDto = new PointRequestDto(amount);

        UserPoint user = UserPoint.empty(userId);

        PointRepository repository = mock(PointRepository.class);
        when(repository.selectById(userId)).thenReturn(user);
        when(repository.save(userId, amount)).thenReturn(new UserPoint(userId, user.point() + amount, System.currentTimeMillis()));

        PointService service = new PointService(repository);

        // 포인트 충전
        UserPoint result = service.pointCharge(userId, requestDto);

        Assertions.assertEquals(result.point(), amount);
        verify(repository, times(1)).selectById(userId);
        verify(repository, times(1)).save(userId, amount);
        verify(repository, times(1)).insertHistory(userId, requestDto.amount(), TransactionType.CHARGE);
    }

    @Test
    void 포인트_내역_조회_unit() {

        long userId = 1L;

        PointRepository repository = mock(PointRepository.class);
        PointService service = new PointService(repository);

        List<PointHistory> result = service.selectPointHistory(userId);

        verify(repository, times(1)).selectHistory(userId);

    }

    /**
     * 하나의 테스트는 하나의 기능만 테스트해야하나,
     * 포인트 내역의 값을 조회하는지 확인하기 위해, 내역 적재 + 내역 조회 통합 테스트
     * */
    @Test
    void 포인트_내역_적재_및_내역조회() {

        long userId = 1L;
        long amount = 3000L;
        PointRequestDto requestDto = new PointRequestDto(amount);

        UserPointTable tb = new UserPointTable();
        PointHistoryTable htb = new PointHistoryTable();
        PointRepositoryImpl pointRepository = new PointRepositoryImpl(tb, htb);
        PointService service = new PointService(pointRepository);

        // 포인트 충전
        UserPoint result = service.pointCharge(userId, requestDto);
        Assertions.assertEquals(result.point(), amount);

        long spendPoint = 2000L;
        PointRequestDto spendRequestDto = new PointRequestDto(spendPoint);

        // 포인트 사용
        UserPoint spendResult = service.pointSpend(userId, spendRequestDto);
        Assertions.assertEquals(spendResult.point(), amount - spendPoint);

        // 포인트 내역
        List<PointHistory> pointHistories = service.selectPointHistory(userId);
        Assertions.assertEquals(2, pointHistories.size());
    }

}