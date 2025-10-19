package io.hhplus.tdd.point;

import io.hhplus.tdd.database.UserPointTable;
import io.hhplus.tdd.point.dto.PointRequestDto;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.anyLong;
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
        PointRepositoryImpl pointRepository = new PointRepositoryImpl(tb);
        PointService service = new PointService(pointRepository);

        // WHEN
        UserPoint result = service.pointCharge(userId, requestDto);

        // THEN
        Assertions.assertEquals(result.point(), amount);
    }

}