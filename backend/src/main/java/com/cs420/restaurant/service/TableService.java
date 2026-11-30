package com.cs420.restaurant.service;

import com.cs420.restaurant.domain.enums.OrderStatus;
import com.cs420.restaurant.dto.response.TableResponse;
import com.cs420.restaurant.mapper.TableMapper;
import com.cs420.restaurant.repository.DiningTableRepository;
import com.cs420.restaurant.repository.OrderRepository;
import com.cs420.restaurant.repository.projection.OpenOrderSummaryRow;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TableService {

    private final DiningTableRepository tableRepository;
    private final OrderRepository orderRepository;

    /** Danh sách bàn sắp theo code, kèm order OPEN. Tổng cộng 2 query, không N+1. */
    @Transactional(readOnly = true)
    public List<TableResponse> listTables() {
        Map<Integer, OpenOrderSummaryRow> openByTable = orderRepository.summarizeByStatus(OrderStatus.OPEN).stream()
                .collect(Collectors.toMap(OpenOrderSummaryRow::tableId, Function.identity(), (a, b) -> a));

        return tableRepository.findAllByOrderByCodeAsc().stream()
                .map(t -> TableMapper.toResponse(t, openByTable.get(t.getId())))
                .toList();
    }
}
