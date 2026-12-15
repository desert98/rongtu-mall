package com.mall.service.impl;

import com.mall.common.BusinessException;
import com.mall.common.SessionUtil;
import com.mall.entity.Good;
import com.mall.service.CartService;
import com.mall.service.GoodService;
import com.mall.vo.CartItem;
import com.mall.vo.CartSummary;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CartServiceImpl implements CartService {

    private final GoodService goodService;

    public CartServiceImpl(GoodService goodService) {
        this.goodService = goodService;
    }

    @Override
    public CartSummary add(HttpSession session, Integer goodId, Integer quantity) {
        if (goodId == null || goodService.get(goodId) == null) {
            throw new BusinessException("商品不存在");
        }
        if (quantity == null || quantity < 1) {
            throw new BusinessException("购买数量必须大于 0");
        }
        SessionUtil.getCart(session).merge(goodId, quantity, Integer::sum);
        return summary(session);
    }

    @Override
    public CartSummary summary(HttpSession session) {
        Map<Integer, Integer> cart = SessionUtil.getCart(session);
        List<CartItem> items = new ArrayList<>();
        BigDecimal totalPrice = BigDecimal.ZERO;
        int cartCount = 0;

        if (!cart.isEmpty()) {
            Map<Integer, Good> goodById = new HashMap<>();
            for (Good good : goodService.listByIds(cart.keySet())) {
                goodById.put(good.getId(), good);
            }
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                Good good = goodById.get(entry.getKey());
                if (good == null) {
                    continue;
                }
                int quantity = entry.getValue();
                BigDecimal lineTotal = BigDecimal.valueOf(good.getPrice())
                        .multiply(BigDecimal.valueOf(quantity));

                CartItem item = new CartItem();
                item.setGoodId(good.getId());
                item.setName(good.getName());
                item.setPrice(good.getPrice());
                item.setPictureUrl(good.getPictureUrl());
                item.setQuantity(quantity);
                item.setLineTotal(lineTotal.doubleValue());
                items.add(item);

                totalPrice = totalPrice.add(lineTotal);
                cartCount += quantity;
            }
        }

        CartSummary summary = new CartSummary();
        summary.setItems(items);
        summary.setTotalPrice(totalPrice.doubleValue());
        summary.setCartCount(cartCount);
        return summary;
    }

    @Override
    public void clear(HttpSession session) {
        SessionUtil.getCart(session).clear();
    }
}
