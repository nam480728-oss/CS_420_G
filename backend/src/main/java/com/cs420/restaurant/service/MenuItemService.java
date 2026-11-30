package com.cs420.restaurant.service;

import com.cs420.restaurant.dto.response.MenuItemResponse;
import com.cs420.restaurant.mapper.MenuItemMapper;
import com.cs420.restaurant.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MenuItemService {

    /** Thứ tự hiển thị category (cũng là thứ tự tab trên App). Category lạ xếp cuối. */
    static final List<String> CATEGORY_ORDER = List.of("Món chính", "Món phụ", "Đồ uống");

    private final MenuItemRepository menuItemRepository;

    /** Danh sách món: Món chính → Món phụ → Đồ uống, trong cùng category sắp theo id. */
    @Transactional(readOnly = true)
    public List<MenuItemResponse> listMenuItems() {
        return menuItemRepository.findAll(Sort.by("id")).stream()
                .map(MenuItemMapper::toResponse)
                .sorted(Comparator.comparingInt((MenuItemResponse m) -> categoryRank(m.category()))
                        .thenComparing(MenuItemResponse::id))
                .toList();
    }

    private static int categoryRank(String category) {
        int idx = CATEGORY_ORDER.indexOf(category);
        return idx >= 0 ? idx : CATEGORY_ORDER.size();
    }
}
