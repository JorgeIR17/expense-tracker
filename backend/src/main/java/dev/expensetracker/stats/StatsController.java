package dev.expensetracker.stats;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;

/** Endpoints REST de estadísticas de gasto del usuario autenticado. */
@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService service;

    /** @param service servicio de estadísticas */
    public StatsController(StatsService service) {
        this.service = service;
    }

    /**
     * Total gastado por categoría.
     *
     * @param userId usuario autenticado
     * @param from fecha inicial (incluida), opcional
     * @param to fecha final (incluida), opcional
     * @return un total por categoría
     */
    @Operation(summary = "Total gastado por categoría en un rango de fechas (por defecto, el mes actual)")
    @GetMapping("/by-category")
    public List<CategoryTotalResponse> byCategory(
            @AuthenticationPrincipal Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return service.byCategory(userId, from, to);
    }

    /**
     * Total gastado por mes.
     *
     * @param userId usuario autenticado
     * @param year año a consultar, opcional
     * @return los 12 totales mensuales
     */
    @Operation(summary = "Total gastado por mes en un año (por defecto, el año actual)")
    @GetMapping("/monthly")
    public List<MonthlyTotalResponse> monthly(@AuthenticationPrincipal Long userId,
                                              @RequestParam(required = false) Integer year) {
        return service.monthly(userId, year);
    }
}
