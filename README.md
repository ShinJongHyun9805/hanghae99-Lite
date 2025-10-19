# 동시성 제어 리팩토링 보고서

## 요구 사항
동시에 여러 요청이 들어오더라도 순서대로 제어될 수 있도록 리팩토링

## 해당 프로젝트 문제점 진단
- 포인트 충전/사용 시 + 이력 적재 시 중복 Update 발생 가능
- HashMap, ArrayList는 thread-safe 하지 않음

## 해결 전략
- ReentrantLock을 적용 > 요청 직렬화
    - 자바가 제공하는 'lock 클래스'
    - 보다 유연하게 락 제어 가능
        - lock.lock()
            - 락을 소유하지 않은 스레드는 '대기 큐', 락이 해제될 때 까지 기다림
        - lock.unlock() 적용
            - 대기 큐의 스레드 중 하나에 락 제어권 제공
    - 하나의 스레드만 접근 허용

- UserPointTable 의 Map -> ConcurrentHashMap<>() 변경
    - 멀티 스레드 환경에서 동시 접근 가능한 Map

- PointHistoryTable의 ArrayList -> CopyOnWriteArrayList<>() 변경

## 구현 방식
```java
// 포인트 충전 TDD
@Test
void 포인트_충전_lock() {
    long userId = 1L;
    int threadCount = 100;
    ExecutorService executor = Executors.newFixedThreadPool(10);
    CountDownLatch latch = new CountDownLatch(threadCount);

    for (int i = 0; i < threadCount; i++) {
        executor.submit(() -> {
            try {
                pointService.pointCharge(userId, new PointRequestDto(10L));
            } finally {
                latch.countDown();
            }
        });
    }

    latch.await();
    UserPoint result = pointService.getPoint(userId);
    assertThat(result.point()).isEqualTo(1000L);
}

//---------------------------------------------------
//PointService

    private final ConcurrentHashMap<Long, Lock> userLocks = new ConcurrentHashMap<>();
    
    private Lock getLock(long userId) {
        return userLocks.computeIfAbsent(userId, k -> new ReentrantLock());
    }

    public UserPoint pointCharge(long userId, PointRequestDto requestDto) {
        Lock lock = getLock(userId);
        lock.lock();
        try {
            UserPoint user = pointRepository.selectById(userId);
            UserPoint result = user.pointCharge(requestDto.amount());
            pointRepository.save(userId, result.point());
            pointRepository.insertHistory(userId, requestDto.amount(), TransactionType.CHARGE);
            return result;
        } finally {
            lock.unlock();
        }
    }
