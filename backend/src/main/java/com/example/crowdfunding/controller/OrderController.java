package com.example.crowdfunding.controller;

import com.example.crowdfunding.common.PageResult;
import com.example.crowdfunding.common.Result;
import com.example.crowdfunding.entity.Order;
import com.example.crowdfunding.service.OrderService;
import com.example.crowdfunding.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 订单Controller
 *
 * @author crowdfunding contributors
 * @date 2025-10-12
 */
@RestController
@RequestMapping("/order")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private JwtUtils jwtUtils;
    
    /**
     * 分页查询我的订单
     */
    @GetMapping("/my")
    public Result<PageResult<Order>> getMyOrders(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status,
            HttpServletRequest request) {
        
        Long userId = getUserIdFromRequest(request);
        PageResult<Order> pageResult = orderService.getMyOrders(userId, page, size, status);
        return Result.success(pageResult);
    }
    
    /**
     * 分页查询项目订单（项目发起人/管理员）
     */
    @GetMapping("/project/{projectId}")
    public Result<PageResult<Order>> getProjectOrders(
            @PathVariable Long projectId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        
        PageResult<Order> pageResult = orderService.getProjectOrders(projectId, page, size);
        return Result.success(pageResult);
    }
    
    /**
     * 查询订单详情
     */
    @GetMapping("/detail/{orderId}")
    public Result<Order> getOrderDetail(@PathVariable Long orderId) {
        Order order = orderService.getOrderDetail(orderId);
        return Result.success(order);
    }
    
    /**
     * 更新订单物流信息（项目发起人/管理员）
     */
    @PostMapping("/logistics/{orderId}")
    public Result<?> updateLogistics(
            @PathVariable Long orderId,
            @RequestParam String logisticsNo,
            @RequestParam String logisticsCompany) {
        
        orderService.updateOrderLogistics(orderId, logisticsNo, logisticsCompany);
        return Result.success("物流信息已更新");
    }
    
    /**
     * 申请退款
     */
    @PostMapping("/refund/{orderId}")
    public Result<?> applyRefund(@PathVariable Long orderId, HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        orderService.applyRefund(orderId, userId);
        return Result.success("退款申请已提交，预计3-5个工作日到账");
    }
    
    /**
     * 确认收货
     */
    @PostMapping("/confirm-receipt/{orderId}")
    public Result<?> confirmReceipt(@PathVariable Long orderId, HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        orderService.confirmReceipt(orderId, userId);
        return Result.success("确认收货成功");
    }
    
    /**
     * 从请求中获取用户ID
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtils.getUserIdFromToken(token);
    }
    
}

