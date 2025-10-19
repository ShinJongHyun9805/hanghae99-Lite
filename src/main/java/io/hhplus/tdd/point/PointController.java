package io.hhplus.tdd.point;

import io.hhplus.tdd.point.dto.PointRequestDto;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/point/")
public class PointController {

    private static final Logger log = LoggerFactory.getLogger(PointController.class);

    private final PointService service;

    @GetMapping("{id}")
    public UserPoint point(@PathVariable("id") long id) {
        return service.getPoint(id);
    }

    @GetMapping("{id}/histories")
    public List<PointHistory> history(@PathVariable("id") long id) {
        return service.selectPointHistory(id);
    }

    @PatchMapping("{id}/charge")
    public UserPoint charge(@PathVariable("id") long id, @RequestBody PointRequestDto requestDto) {
        return service.pointCharge(id, requestDto);
    }

    @PatchMapping("{id}/use")
    public UserPoint use(@PathVariable("id") long id, @RequestBody PointRequestDto requestDto) {
        return service.pointSpend(id, requestDto);
    }
}
