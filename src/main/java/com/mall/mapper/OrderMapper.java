package com.mall.mapper;

import com.mall.entity.Order;
import com.mall.entity.OrderGood;
import com.mall.vo.OrderItemVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OrderMapper {

    int insert(Order order);

    int insertItem(OrderGood item);

    List<Order> findByUserId(@Param("userId") Integer userId);

    List<Order> findAll();

    Order findById(@Param("id") Integer id);

    int updateStatus(@Param("id") Integer id, @Param("status") Boolean status);

    List<OrderItemVO> findItems(@Param("orderId") Integer orderId);
}
