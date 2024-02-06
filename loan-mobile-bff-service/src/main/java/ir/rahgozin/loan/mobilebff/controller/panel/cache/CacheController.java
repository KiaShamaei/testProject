package ir.rahgozin.loan.mobilebff.controller.panel.cache;

import io.swagger.annotations.ApiParam;
import ir.rahgozin.loan.cache.model.dto.CacheDto;
import ir.rahgozin.loan.cache.service.CacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@RequiredArgsConstructor
@RestController
@RequestMapping("panel/api/v1/caches")
public class CacheController {
    private final CacheService cacheService;

    @GetMapping
    public ResponseEntity<List<String>> getCacheNames() {
        return ResponseEntity.ok(cacheService.getAvailableCacheNames());
    }

    @GetMapping("{cacheName}/{cacheKey}")
    public ResponseEntity<CacheDto<?>> getCache(@PathVariable("cacheName") String name, @PathVariable("cacheKey") String key) {
        Optional<CacheDto<?>> cache = cacheService.getByNameAndKey(name, key);
        return cache.<ResponseEntity<CacheDto<?>>>map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteCache(@RequestHeader(value = "x-request-id")
                                            @ApiParam(value = "${request.id}", example = "140004010001") String requestId,
                                            @RequestParam(value = "name", required = false) String name,
                                            @RequestParam(value = "key", required = false) String key) {
        if (Objects.nonNull(name) && Objects.nonNull(key)) {
            cacheService.clearByNameAndKey(name, key);
        } else if (Objects.nonNull(key)) {
            cacheService.getAvailableCacheNames().forEach(cacheName -> cacheService.clearByNameAndKey(cacheName, key));
        } else if (Objects.nonNull(name)) {
            cacheService.clearByName(name);
        } else {
            cacheService.clearALL();
        }
        return ResponseEntity.ok(null);
    }

}

