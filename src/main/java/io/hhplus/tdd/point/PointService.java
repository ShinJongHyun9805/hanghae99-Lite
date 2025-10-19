package io.hhplus.tdd.point;

import io.hhplus.tdd.point.dto.PointRequestDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PointService {

    private final PointRepository pointRepository;

    public PointService(PointRepository repository) {
        this.pointRepository = repository;
    }

    /*********************
     * 유저 포인트 조회
     * ******************/
    public UserPoint getPoint(long userId) {
        // 1. 유저, 포인트 조회
        return pointRepository.selectById(userId);
    }

    /***********************
     * 유저 포인트 내역 조회
     * *********************/
    public List<PointHistory> selectPointHistory(long userId) {
        // 1. 유저 포인트 내역 조회
        return pointRepository.selectHistory(userId);
    }

    /*********************
     * 포인트 충전
     * ******************/
    public UserPoint pointCharge(long userId, PointRequestDto requestDto) {

        // 1. 유저 조회
        UserPoint user = pointRepository.selectById(userId);

        // 2. 충전 처리
        UserPoint result = user.pointCharge(requestDto.amount());
        
        // 3. 충전 반영
        pointRepository.save(userId, result.point());

        // 4. 내역 적재
        pointRepository.insertHistory(userId, requestDto.amount(), TransactionType.CHARGE);

        return result;
    }

    /*********************
     * 포인트 사용
     * ******************/
    public UserPoint pointSpend(long userId, PointRequestDto requestDto) {

        // 1. 유저 조회
        UserPoint user = pointRepository.selectById(userId);

        // 2. 포인트 사용
        UserPoint result = user.pointSpend(requestDto.amount());

        // 3. 사용 반영
        pointRepository.save(userId, result.point());

        // 4. 내역 적재
        pointRepository.insertHistory(userId, requestDto.amount(), TransactionType.USE);

        return result;
    }
}
